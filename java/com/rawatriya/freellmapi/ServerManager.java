package com.rawatriya.freellmapi;

import android.content.Context;
import android.content.SharedPreferences;

import java.io.BufferedInputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.RandomAccessFile;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.security.SecureRandom;
import java.util.Map;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

/**
 * Runs the FreeLLMAPI Node.js server inside the app.
 *
 * The APK ships a Node runtime (lib/arm64-v8a/libnode.so plus its shared libs)
 * and the built server + dashboard as assets/payload.zip. On first launch the
 * payload is extracted to filesDir/app, then Node is executed from the app's
 * native library directory — the one location Android still lets an app run
 * binaries from (W^X since Android 10).
 */
final class ServerManager {

    static final int PORT = 3001;
    private static final String PAYLOAD_VERSION = "2.0.1";

    interface Progress {
        void update(String message);
    }

    private static Process process;
    private static volatile boolean starting;

    private ServerManager() {
    }

    static File appDir(Context c) {
        return new File(c.getFilesDir(), "app");
    }

    static File logFile(Context c) {
        return new File(c.getFilesDir(), "server.log");
    }

    static boolean portOpen() {
        try (Socket socket = new Socket()) {
            socket.connect(new InetSocketAddress("127.0.0.1", PORT), 400);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    static boolean isLocalUrl(String url) {
        if (url == null) return false;
        String lower = url.toLowerCase();
        return lower.contains("127.0.0.1") || lower.contains("localhost") || lower.contains("[::1]");
    }

    /** Extract the bundled payload once per version. */
    static synchronized void ensurePayload(Context c, Progress p) throws IOException {
        SharedPreferences prefs = c.getSharedPreferences("freellmapi", Context.MODE_PRIVATE);
        File dir = appDir(c);
        File marker = new File(dir, ".payload-version");
        if (marker.isFile() && PAYLOAD_VERSION.equals(readSmall(marker))) {
            return;
        }
        p.update("Pehli baar app files nikal rahe hain…");
        deleteRecursive(dir);
        if (!dir.mkdirs() && !dir.isDirectory()) {
            throw new IOException("App data directory ban nahi payi");
        }
        try (InputStream raw = c.getAssets().open("payload.zip");
             ZipInputStream zip = new ZipInputStream(new BufferedInputStream(raw, 1 << 16))) {
            byte[] buffer = new byte[1 << 16];
            ZipEntry entry;
            int count = 0;
            String root = dir.getCanonicalPath();
            while ((entry = zip.getNextEntry()) != null) {
                File target = new File(dir, entry.getName());
                if (!target.getCanonicalPath().startsWith(root)) {
                    zip.closeEntry();
                    continue; // zip-slip guard
                }
                if (entry.isDirectory()) {
                    target.mkdirs();
                } else {
                    File parent = target.getParentFile();
                    if (parent != null && !parent.exists() && !parent.mkdirs()) {
                        throw new IOException("Folder ban nahi paya: " + parent);
                    }
                    try (FileOutputStream out = new FileOutputStream(target)) {
                        int read;
                        while ((read = zip.read(buffer)) > 0) {
                            out.write(buffer, 0, read);
                        }
                    }
                }
                count++;
                if (count % 250 == 0) {
                    p.update(count + " files extract ho rahi hain…");
                }
                zip.closeEntry();
            }
        }
        writeSmall(marker, PAYLOAD_VERSION);
    }

    /** Start Node if it is not already listening. Returns immediately. */
    static synchronized void start(Context c, Progress p) throws IOException {
        if (portOpen()) {
            p.update("Server pehle se chal raha hai");
            return;
        }
        ensurePayload(c, p);

        File nativeDir = new File(c.getApplicationInfo().nativeLibraryDir);
        File node = new File(nativeDir, "libnode.so");
        if (!node.isFile()) {
            throw new IOException("Node runtime APK mein nahi mila (lib/arm64-v8a)");
        }

        File dir = appDir(c);
        File log = logFile(c);
        log.delete();

        p.update("Server start ho raha hai…");

        ProcessBuilder builder = new ProcessBuilder(node.getAbsolutePath(), "server/dist/index.js");
        builder.directory(dir);
        builder.redirectErrorStream(true);

        Map<String, String> env = builder.environment();
        env.put("PORT", String.valueOf(PORT));
        env.put("HOST", "127.0.0.1");
        env.put("NODE_ENV", "production");
        env.put("ENCRYPTION_KEY", encryptionKey(c));
        env.put("FREEAPI_DB_PATH", new File(dir, "data/freeapi.db").getAbsolutePath());
        env.put("HOME", c.getFilesDir().getAbsolutePath());
        env.put("TMPDIR", c.getCacheDir().getAbsolutePath());
        env.put("LD_LIBRARY_PATH", nativeDir.getAbsolutePath());
        // Keep Node's colour/ANSI noise out of the log.
        env.put("NO_COLOR", "1");
        env.put("TERM", "dumb");

        starting = true;
        try {
            process = builder.start();
        } finally {
            starting = false;
        }
        pumpLog(process, log);
    }

    /**
     * Copy Node's stdout/stderr into server.log. ProcessBuilder.Redirect is API
     * 26+, so this works on every supported device (minSdk 24) and lets us cap
     * the file instead of letting a chatty server fill the phone.
     */
    private static void pumpLog(final Process process, final File log) {
        Thread thread = new Thread(() -> {
            final int cap = 4 * 1024 * 1024;
            long written = 0;
            try (java.io.BufferedReader reader = new java.io.BufferedReader(
                    new java.io.InputStreamReader(process.getInputStream(), "UTF-8"));
                 FileOutputStream out = new FileOutputStream(log, true)) {
                String line;
                while ((line = reader.readLine()) != null) {
                    if (written < cap) {
                        byte[] bytes = (line + "\n").getBytes("UTF-8");
                        out.write(bytes);
                        written += bytes.length;
                        if (written >= cap) {
                            out.write("\n… log truncated …\n".getBytes("UTF-8"));
                        }
                    }
                }
            } catch (Exception ignored) {
                // Process ended or log unwritable — nothing to recover here.
            }
        }, "freellmapi-log");
        thread.setDaemon(true);
        thread.start();
    }

    static synchronized void stop() {
        if (process != null) {
            process.destroy();
            process = null;
        }
    }

    private static String encryptionKey(Context c) {
        SharedPreferences prefs = c.getSharedPreferences("freellmapi", Context.MODE_PRIVATE);
        String key = prefs.getString("encryption_key", null);
        if (key == null || key.length() != 64) {
            byte[] bytes = new byte[32];
            new SecureRandom().nextBytes(bytes);
            StringBuilder sb = new StringBuilder(64);
            for (byte b : bytes) {
                sb.append(String.format("%02x", b));
            }
            key = sb.toString();
            prefs.edit().putString("encryption_key", key).apply();
        }
        return key;
    }

    /** Last part of the server log, for the in-app log viewer. */
    static String tailLog(Context c, int maxBytes) {
        File log = logFile(c);
        if (!log.isFile()) return "Log file abhi nahi bani.";
        try (RandomAccessFile raf = new RandomAccessFile(log, "r")) {
            long length = raf.length();
            long start = Math.max(0, length - maxBytes);
            raf.seek(start);
            byte[] bytes = new byte[(int) (length - start)];
            raf.readFully(bytes);
            return new String(bytes, "UTF-8");
        } catch (Exception e) {
            return "Log read fail: " + e.getMessage();
        }
    }

    private static String readSmall(File file) {
        try {
            byte[] bytes = new byte[(int) Math.min(file.length(), 64)];
            try (InputStream in = new java.io.FileInputStream(file)) {
                int read = in.read(bytes);
                return read <= 0 ? "" : new String(bytes, 0, read, "UTF-8").trim();
            }
        } catch (Exception e) {
            return "";
        }
    }

    private static void writeSmall(File file, String value) {
        try (FileOutputStream out = new FileOutputStream(file)) {
            out.write(value.getBytes("UTF-8"));
        } catch (Exception ignored) {
            // A missing marker only costs one extra extraction.
        }
    }

    private static void deleteRecursive(File file) {
        if (file == null || !file.exists()) return;
        if (file.isDirectory()) {
            File[] children = file.listFiles();
            if (children != null) {
                for (File child : children) deleteRecursive(child);
            }
        }
        file.delete();
    }
}
