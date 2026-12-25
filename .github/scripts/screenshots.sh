#!/usr/bin/env bash
source "$(dirname "$0")/lib.sh"

launch
sleep 25 # wait for the test ads
shot home "Show an interstitial ad"
tap "Show an interstitial ad"
sleep 5
adb exec-out screencap -p > screenshots/interstitial.png
adb shell am force-stop "$PKG"
launch
sleep 25
tap "Show a rewarded ad"
sleep 5
adb exec-out screencap -p > screenshots/rewarded.png
