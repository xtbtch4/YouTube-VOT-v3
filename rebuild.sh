#!/usr/bin/env bash
set -euo pipefail
cd -- "$(dirname -- "$0")"
JAVA_CMD="${JAVA_HOME:+$JAVA_HOME/bin/}java"
JAVAC_CMD="${JAVA_HOME:+$JAVA_HOME/bin/}javac"
mkdir -p work/checks work/morphe-data
fetch() { if [ ! -f "work/$1" ]; then curl --fail --location --retry 2 "$2" --output "work/$1"; fi; }
fetch cli.jar https://github.com/MorpheApp/morphe-desktop/releases/download/v1.18.1/morphe-desktop-1.18.1-all.jar
fetch official.mpp https://github.com/MorpheApp/morphe-patches/releases/download/v1.46.0/patches-1.46.0.mpp
fetch yavot.mpp https://github.com/sashade8-ship-it/morphe-patches-yavot/releases/download/v1.1.4/patches-1.1.4.mpp
fetch youtube-original.apk https://archive.org/download/crimsonman/apks/com.google.android.youtube/com.google.android.youtube-21.16.256-all.apk
(cd work && sha256sum --check ../inputs.sha256)
"$JAVAC_CMD" -cp work/cli.jar -d work/checks tools/*.java
"$JAVA_CMD" -cp work/checks:work/cli.jar Inspect verify work/youtube-original.apk
for name in official yavot; do
 unzip -p "work/$name.mpp" extensions/youtube.mpe > "work/checks/$name.dex"
 expected=3
 if [ "$name" = official ]; then expected=8; fi
 "$JAVA_CMD" -cp work/checks:work/cli.jar DexEdit "work/checks/$name.dex" "work/checks/$name-custom.dex" "$expected"
done
unzip -p work/official.mpp extensions/shared-youtube.mpe > work/checks/shared.dex
"$JAVA_CMD" -cp work/checks:work/cli.jar DexEdit work/checks/shared.dex work/checks/shared-custom.dex 2
python3 - <<'PY'
from pathlib import Path
from zipfile import ZipFile,ZIP_DEFLATED
for name in ('official','yavot'):
 with ZipFile('work/'+name+'.mpp') as src,ZipFile('work/'+name+'-custom.mpp','w',ZIP_DEFLATED) as dst:
  for entry in src.infolist():
   if entry.filename=='extensions/youtube.mpe': data=Path('work/checks/'+name+'-custom.dex').read_bytes()
   elif name=='official' and entry.filename=='extensions/shared-youtube.mpe': data=Path('work/checks/shared-custom.dex').read_bytes()
   else: data=src.read(entry)
   dst.writestr(entry,data)
PY
cp private/morphe.keystore work/morphe-data/morphe.keystore
"$JAVA_CMD" -Xmx3g -jar work/cli.jar patch --exclusive \
 -p work/official-custom.mpp \
 -e 'GmsCore support' -e 'Spoof video streams' -e 'Hide ads' \
 -e 'Navigation bar' -e 'Hide Shorts components' -e 'Seekbar' \
 -e 'Custom branding' -O customName='YouTube VOT' -O appIcon=original \
 -e 'Voice over translation' -e 'Video quality' -e 'Playback speed' \
 -e 'Remove background playback restrictions' -e 'SponsorBlock' -e 'Swipe controls' \
 -e 'Downloads' \
 -p work/yavot-custom.mpp -e 'Voice Over Translation (Yandex)' \
 --keystore=private/morphe.keystore \
 --unsigned -r work/build-report.json -o work/patched-unsigned.apk work/youtube-original.apk
"$JAVA_CMD" -Xmx2g -cp work/checks:work/cli.jar DarkSplash work/patched-unsigned.apk YouTube-VOT-Android16-v3.apk private/morphe.keystore
"$JAVA_CMD" -Xmx2g -cp work/checks:work/cli.jar Validate YouTube-VOT-Android16-v3.apk
"$JAVA_CMD" -Xmx2g -cp work/checks:work/cli.jar ValidateAdded YouTube-VOT-Android16-v3.apk
"$JAVA_CMD" -Xmx2g -cp work/checks:work/cli.jar ValidateV3 YouTube-VOT-Android16-v3.apk
"$JAVA_CMD" -cp work/checks:work/cli.jar Inspect verify YouTube-VOT-Android16-v3.apk
