#!/bin/bash
set -eu
sdk=${ANDROID_HOME:-$HOME/Library/Android/sdk}
bt=${BT:-$sdk/build-tools/34.0.0}
jar=${JAR:-$sdk/platforms/android-34/android.jar}
mkdir -p out
if [ ! -s out/webkit.aar ]; then
  curl -fLsS https://dl.google.com/dl/android/maven2/androidx/webkit/webkit/1.12.1/webkit-1.12.1.aar -o out/webkit.aar
fi
echo "18a0a51ad129e0c8563f031d46c8a7e61169f56ae84e562a0d75686941262111  out/webkit.aar" | shasum -a 256 -c -
unzip -p out/webkit.aar classes.jar > out/webkit.jar
java -m jdk.compiler/com.sun.tools.javac.Main -parameters -source 8 -target 8 -classpath "$jar:out/webkit.jar" -d out Main.java
"$bt/d8" --min-api 28 --lib "$jar" out/webkit.jar out/personal/reel/tv/test/*.class
"$bt/aapt" package -f -M AndroidManifest.xml -S res -A assets -I "$jar" -F base.apk
zip -q base.apk classes.dex
"$bt/zipalign" -f 4 base.apk aligned.apk
if [ ! -f personal.jks ]; then
keytool -genkeypair -keystore personal.jks -storepass android -keypass android -alias reel -keyalg RSA -validity 10000 -dname CN=Reel
fi
"$bt/apksigner" sign --ks personal.jks --ks-pass pass:android --out Reel.apk aligned.apk
"$bt/apksigner" verify --verbose Reel.apk
"$bt/aapt" dump badging Reel.apk |grep -E 'package:|leanback|launchable'
