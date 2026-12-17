#!/bin/zsh
set -e

PROJECT_DIR="${0:A:h}"
cd "$PROJECT_DIR"

BUILD_DIR="$PROJECT_DIR/build/distribution"
INPUT_DIR="$BUILD_DIR/input"
OUTPUT_DIR="$BUILD_DIR/output"

rm -rf "$BUILD_DIR"
mkdir -p "$INPUT_DIR" "$OUTPUT_DIR"

javac --module-path "$PROJECT_DIR/lib" \
  --add-modules javafx.controls,javafx.fxml \
  -d "$BUILD_DIR/classes" Main.java

jar --create --file "$INPUT_DIR/ConwayCubes.jar" \
  -C "$BUILD_DIR/classes" .

jpackage \
  --type dmg \
  --name "Conway Cubes" \
  --app-version "1.0" \
  --dest "$OUTPUT_DIR" \
  --input "$INPUT_DIR" \
  --main-jar ConwayCubes.jar \
  --main-class Main \
  --module-path "$PROJECT_DIR/lib" \
  --add-modules javafx.controls,javafx.fxml \
  --java-options "-Dfile.encoding=UTF-8"

printf '\nPackaged application:\n%s\n' "$OUTPUT_DIR/Conway Cubes-1.0.dmg"
