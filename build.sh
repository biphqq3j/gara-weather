#!/bin/bash
set -euo pipefail
cd "$(dirname "$0")"
export JAVA_HOME="${JAVA_HOME:-/Applications/Android Studio.app/Contents/jbr/Contents/Home}"
export PATH="$JAVA_HOME/bin:$PATH"
sdk="${ANDROID_HOME:-$HOME/Library/Android/sdk}"
bt="$sdk/build-tools/${BUILD_TOOLS:-36.0.0}"
jar="$sdk/platforms/${PLATFORM:-android-37.0}/android.jar"
python3 tools/check_text.py
app_id=$(python3 tools/app_id.py)
package_path=${app_id//.//}
mkdir -p build dist
work=$(mktemp -d build/compile.XXXXXX)
mkdir "$work/classes" "$work/gen"
"$bt/aapt2" compile --dir res -o "$work/resources.zip"
"$bt/aapt2" link -I "$jar" --manifest AndroidManifest.xml --java "$work/gen" -A assets -o "$work/base.apk" "$work/resources.zip"
javac --release 8 -encoding UTF-8 -cp "$jar" -d "$work/classes" "src/$package_path"/*.java "$work/gen/$package_path/R.java"
"$bt/d8" --min-api 22 --lib "$jar" --output "$work" "$work/classes/$package_path"/*.class
mkdir -p "$work/assets"
cp LICENSE NOTICE.md "$work/assets/"
(cd "$work" && zip -q base.apk classes.dex assets/LICENSE assets/NOTICE.md)
"$bt/zipalign" -f 4 "$work/base.apk" "$work/aligned.apk"
(
  umask 077
  mkdir -p signing
  if [ ! -e signing/local.p12 ]; then
    if [ -e signing/password ]; then
      echo "Missing signing/local.p12. Restore the original key to keep update compatibility." >&2
      exit 1
    fi
    openssl rand -hex 24 > signing/password
    keytool -genkeypair -keystore signing/local.p12 -storetype PKCS12 -alias joyner \
      -storepass:file signing/password -keyalg RSA -keysize 3072 -validity 10000 -dname "CN=Joyner local"
  fi
)
"$bt/apksigner" sign --ks signing/local.p12 --ks-pass file:signing/password \
  --v1-signing-enabled true --v4-signing-enabled false --out dist/Joyner.apk "$work/aligned.apk"
"$bt/apksigner" verify --verbose --min-sdk-version 22 dist/Joyner.apk
metadata=$("$bt/aapt2" dump badging dist/Joyner.apk)
grep -F "package: name='$app_id' " <<< "$metadata"
grep -F "launchable-activity: name='$app_id.Main' " <<< "$metadata"
shasum -a 256 dist/Joyner.apk > dist/SHA256.txt
ls -lh dist/Joyner.apk
