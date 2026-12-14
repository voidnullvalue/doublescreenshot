#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")"
PLATFORM=${ANDROID_PLATFORM_JAR:-/system/framework/framework-res.apk}
if [[ ! -r "$PLATFORM" ]]; then echo 'Set ANDROID_PLATFORM_JAR to an Android 15 android.jar'; exit 1; fi
for tool in javac jar keytool zip unzip apksigner zipalign; do command -v "$tool" >/dev/null || { echo "Missing $tool"; exit 1; }; done
if ! command -v aapt2 >/dev/null && ! command -v aapt >/dev/null; then echo 'Missing aapt2 or aapt'; exit 1; fi
if command -v d8 >/dev/null; then DEXER=(d8); elif [[ -n ${R8_JAR:-} && -r "$R8_JAR" ]]; then DEXER=(java -cp "$R8_JAR" com.android.tools.r8.D8); else echo 'Missing d8; install it or set R8_JAR'; exit 1; fi
mkdir -p build
T=$(mktemp -d "$PWD/build/tmp.XXXXXX"); trap 'rm -rf "$T"' EXIT
mkdir -p "$T/stubs" "$T/classes" "$T/dex"
javac --release 8 -d "$T/stubs" $(find stubs -name '*.java')
jar cf "$T/api.jar" -C "$T/stubs" .
javac --release 8 -cp "$T/api.jar" -d "$T/classes" $(find src -name '*.java')
jar cf "$T/module.jar" -C "$T/classes" .
"${DEXER[@]}" --min-api 35 --no-desugaring --classpath "$T/api.jar" --output "$T/dex" "$T/module.jar"
if command -v aapt2 >/dev/null; then
  aapt2 link -I "$PLATFORM" --manifest AndroidManifest.xml -A assets -o "$T/raw.apk"
else
  aapt package -f -I "$PLATFORM" -M AndroidManifest.xml -A assets -F "$T/raw.apk"
fi
(cd "$T/dex" && zip -q "$T/raw.apk" classes.dex)
zipalign -f 4 "$T/raw.apk" "$T/aligned.apk"
KEY=${DUALSCREENSHOT_KEYSTORE:-$HOME/.dualscreenshot-signing.p12}
if [[ ! -f "$KEY" ]]; then
  (umask 077; keytool -genkeypair -keystore "$KEY" -storetype PKCS12 -alias dualscreenshot -keyalg RSA -keysize 2048 -validity 10000 -storepass android -keypass android -dname 'CN=DualScreenshot local build')
fi
apksigner sign --ks "$KEY" --ks-key-alias dualscreenshot --ks-pass pass:android --key-pass pass:android --out build/DualScreenshot.apk "$T/aligned.apk"
apksigner verify --verbose build/DualScreenshot.apk
unzip -l build/DualScreenshot.apk
printf '\nAPK: %s/build/DualScreenshot.apk\n' "$PWD"
