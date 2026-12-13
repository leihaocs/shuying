#!/bin/bash
set -euo pipefail

flutter_version=3.47.5
app_dir="${CI_PRIMARY_REPOSITORY_PATH:?}/flutter_app"
flutter_dir="${CI_WORKSPACE_PATH:?}/flutter-sdk"
build_number="${CI_BUILD_NUMBER:?}"

if [[ ! "$build_number" =~ ^[0-9]+$ || "$build_number" -lt 9 ]]; then
  echo "书影温故的 iOS 云构建号必须为 9 或更高。当前为 ${build_number}。" >&2
  exit 1
fi

cd "$app_dir"
app_version="$(awk '/^version:[[:space:]]/ { print $2; exit }' pubspec.yaml)"
version_name="${app_version%%+*}"
if [[ ! "$version_name" =~ ^[0-9]+\.[0-9]+\.[0-9]+$ ]]; then
  echo "无法从 pubspec.yaml 读取三段式 iOS 版本名。" >&2
  exit 1
fi

git clone --depth 1 --branch "$flutter_version" https://github.com/flutter/flutter.git "$flutter_dir"
flutter="$flutter_dir/bin/flutter"

# 云端只构建 iOS，跳过仓库中供本机鸿蒙环境使用的路径依赖。
awk '
  /^  shared_preferences_ohos:$/ { getline; next }
  /^dependency_overrides:$/ { skip = 1 }
  /^flutter:$/ { skip = 0 }
  !skip { print }
' pubspec.yaml > pubspec.ios.yaml
mv pubspec.ios.yaml pubspec.yaml
"$flutter" precache --ios
"$flutter" pub get
"$flutter" build ios --config-only --release --no-pub --no-codesign \
  --build-name="$version_name" --build-number="$build_number" \
  --dart-define="APP_VERSION=$version_name ($build_number)"
cd ios
COCOAPODS_DISABLE_STATS=true pod install
