#!/bin/bash
set -eu
cd "$(dirname "$0")"
command -v adb >/dev/null || { echo "Install Android platform-tools first"; exit 1; }
read -rp "Pairing IP:port (leave blank if already paired): " pair
if [[ -n "$pair" ]]; then adb pair "$pair"; fi
read -rp "Wireless debugging IP:port on main screen: " tv
[[ "$tv" =~ ^[0-9.]+:[0-9]+$ ]] || exit 1
adb connect "$tv"
adb -s "$tv" install -r Reel.apk
adb -s "$tv" shell am start -n personal.reel.tv.test/.Main
adb disconnect "$tv"
