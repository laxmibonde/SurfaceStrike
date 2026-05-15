#!/bin/bash
# =====================================================
# SURFACE STRIKE - Run Script
# =====================================================

JAR="SurfaceStrike.jar"

if [ ! -f "$JAR" ]; then
    echo "[INFO] JAR not found. Building first..."
    ./build.sh
fi

echo ""
echo "╔══════════════════════════════════════════╗"
echo "║   Starting SURFACE STRIKE Server...      ║"
echo "╚══════════════════════════════════════════╝"
echo ""

java -jar "$JAR"
