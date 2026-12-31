#!/bin/bash
set -eu
cd "$(dirname "$0")"
export JAVA_HOME="${JAVA_HOME:-/Applications/Android Studio.app/Contents/jbr/Contents/Home}"
export PATH="$JAVA_HOME/bin:$PATH"
python3 tools/check_text.py
app_id=$(python3 tools/app_id.py)
sources="src/${app_id//.//}"
mkdir -p build/tests
javac -encoding UTF-8 -d build/tests "$sources"/{Atlas,Theme}.java test/{AtlasTest,ThemeTest}.java
java -cp build/tests "$app_id.AtlasTest"
java -cp build/tests "$app_id.ThemeTest"
sdk="${ANDROID_HOME:-$HOME/Library/Android/sdk}"
cp="build/tests:build/tests/android-json.jar:$sdk/platforms/${PLATFORM:-android-37.0}/android.jar"
javac -encoding UTF-8 -cp "$cp" -d build/tests "$sources"/{Weather,CornerKeys,ForecastDay}.java test/NavigationTest.java
java -cp "$cp" "$app_id.NavigationTest"
if [ -f build/tests/android-json.jar ] && [ -f test/fixtures/warning_data_r8_130000.json ]; then
    javac -encoding UTF-8 -cp "$cp" -d build/tests "$sources"/{Radar,Session}.java test/DataTest.java
    java -cp "$cp" "$app_id.DataTest"
else
    echo "Skipped optional feed parsing tests. See docs/GUIDE.md for the JSON test dependency."
fi
