#!/bin/bash
#
# package-universal.sh — build ONE universal (arm64 + x86_64) app so users
# never have to pick a chip. Builds both single-arch jpackage images, lipo-
# merges every Mach-O binary into a fat one, then signs the merged bundle
# inside-out with the Hardened Runtime for notarization.
#
# Usage:
#   SIGN_ID="Developer ID Application: Name (TEAMID)" \
#     JDK_ARM=/path/to/arm64-jdk21 JDK_X64=/path/to/x64-jdk21 \
#     ./packaging/package-universal.sh [version]
#
# Then notarize with:  SIGN_ID=... ./packaging/notarize.sh universal [version]
set -euo pipefail
cd "$(dirname "$0")/.."
ROOT="$(pwd)"

VERSION="${1:-1.1.1}"
SIGN_ID="${SIGN_ID:?set SIGN_ID to your Developer ID Application identity}"
ENT="packaging/java-hardened.entitlements"
APP_NAME="Brother WiFi Setup"
JDK_ARM="${JDK_ARM:?set JDK_ARM to an arm64 JDK 21 home}"
JDK_X64="${JDK_X64:?set JDK_X64 to an x64 JDK 21 home}"

sign() { codesign --force --timestamp --options runtime --sign "$SIGN_ID" "$@"; }

# 1. Build both single-arch app-images UNSIGNED (we sign the merged result).
echo "==> Building arm64 + x86_64 app-images…"
JAVA_HOME="$JDK_ARM" PATH="$JDK_ARM/bin:$PATH" SIGN_ID="" ./package.sh "$VERSION" >/dev/null
JAVA_HOME="$JDK_X64" PATH="$JDK_X64/bin:$PATH" SIGN_ID="" ./package.sh "$VERSION" >/dev/null

ARM="dist/arm64/$APP_NAME.app"
X64="dist/x86_64/$APP_NAME.app"
UNI="dist/universal/$APP_NAME.app"
rm -rf dist/universal; mkdir -p dist/universal
cp -R "$ARM" "$UNI"

# 2. lipo-merge every Mach-O that differs between the two builds.
echo "==> Merging binaries into universal…"
while IFS= read -r rel; do
  a="$ARM/$rel"; x="$X64/$rel"; u="$UNI/$rel"
  [ -f "$x" ] || continue
  if file "$a" | grep -q 'Mach-O'; then
    lipo -create "$a" "$x" -output "$u" 2>/dev/null || cp "$a" "$u"
  fi
done < <(cd "$ARM" && find . -type f)
echo "    launcher archs: $(lipo -archs "$UNI/Contents/MacOS/$APP_NAME")"

# 3a. Sign the native libs bundled inside the jar (jpackage never reaches them).
JARWORK="build/uni-jarsign"; rm -rf "$JARWORK"; mkdir -p "$JARWORK"
JAR="$ROOT/$UNI/Contents/app/BrotherWiFiSetup.jar"
( cd "$JARWORK" && jar xf "$JAR" )
NATIVES=$(find "$JARWORK" \( -name '*.dylib' -o -name '*.jnilib' \) -type f \
          -exec sh -c 'file "$1" | grep -q Mach-O' _ {} \; -print)
if [ -n "$NATIVES" ]; then
  while IFS= read -r lib; do sign "$lib"; echo "    signed native: ${lib#$JARWORK/}"; done <<< "$NATIVES"
  REL=$(printf '%s\n' "$NATIVES" | sed "s#^$JARWORK/##")
  ( cd "$JARWORK" && jar uf "$JAR" $REL )
fi
rm -rf "$JARWORK"

# 3b. Sign inside-out: every Mach-O file, then the runtime bundle, then the app.
echo "==> Signing universal bundle inside-out…"
find "$UNI" -type f -print0 | while IFS= read -r -d '' f; do
  case "$f" in *.jar) continue;; esac
  file "$f" | grep -q 'Mach-O' && sign "$f" || true
done
sign "$UNI/Contents/runtime"
codesign --force --timestamp --options runtime --entitlements "$ENT" --sign "$SIGN_ID" "$UNI"

# 4. Verify.
codesign --verify --deep --strict --verbose=2 "$UNI" 2>&1 | tail -1
codesign -dvvv "$UNI" 2>&1 | grep -E 'Authority=Developer ID|flags=' | head -2
echo "Universal app ready: $UNI"
