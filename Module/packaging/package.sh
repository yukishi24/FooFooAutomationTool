#!/usr/bin/env bash
#
# FooFooAutomationTool のバイナリを jpackage で生成する。
#
# 使い方（Module/ から、またはどこからでも）:
#   ./packaging/package.sh [形式]
#
# 形式:
#   app-image  起動できるフォルダを生成（既定。どの OS でも作れる。動作確認用）
#   exe / msi  Windows 用（Windows 上で実行する。WiX Toolset が必要）
#   dmg / pkg  Mac 用（Mac 上で実行する）
#
# 重要: jpackage は「実行した OS 向け」のバイナリしか作れない。
#       Windows 用は Windows で、Mac 用は Mac で実行すること。
#
# 生成物: build/jpackage/
set -euo pipefail

TYPE="${1:-app-image}"
NAME="FooFooAutomationTool"
VERSION="1.0.0"

# Module/ (このスクリプトの1つ上) へ移動
cd "$(dirname "$0")/.."

echo "==> 実行可能 JAR をビルド"
./gradlew bootJar

# build/libs には「-plain.jar」（依存を含まない JAR）も出力される。使うのは実行可能 JAR の方だけ。
# jpackage の入力フォルダを別に作り、実行可能 JAR だけを入れる。
JAR_PATH="$(ls build/libs/*.jar | grep -v -- '-plain\.jar$' | head -n 1)"
JAR_NAME="$(basename "$JAR_PATH")"
INPUT_DIR="build/jpackage-input"
DEST_DIR="build/jpackage"

rm -rf "$INPUT_DIR" "$DEST_DIR"
mkdir -p "$INPUT_DIR"
cp "$JAR_PATH" "$INPUT_DIR/"

# Spring Boot の実行可能 JAR は、内側のライブラリが jpackage の解析対象にならない。
# そのため、実行時に必要なモジュールを明示して同梱する。
MODULES="java.base,java.desktop,java.logging,java.management,java.naming,java.net.http,java.prefs,java.security.jgss,java.sql,java.xml,jdk.unsupported,jdk.crypto.ec,java.instrument"

OPTIONS=()
case "$TYPE" in
  exe|msi) OPTIONS+=(--win-shortcut --win-menu) ;;
esac

echo "==> jpackage ($TYPE)"
# --main-class は指定しない。実行可能 JAR の Main-Class（JarLauncher）が使われる。
# java.awt.headless=false: 起動後にブラウザを自動で開くために必要。
jpackage \
  --type "$TYPE" \
  --input "$INPUT_DIR" \
  --main-jar "$JAR_NAME" \
  --name "$NAME" \
  --app-version "$VERSION" \
  --dest "$DEST_DIR" \
  --add-modules "$MODULES" \
  --java-options "-Djava.awt.headless=false" \
  "${OPTIONS[@]}"

echo "==> 完了: $DEST_DIR"
ls -1 "$DEST_DIR"
