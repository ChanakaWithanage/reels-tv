#!/bin/bash
set -eu
sdk=${ANDROID_HOME:-$HOME/Library/Android/sdk}
bt=${BT:-$sdk/build-tools/34.0.0}
jar=${JAR:-$sdk/platforms/android-34/android.jar}
mkdir -p out
java -m jdk.compiler/com.sun.tools.javac.Main -parameters -source 8 -target 8 -classpath "$jar" -d out Main.java
"$bt/d8" --min-api 28 --lib "$jar" out/personal/reel/tv/test/*.class
"$bt/aapt" package -f -M AndroidManifest.xml -S res -A assets -I "$jar" -F base.apk
zip -q base.apk classes.dex
"$bt/zipalign" -f 4 base.apk aligned.apk
if [ ! -f personal.jks ]; then
keytool -genkeypair -keystore personal.jks -storepass android -keypass android -alias reel -keyalg RSA -validity 10000 -dname CN=Reel
fi
"$bt/apksigner" sign --ks personal.jks --ks-pass pass:android --out Reel.apk aligned.apk
"$bt/apksigner" verify --verbose Reel.apk
"$bt/aapt" dump badging Reel.apk |grep -E 'package:|leanback|launchable'
