#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")"
command -v gradle >/dev/null || { echo 'Gradle غير مثبت. استخدم GitHub Actions أو ثبّت Gradle 8.7 و Android SDK.'; exit 2; }
gradle :app:assembleDebug
