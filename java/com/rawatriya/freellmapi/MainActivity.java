package com.rawatriya.freellmapi;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.DownloadManager;
import android.content.Context;
import android.content.ContentValues;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.provider.MediaStore;
import android.util.Base64;
import android.webkit.JavascriptInterface;
import android.text.InputType;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.webkit.CookieManager;
import android.webkit.DownloadListener;
import android.webkit.PermissionRequest;
import android.webkit.SslErrorHandler;
import android.webkit.URLUtil;
import android.webkit.ValueCallback;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceError;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.net.http.SslError;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import com.google.android.gms.ads.AdListener;
import com.google.android.gms.ads.AdRequest;
import com.google.android.gms.ads.AdView;
import com.google.android.gms.ads.LoadAdError;
import com.google.android.gms.ads.MobileAds;
import com.google.android.gms.ads.interstitial.InterstitialAd;
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback;

import java.util.Locale;

/**
 * FreeLLMAPI — native Android shell for a self-hosted FreeLLMAPI instance.
 *
 * The dashboard is a React SPA served by the FreeLLMAPI server (default
 * http://127.0.0.1:3001 when the server runs in Termux on the same device).
 * This activity gives it a real app window: persistent cookies/storage,
 * file uploads, downloads, back navigation and a configurable server URL.
 */
public class MainActivity extends Activity {

    private static final String PREFS = "freellmapi";
    private static final String KEY_SERVER = "server_url";
    private static final String DEFAULT_SERVER = "http://127.0.0.1:3001";
    private static final int REQ_FILE = 4001;

    private WebView web;
    private ProgressBar progress;
    private View state;
    private TextView stateTitle;
    private TextView stateMessage;
    private TextView stateUrl;
    private TextView stateHint;
    private Button btnRetry;
    private Button btnSettings;
    private Button btnLogs;
    private String serverUrl;
    private boolean mainFrameFailed;

    private AdView adView;
    private View adContainer;
    private InterstitialAd interstitialAd;
    private boolean interstitialShown;
    private boolean interstitialScheduled;
    private boolean resumed;

    private ValueCallback<Uri[]> fileCallback;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            Window w = getWindow();
            w.setDecorFitsSystemWindows(true);
        }
        getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);

        web = findViewById(R.id.web);
        progress = findViewById(R.id.progress);
        state = findViewById(R.id.state);
        stateTitle = findViewById(R.id.stateTitle);
        stateMessage = findViewById(R.id.stateMessage);
        stateUrl = findViewById(R.id.stateUrl);
        stateHint = findViewById(R.id.stateHint);
        btnRetry = findViewById(R.id.btnRetry);
        btnSettings = findViewById(R.id.btnSettings);
        btnLogs = findViewById(R.id.btnLogs);

        btnRetry.setOnClickListener(v -> bootServerAndLoad());
        btnSettings.setOnClickListener(v -> showServerDialog());
        btnLogs.setOnClickListener(v -> showLogs());

        initAds();
        configureWebView();

        serverUrl = normalize(prefs().getString(KEY_SERVER, DEFAULT_SERVER));
        bootServerAndLoad();
    }

    /** Start the embedded Node server (when the URL is local), then load it. */
    private void bootServerAndLoad() {
        if (!ServerManager.isLocalUrl(serverUrl)) {
            loadServer();
            return;
        }
        showLoading(getString(R.string.loading_title), getString(R.string.loading_body));
        new Thread(() -> {
            try {
                ServerManager.start(this, message ->
                        runOnUiThread(() -> stateMessage.setText(message)));

                long deadline = System.currentTimeMillis() + 120_000;
                while (!ServerManager.portOpen()) {
                    if (System.currentTimeMillis() > deadline) {
                        throw new Exception(getString(R.string.server_timeout));
                    }
                    Thread.sleep(250);
                }
                Thread.sleep(300);
                runOnUiThread(this::loadServer);
            } catch (Exception e) {
                String detail = e.getMessage() == null ? e.toString() : e.getMessage();
                runOnUiThread(() -> showError(detail));
            }
        }, "freellmapi-boot").start();
    }

    private void showLoading(String title, String message) {
        stateTitle.setText(title);
        stateMessage.setText(message);
        stateUrl.setText(serverUrl);
        stateHint.setVisibility(View.GONE);
        btnRetry.setVisibility(View.GONE);
        btnSettings.setVisibility(View.GONE);
        btnLogs.setVisibility(View.GONE);
        progress.setVisibility(View.VISIBLE);
        state.setVisibility(View.VISIBLE);
    }

    private SharedPreferences prefs() {
        return getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    /** Banner at the bottom of the dashboard, plus one interstitial per session. */
    private void initAds() {
        adContainer = findViewById(R.id.adContainer);
        adView = findViewById(R.id.adView);
        adContainer.setVisibility(View.GONE);

        MobileAds.initialize(this, status -> { });

        adView.setAdListener(new AdListener() {
            @Override
            public void onAdLoaded() {
                adContainer.setVisibility(View.VISIBLE);
            }

            @Override
            public void onAdFailedToLoad(LoadAdError error) {
                adContainer.setVisibility(View.GONE);
            }
        });
        adView.loadAd(new AdRequest.Builder().build());
        loadInterstitial();
    }

    private void loadInterstitial() {
        InterstitialAd.load(this, getString(R.string.interstitial_ad_unit_id),
                new AdRequest.Builder().build(),
                new InterstitialAdLoadCallback() {
                    @Override
                    public void onAdLoaded(InterstitialAd ad) {
                        interstitialAd = ad;
                    }

                    @Override
                    public void onAdFailedToLoad(LoadAdError error) {
                        interstitialAd = null;
                    }
                });
    }

    /**
     * One interstitial per app session, a few seconds after the dashboard has
     * painted, so it never covers the boot screen or the very first tap.
     */
    private void maybeShowInterstitial() {
        if (interstitialShown || interstitialScheduled) return;
        interstitialScheduled = true;
        adContainer.postDelayed(() -> {
            if (interstitialShown || interstitialAd == null || isFinishing()
                    || isDestroyed() || !resumed
                    || state.getVisibility() == View.VISIBLE) {
                return;
            }
            interstitialShown = true;
            InterstitialAd ad = interstitialAd;
            interstitialAd = null;
            ad.show(MainActivity.this);
        }, 6000);
    }

    private void configureWebView() {
        WebSettings s = web.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setDatabaseEnabled(true);
        s.setLoadWithOverviewMode(true);
        s.setUseWideViewPort(true);
        s.setSupportZoom(true);
        s.setBuiltInZoomControls(true);
        s.setDisplayZoomControls(false);
        s.setMediaPlaybackRequiresUserGesture(false);
        s.setCacheMode(WebSettings.LOAD_DEFAULT);
        s.setMixedContentMode(WebSettings.MIXED_CONTENT_ALWAYS_ALLOW);
        s.setJavaScriptCanOpenWindowsAutomatically(true);
        s.setSupportMultipleWindows(false);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            s.setSafeBrowsingEnabled(true);
        }
        web.setBackgroundColor(Color.parseColor("#09090B"));
        web.setOverScrollMode(View.OVER_SCROLL_NEVER);
        web.addJavascriptInterface(new Bridge(), "FreeLLMAPIAndroid");

        CookieManager cm = CookieManager.getInstance();
        cm.setAcceptCookie(true);
        cm.setAcceptThirdPartyCookies(web, true);

        web.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                return handleUrl(request.getUrl().toString());
            }

            @SuppressWarnings("deprecation")
            @Override
            public boolean shouldOverrideUrlLoading(WebView view, String url) {
                return handleUrl(url);
            }

            @Override
            public void onPageFinished(WebView view, String url) {
                progress.setVisibility(View.GONE);
                if (!mainFrameFailed) {
                    state.setVisibility(View.GONE);
                    maybeShowInterstitial();
                }
            }

            @Override
            public void onReceivedError(WebView view, WebResourceRequest request,
                                        WebResourceError error) {
                if (request.isForMainFrame()) {
                    mainFrameFailed = true;
                    showError(String.valueOf(error.getDescription()));
                }
            }

            @SuppressWarnings("deprecation")
            @Override
            public void onReceivedError(WebView view, int errorCode, String description,
                                        String failingUrl) {
                if (failingUrl != null && failingUrl.equals(view.getUrl())) {
                    mainFrameFailed = true;
                    showError(description);
                }
            }

            @Override
            public void onReceivedSslError(WebView view, SslErrorHandler handler, SslError error) {
                handler.cancel();
                mainFrameFailed = true;
                showError(getString(R.string.state_title));
            }
        });

        web.setWebChromeClient(new WebChromeClient() {
            @Override
            public boolean onShowFileChooser(WebView view,
                                             ValueCallback<Uri[]> callback,
                                             FileChooserParams params) {
                if (fileCallback != null) {
                    fileCallback.onReceiveValue(null);
                }
                fileCallback = callback;
                Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
                intent.addCategory(Intent.CATEGORY_OPENABLE);
                intent.setType("*/*");
                intent.putExtra(Intent.EXTRA_ALLOW_MULTIPLE,
                        params.getMode() == FileChooserParams.MODE_OPEN_MULTIPLE);
                try {
                    startActivityForResult(
                            Intent.createChooser(intent, "File chuno"), REQ_FILE);
                } catch (Exception e) {
                    fileCallback = null;
                    return false;
                }
                return true;
            }

            @Override
            public void onPermissionRequest(PermissionRequest request) {
                // The dashboard asks for the microphone for playground dictation.
                for (String resource : request.getResources()) {
                    if (PermissionRequest.RESOURCE_AUDIO_CAPTURE.equals(resource)) {
                        if (checkSelfPermission(android.Manifest.permission.RECORD_AUDIO)
                                != PackageManager.PERMISSION_GRANTED) {
                            requestPermissions(new String[]{
                                    android.Manifest.permission.RECORD_AUDIO}, 78);
                            request.deny();
                            return;
                        }
                        request.grant(new String[]{resource});
                        return;
                    }
                }
                request.deny();
            }
        });

        web.setDownloadListener(new DownloadListener() {
            @Override
            public void onDownloadStart(String url, String userAgent, String contentDisposition,
                                        String mimeType, long contentLength) {
                if (url != null && url.startsWith("blob:")) {
                    saveBlob(url, mimeType);
                    return;
                }
                try {
                    String name = URLUtil.guessFileName(url, contentDisposition, mimeType);
                    DownloadManager.Request req = new DownloadManager.Request(Uri.parse(url));
                    req.setMimeType(mimeType);
                    req.addRequestHeader("User-Agent", userAgent);
                    req.setNotificationVisibility(
                            DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED);
                    req.setDestinationInExternalPublicDir(
                            Environment.DIRECTORY_DOWNLOADS, name);
                    DownloadManager dm =
                            (DownloadManager) getSystemService(Context.DOWNLOAD_SERVICE);
                    if (dm != null) {
                        dm.enqueue(req);
                        Toast.makeText(MainActivity.this, R.string.downloading,
                                Toast.LENGTH_SHORT).show();
                    }
                } catch (Exception e) {
                    startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url)));
                }
            }
        });
    }

    /**
     * The dashboard builds exports (e.g. keys JSON) with URL.createObjectURL, so
     * DownloadManager can never see them. Fetch the blob in-page, hand the bytes
     * back through the JS bridge and write them into Downloads ourselves.
     */
    private void saveBlob(String blobUrl, String mimeType) {
        String fallbackName = "freellmapi-export";
        String ext = android.webkit.MimeTypeMap.getSingleton()
                .getExtensionFromMimeType(mimeType == null ? "" : mimeType);
        String name = fallbackName + (ext == null ? ".bin" : "." + ext);
        String script = "(async function(){try{"
                + "var r=await fetch(" + jsString(blobUrl) + ");"
                + "var b=await r.blob();"
                + "var fr=new FileReader();"
                + "fr.onloadend=function(){"
                + "FreeLLMAPIAndroid.saveBase64(" + jsString(name) + ","
                + "(b.type||'application/octet-stream'),"
                + "String(fr.result).split(',')[1]);};"
                + "fr.readAsDataURL(b);"
                + "}catch(e){FreeLLMAPIAndroid.failed(String(e));}})()";
        web.evaluateJavascript(script, null);
    }

    private static String jsString(String value) {
        StringBuilder sb = new StringBuilder("\"");
        for (int i = 0; i < value.length(); i++) {
            char c = value.charAt(i);
            switch (c) {
                case '\\': sb.append("\\\\"); break;
                case '"': sb.append("\\\""); break;
                case '\n': sb.append("\\n"); break;
                case '\r': sb.append("\\r"); break;
                case '\t': sb.append("\\t"); break;
                case '<': sb.append("\\u003c"); break;
                case '>': sb.append("\\u003e"); break;
                case '&': sb.append("\\u0026"); break;
                case '\u2028': sb.append("\\u2028"); break;
                case '\u2029': sb.append("\\u2029"); break;
                default: sb.append(c);
            }
        }
        return sb.append('"').toString();
    }

    /** Bridge used for blob exports. Writes only into the Downloads collection. */
    private class Bridge {
        @JavascriptInterface
        public void saveBase64(final String name, final String mime, final String base64) {
            runOnUiThread(() -> {
                try {
                    writeDownload(name, mime, Base64.decode(base64, Base64.DEFAULT));
                    Toast.makeText(MainActivity.this,
                            "Download: " + name, Toast.LENGTH_LONG).show();
                } catch (Exception e) {
                    Toast.makeText(MainActivity.this,
                            "Download fail: " + e.getMessage(), Toast.LENGTH_LONG).show();
                }
            });
        }

        @JavascriptInterface
        public void failed(final String reason) {
            runOnUiThread(() -> Toast.makeText(MainActivity.this,
                    "Download fail: " + reason, Toast.LENGTH_LONG).show());
        }
    }

    private void writeDownload(String name, String mime, byte[] bytes) throws Exception {
        String type = (mime == null || mime.isEmpty())
                ? "application/octet-stream" : mime;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            ContentValues values = new ContentValues();
            values.put(MediaStore.Downloads.DISPLAY_NAME, name);
            values.put(MediaStore.Downloads.MIME_TYPE, type);
            values.put(MediaStore.Downloads.IS_PENDING, 1);
            Uri item = getContentResolver()
                    .insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values);
            if (item == null) throw new Exception("Downloads collection unavailable");
            try (java.io.OutputStream out = getContentResolver().openOutputStream(item)) {
                if (out == null) throw new Exception("Cannot open output stream");
                out.write(bytes);
            }
            values.clear();
            values.put(MediaStore.Downloads.IS_PENDING, 0);
            getContentResolver().update(item, values, null, null);
        } else {
            if (checkSelfPermission(android.Manifest.permission.WRITE_EXTERNAL_STORAGE)
                    != PackageManager.PERMISSION_GRANTED) {
                requestPermissions(
                        new String[]{android.Manifest.permission.WRITE_EXTERNAL_STORAGE}, 77);
                throw new Exception("storage permission chahiye — dobara try karo");
            }
            java.io.File dir = Environment.getExternalStoragePublicDirectory(
                    Environment.DIRECTORY_DOWNLOADS);
            if (!dir.exists() && !dir.mkdirs()) throw new Exception("Downloads folder nahi bana");
            java.io.File target = new java.io.File(dir, name);
            try (java.io.FileOutputStream out = new java.io.FileOutputStream(target)) {
                out.write(bytes);
            }
        }
    }

    private boolean handleUrl(String url) {
        if (url == null) return false;
        Uri uri = Uri.parse(url);
        String scheme = uri.getScheme() == null
                ? "" : uri.getScheme().toLowerCase(Locale.US);
        String host = uri.getHost() == null ? "" : uri.getHost();
        String serverHost = Uri.parse(serverUrl).getHost();

        boolean sameOrigin = serverHost != null && host.equalsIgnoreCase(serverHost);

        if (scheme.equals("http") || scheme.equals("https")) {
            if (sameOrigin) return false; // keep inside the app
            openExternal(uri);
            return true;
        }
        if (scheme.equals("intent") || scheme.equals("market") || scheme.equals("mailto")
                || scheme.equals("tel") || scheme.equals("sms")) {
            openExternal(uri);
            return true;
        }
        // file://, about:, data:, blob: — let the WebView handle it.
        return false;
    }

    private void openExternal(Uri uri) {
        try {
            Intent i = new Intent(Intent.ACTION_VIEW, uri);
            i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(i);
        } catch (Exception ignored) {
            Toast.makeText(this, "App nahi mili is link ke liye", Toast.LENGTH_SHORT).show();
        }
    }

    private void loadServer() {
        mainFrameFailed = false;
        state.setVisibility(View.GONE);
        progress.setVisibility(View.VISIBLE);
        stateUrl.setText(serverUrl);
        web.loadUrl(serverUrl);
    }

    private void showError(String detail) {
        progress.setVisibility(View.GONE);
        stateTitle.setText(R.string.state_title);
        stateUrl.setText(serverUrl);
        stateMessage.setText(getString(R.string.state_message)
                + (detail == null || detail.isEmpty() ? "" : "\n\n" + detail));
        stateHint.setVisibility(View.VISIBLE);
        btnRetry.setVisibility(View.VISIBLE);
        btnSettings.setVisibility(View.VISIBLE);
        btnLogs.setVisibility(View.VISIBLE);
        state.setVisibility(View.VISIBLE);
    }

    private void showLogs() {
        String log = ServerManager.tailLog(this, 64 * 1024);
        TextView view = new TextView(this);
        view.setText(log);
        view.setTextSize(11);
        view.setTypeface(android.graphics.Typeface.MONOSPACE);
        view.setTextIsSelectable(true);
        view.setPadding(28, 28, 28, 28);
        android.widget.ScrollView scroll = new android.widget.ScrollView(this);
        scroll.addView(view);
        new AlertDialog.Builder(this)
                .setTitle(R.string.logs_title)
                .setView(scroll)
                .setPositiveButton(R.string.close, null)
                .setNeutralButton(R.string.copy_logs, (d, w) -> {
                    android.content.ClipboardManager cm =
                            (android.content.ClipboardManager) getSystemService(CLIPBOARD_SERVICE);
                    if (cm != null) {
                        cm.setPrimaryClip(android.content.ClipData.newPlainText("FreeLLMAPI log", log));
                        Toast.makeText(this, R.string.copied, Toast.LENGTH_SHORT).show();
                    }
                })
                .show();
    }

    private String normalize(String raw) {
        String url = raw == null ? "" : raw.trim();
        if (url.isEmpty()) return DEFAULT_SERVER;
        if (!url.startsWith("http://") && !url.startsWith("https://")) {
            url = "http://" + url;
        }
        while (url.endsWith("/")) {
            url = url.substring(0, url.length() - 1);
        }
        return url;
    }

    private void showServerDialog() {
        final EditText input = new EditText(this);
        input.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_URI);
        input.setText(serverUrl);
        input.setSelectAllOnFocus(true);
        input.setHint(R.string.server_url_hint);
        int pad = (int) (20 * getResources().getDisplayMetrics().density);

        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(pad, pad / 2, pad, 0);
        box.addView(input);

        new AlertDialog.Builder(this)
                .setTitle(R.string.server_settings)
                .setView(box)
                .setPositiveButton(R.string.save, (d, w) -> {
                    String candidate = normalize(input.getText().toString());
                    if (!candidate.startsWith("http://") && !candidate.startsWith("https://")) {
                        Toast.makeText(this, R.string.invalid_url, Toast.LENGTH_LONG).show();
                        return;
                    }
                    serverUrl = candidate;
                    prefs().edit().putString(KEY_SERVER, serverUrl).apply();
                    loadServer();
                })
                .setNegativeButton(R.string.cancel, null)
                .show();
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        if (requestCode == REQ_FILE) {
            if (fileCallback == null) return;
            Uri[] result = null;
            if (resultCode == RESULT_OK && data != null) {
                if (data.getClipData() != null) {
                    int count = data.getClipData().getItemCount();
                    result = new Uri[count];
                    for (int i = 0; i < count; i++) {
                        result[i] = data.getClipData().getItemAt(i).getUri();
                    }
                } else if (data.getData() != null) {
                    result = new Uri[]{data.getData()};
                }
            }
            fileCallback.onReceiveValue(result);
            fileCallback = null;
            return;
        }
        super.onActivityResult(requestCode, resultCode, data);
    }

    @Override
    public void onBackPressed() {
        if (state.getVisibility() == View.VISIBLE) {
            loadServer();
            return;
        }
        if (web.canGoBack()) {
            web.goBack();
        } else {
            super.onBackPressed();
        }
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        menu.add(0, 1, 0, R.string.menu_reload);
        menu.add(0, 2, 1, R.string.menu_server);
        menu.add(0, 3, 2, R.string.menu_browser);
        menu.add(0, 4, 3, R.string.menu_logs);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        switch (item.getItemId()) {
            case 1:
                bootServerAndLoad();
                return true;
            case 2:
                showServerDialog();
                return true;
            case 3:
                openExternal(Uri.parse(serverUrl));
                return true;
            case 4:
                showLogs();
                return true;
            default:
                return super.onOptionsItemSelected(item);
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        resumed = true;
        if (adView != null) adView.resume();
    }

    @Override
    protected void onPause() {
        if (adView != null) adView.pause();
        resumed = false;
        super.onPause();
    }

    @Override
    protected void onDestroy() {
        if (isFinishing()) {
            ServerManager.stop();
        }
        if (adView != null) {
            adView.destroy();
            adView = null;
        }
        if (web != null) {
            ViewGroup parent = (ViewGroup) web.getParent();
            if (parent != null) parent.removeView(web);
            web.destroy();
        }
        super.onDestroy();
    }
}
