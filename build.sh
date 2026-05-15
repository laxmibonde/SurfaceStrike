#!/bin/bash
# =====================================================
# SURFACE STRIKE - Backend Build Script
# =====================================================

echo ""
echo "╔══════════════════════════════════════════╗"
echo "║   SURFACE STRIKE  -  Build Script        ║"
echo "╚══════════════════════════════════════════╝"
echo ""

SRC_DIR="src"
OUT_DIR="out"
JAR_NAME="SurfaceStrike.jar"
MAIN_CLASS="com.surfacestrike.network.GameServer"

# Clean
rm -rf "$OUT_DIR"
mkdir -p "$OUT_DIR"

echo "[BUILD] Compiling Java sources..."
find "$SRC_DIR" -name "*.java" > sources.txt

javac -d "$OUT_DIR" @sources.txt
if [ $? -ne 0 ]; then
    echo "[ERROR] Compilation failed!"
    rm sources.txt
    exit 1
fi

rm sources.txt
echo "[BUILD] Compilation successful!"

# Create JAR
echo "[BUILD] Packaging JAR..."
echo "Main-Class: $MAIN_CLASS" > manifest.txt
jar cfm "$JAR_NAME" manifest.txt -C "$OUT_DIR" .
rm manifest.txt

echo "[BUILD] Done! JAR: $JAR_NAME"
echo ""
echo "╔══════════════════════════════════════════╗"
echo "║  To run: ./run.sh                        ║"
echo "║  Or:     java -jar SurfaceStrike.jar     ║"
echo "╚══════════════════════════════════════════╝"
echo ""
