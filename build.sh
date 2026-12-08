#!/usr/bin/env bash
# Compile everything into ./out  (requires JDK 11+)
set -e
rm -rf out && mkdir out
javac -Xlint:all -d out $(find src test -name "*.java")
echo "Build OK -> ./out"
