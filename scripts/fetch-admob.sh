#!/data/data/com.termux/files/usr/bin/bash
# Fetch the pinned Google Mobile Ads (Lite 23.6.0) dependency graph used by
# build.sh. Every artifact is verified against a SHA-256 before it is unpacked,
# so a tampered or truncated download can never end up in the APK.
set -euo pipefail
cd "$(dirname "$0")/.."

DEST=third_party/admob
mkdir -p "$DEST/aar" "$DEST/jar" "$DEST/unpacked"

GOOGLE=https://dl.google.com/dl/android/maven2
CENTRAL=https://repo1.maven.org/maven2

fetch() { # fetch <ext> <group:artifact:version> <sha256>
  local ext=$1 gav=$2 want=$3
  local group artifact version path file dest url got base
  IFS=: read -r group artifact version <<< "$gav"
  path="${group//./\/}/$artifact/$version"
  file="$artifact-$version.$ext"
  dest="$DEST/$ext/$file"
  if [ -f "$dest" ] && [ "$(sha256sum "$dest" | cut -d' ' -f1)" = "$want" ]; then
    return 0
  fi
  for base in "$GOOGLE" "$CENTRAL"; do
    url="$base/$path/$file"
    if curl -fsSL --retry 3 --max-time 90 "$url" -o "$dest.tmp"; then
      got=$(sha256sum "$dest.tmp" | cut -d' ' -f1)
      if [ "$got" != "$want" ]; then
        echo "checksum mismatch: $gav" >&2; rm -f "$dest.tmp"; exit 1
      fi
      mv "$dest.tmp" "$dest"
      echo "  $ext $gav"
      return 0
    fi
    rm -f "$dest.tmp"
  done
  echo "download failed: $gav" >&2
  exit 1
}

echo "==> AdMob AARs"
while read -r gav sha; do fetch aar "$gav" "$sha"; done <<'AARS'
androidx.activity:activity:1.0.0 d1bc9842455c2e534415d88c44df4d52413b478db9093a1ba36324f705f44c3d
androidx.annotation:annotation-experimental:1.0.0 b219d2b568e7e4ba534e09f8c2fd242343df6ccbdfbbe938846f5d740e6b0b11
androidx.arch.core:core-runtime:2.1.0 dd77615bd3dd275afb11b62df25bae46b10b4a117cd37943af45bdcbf8755852
androidx.core:core:1.6.0 875dbec888c91b05521575fd180cc08824d2c4d12b10b0261b4f9d6825214ef1
androidx.customview:customview:1.0.0 20e5b8f6526a34595a604f56718da81167c0b40a7a94a57daa355663f2594df2
androidx.fragment:fragment:1.1.0 a14c8b8f2153f128e800fbd266a6beab1c283982a29ec570d2cc05d307d81496
androidx.lifecycle:lifecycle-livedata-core:2.1.0 a150743e86c30eddf1660ad454b1f86041efdefcd1a039320c4c26db87f7119a
androidx.lifecycle:lifecycle-livedata:2.1.0 242e446bed3db36f0df0aab0cb7f91060bd2dab7adcad1117adf54e724cd1d26
androidx.lifecycle:lifecycle-runtime:2.0.0 e4afc9e636183f6f3e0edf1cf46121a492ffd2c673075bb07f55c7a99dd43cfb
androidx.lifecycle:lifecycle-service:2.1.0 23516745f34f16ff7850bb1eadd55cf193dd789cba428de4bca120433e3bfd69
androidx.lifecycle:lifecycle-viewmodel:2.0.0 d6460aea1b6bad80ab14cf88297e9e43bfde8d87c3e5c28f2c508233ffbcc062
androidx.loader:loader:1.0.0 11f735cb3b55c458d470bed9e25254375b518b4b1bad6926783a7026db0f5025
androidx.room:room-runtime:2.2.5 24a5549b796e43e337513d2908adac67f45350d9a90bca7e2e6120692140bb14
androidx.savedstate:savedstate:1.0.0 2510a5619c37579c9ce1a04574faaf323cd0ffe2fc4e20fa8f8f01e5bb402e83
androidx.sqlite:sqlite-framework:2.1.0 8673737fdb2efbad91aeaeed1927ebb29212d36a867d93b9639c8069019f8a1e
androidx.sqlite:sqlite:2.1.0 8341ff092d6060d62a07227f29237155fff36fb16f96c95fbd9a884e375db912
androidx.startup:startup-runtime:1.0.0 ff081d2db7dd28aec59f74934c514fbaf4ae5aac5258495fe10d612a3622f876
androidx.tracing:tracing:1.0.0 07b8b6139665b884a162eccf97891ca50f7f56831233bf25168ae04f7b568612
androidx.versionedparcelable:versionedparcelable:1.1.1 57e8d93260d18d5b9007c9eed3c64ad159de90c8609ebfc74a347cbd514535a4
androidx.viewpager:viewpager:1.0.0 147af4e14a1984010d8f155e5e19d781f03c1d70dfed02a8e0d18428b8fc8682
androidx.work:work-runtime:2.7.0 88823e00ba9aae6dc6436aed5928c070d68a62c2581de96e655ca86f030e72a9
com.google.android.gms:play-services-ads-base:23.6.0 25bfd1b2dbd72cca74bc931f6a13d94fd01778c8dfaf7de787f0b27c03190f20
com.google.android.gms:play-services-ads-lite:23.6.0 098781150e31b2f7625401fb152ebabe9d04d8728c2deed6a85cb329b4d73323
com.google.android.gms:play-services-basement:18.4.0 ce5c936fd66814b3602f5c6a5e929911ff973d4b05f6de9996da596bef97cad2
com.google.android.gms:play-services-measurement-base:20.1.2 ee947d7a0fe22c5a32ef6c9b6f7a107aea6ad0704475874ed6697308431c7bbe
com.google.android.gms:play-services-measurement-sdk-api:20.1.2 cd910d45be7ebe3b70c9a4c16c9bee65e8748115ed40123643984f35e91b5f38
com.google.android.ump:user-messaging-platform:3.0.0 9071aa01c683c64d1df0b87a7df9ecaa4bdd39216c4f91efc4192c3eb5c2ae0d
AARS

echo "==> AdMob JARs"
while read -r gav sha; do fetch jar "$gav" "$sha"; done <<'JARS'
androidx.annotation:annotation:1.0.0 0baae9755f7caf52aa80cd04324b91ba93af55d4d1d17dcc9a7b53d99ef7c016
androidx.arch.core:core-common:2.1.0 fe1237bf029d063e7f29fe39aeaf73ef74c8b0a3658486fc29d3c54326653889
androidx.collection:collection:1.0.0 9c8d117b5c2bc120a1cdfeb857e05b495b16c36013570372a708f7827e3ac9f9
androidx.lifecycle:lifecycle-common:2.1.0 76db6be533bd730fb361c2feb12a2c26d9952824746847da82601ef81f082643
androidx.room:room-common:2.2.5 2b130dd4a1d3d91b6701ed33096d389f01c4fc1197a7acd6b91724ddc5acfc06
com.google.guava:listenablefuture:1.0 e4ad7607e5c0477c6f890ef26a49cb8d1bb4dffb650bab4502afee64644e3069
JARS

for aar in "$DEST"/aar/*.aar; do
  [ -f "$aar" ] || continue
  unzip -q -o "$aar" -d "$DEST/unpacked/$(basename "$aar" .aar)"
done

echo "AdMob dependencies ready in $DEST"
