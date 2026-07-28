#!/bin/bash
#
# package.sh — build a self-contained .app with a bundled Java runtime.
#
# Produces an app that needs NO separate Java install, via jpackage (JDK 17+).
# jpackage builds for the architecture of the JDK you run it with, so run this
# once with an arm64 JDK and once with an x64 JDK for universal coverage.
#
# Usage:
#   JAVA_HOME=/path/to/jdk-21 ./package.sh [version]
#
# Signed + notarizable build (set SIGN_ID to your Developer ID identity):
#   SIGN_ID="Developer ID Application: Your Name (TEAMID)" \
#     JAVA_HOME=/path/to/jdk-21 ./package.sh [version]
#   Then notarize/staple with packaging/notarize.sh.
# With SIGN_ID unset the build is ad-hoc signed (unsigned; Gatekeeper warns).
set -euo pipefail
cd "$(dirname "$0")"

APP_NAME="Brother WiFi Setup"
APP_VERSION="${1:-1.1.0}"
SIGN_ID="${SIGN_ID:-}"
ENTITLEMENTS="packaging/java-hardened.entitlements"
# jpackage emits binaries for the JDK's own architecture, which under Rosetta
# differs from uname -m — ask the JDK, don't ask the machine.
ARCH="$("${JAVA_HOME:-/usr}/bin/java" -XshowSettings:properties -version 2>&1 \
        | awk '/os.arch/{print $3}')"
[ "$ARCH" = "aarch64" ] && ARCH="arm64"

if ! jpackage --version >/dev/null 2>&1; then
  echo "ERROR: jpackage not available. Install a JDK 17+ (e.g. Temurin 21)" >&2
  echo "       and point JAVA_HOME at it, then re-run." >&2
  exit 1
fi

# 1. Compile the jar.
./rebuild.sh >/dev/null

# 1b. Sign native libraries bundled *inside* the jar. jpackage signs the app
#     bundle and runtime but treats the jar as opaque, so nested Mach-O libs
#     (e.g. FlatLaf's libflatlaf-macos-*.dylib) stay unsigned and notarization
#     rejects them. Extract, sign each with a secure timestamp + hardened
#     runtime, and put them back before jpackage stages the jar.
if [ -n "$SIGN_ID" ]; then
  JARWORK="build/jarsign"; rm -rf "$JARWORK"; mkdir -p "$JARWORK"
  ( cd "$JARWORK" && jar xf ../BrotherWiFiSetup.jar )
  NATIVES=$(find "$JARWORK" \( -name '*.dylib' -o -name '*.jnilib' \) -type f \
            -exec sh -c 'file "$1" | grep -q Mach-O' _ {} \; -print)
  if [ -n "$NATIVES" ]; then
    while IFS= read -r lib; do
      codesign --force --timestamp --options runtime --sign "$SIGN_ID" "$lib"
      echo "==> Signed native: ${lib#$JARWORK/}"
    done <<< "$NATIVES"
    REL=$(printf '%s\n' "$NATIVES" | sed "s#^$JARWORK/##")
    ( cd "$JARWORK" && jar uf ../BrotherWiFiSetup.jar $REL )
  fi
  rm -rf "$JARWORK"
fi

# 2. Stage jar + runtime resources together. jpackage copies --input into the
#    app's $APPDIR; -Duser.dir=$APPDIR (below) tells AppDir.path() where the
#    resources (wdsw.ini, GIFs, HTML) live. See DEVELOPING.md.
STAGE="build/jpackage-input"
rm -rf "$STAGE"; mkdir -p "$STAGE"
cp build/BrotherWiFiSetup.jar "$STAGE/"
cp -R resources/ "$STAGE/"

# 3. Build the app-image with an embedded runtime. When SIGN_ID is set, let
#    jpackage sign the bundle (inside-out, including the nested JVM runtime)
#    with the Hardened Runtime and our JVM entitlements — required before the
#    app can be notarized. See packaging/java-hardened.entitlements.
OUT="dist/$ARCH"
rm -rf "$OUT"; mkdir -p "$OUT"
SIGN_ARGS=()
if [ -n "$SIGN_ID" ]; then
  # jpackage matches the cert as "Developer ID Application: <key-user-name>";
  # strip that prefix from SIGN_ID if present so either form works.
  KEY_USER="${SIGN_ID#Developer ID Application: }"
  SIGN_ARGS=(--mac-sign --mac-signing-key-user-name "$KEY_USER" \
             --mac-entitlements "$ENTITLEMENTS")
  echo "==> Signing with: $KEY_USER"
fi
jpackage \
  --type app-image \
  --name "$APP_NAME" \
  --app-version "$APP_VERSION" \
  --input "$STAGE" \
  --main-jar BrotherWiFiSetup.jar \
  --main-class defpackage.SetupWizard \
  --icon assets/icon/AppIcon.icns \
  --java-options "-Duser.dir=\$APPDIR" \
  ${SIGN_ARGS[@]+"${SIGN_ARGS[@]}"} \
  --dest "$OUT"

# 4. If not signing with a Developer ID, ad-hoc sign so the app launches at
#    all on Apple Silicon (Gatekeeper still warns; users must right-click →
#    Open on macOS 14 and older, or use Settings → Privacy on 15+).
if [ -z "$SIGN_ID" ]; then
  codesign --force --deep --sign - "$OUT/$APP_NAME.app"
fi

# 4b. Verify the signature/runtime came out as intended.
codesign --verify --deep --strict --verbose=2 "$OUT/$APP_NAME.app" 2>&1 | tail -1 || true
if [ -n "$SIGN_ID" ]; then
  codesign -dvvv "$OUT/$APP_NAME.app" 2>&1 | grep -E 'Authority|flags=' | head -3
fi

# 5. Zip for distribution.
ZIP="dist/Brother.WiFi.Setup-$APP_VERSION-$ARCH.app.zip"
ditto -c -k --sequesterRsrc --keepParent "$OUT/$APP_NAME.app" "$ZIP"

echo "Built: $ZIP"
echo "Test it: unzip elsewhere, right-click → Open, confirm printers/UI load."
