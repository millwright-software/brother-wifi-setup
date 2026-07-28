#!/bin/bash
set -e

cd "$(dirname "$0")"

echo "=== Compiling source files ==="
mkdir -p build/defpackage
cd src/sources
javac -cp ".:../../lib/flatlaf-3.4.jar" -d ../../build defpackage/*.java
cd ../..

echo "=== Compiling test files ==="
mkdir -p build-test
javac -cp "build:lib/junit-platform-console-standalone-1.10.2.jar:lib/flatlaf-3.4.jar" \
    -d build-test \
    src/test/defpackage/*.java

echo "=== Running tests ==="
java -jar lib/junit-platform-console-standalone-1.10.2.jar \
    --class-path "build:build-test:lib/flatlaf-3.4.jar" \
    --scan-class-path build-test \
    --details verbose

echo "=== Tests complete ==="
