#!/bin/bash
set -e

cd "$(dirname "$0")"

# Create build directory
mkdir -p build/defpackage

# Compile sources
cd src/sources
javac -cp ".:../../lib/flatlaf-3.4.jar" -d ../../build defpackage/*.java

# Create combined directory for jar
cd ../../build
rm -rf combined
mkdir combined
cp -R defpackage combined/

# Copy app icon to root of combined
cp ../src/sources/app_icon.png combined/

# Extract FlatLaf into combined
cd combined
jar xf ../../lib/flatlaf-3.4.jar
rm -rf META-INF

# Create final jar
cd ..
jar cfm BrotherWiFiSetup.jar ../src/resources/META-INF/MANIFEST.MF -C combined .
rm -rf combined
cd ..

# Assemble app bundle: jar + runtime resources (resources/ is the source of truth)
BUNDLE_RES="Brother WiFi Setup.app/Contents/Resources"
cp build/BrotherWiFiSetup.jar "$BUNDLE_RES/"
cp -R resources/ "$BUNDLE_RES/"

echo "Build complete!"
ls -la build/BrotherWiFiSetup.jar
