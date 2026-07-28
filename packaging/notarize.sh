#!/bin/bash
#
# notarize.sh — notarize + staple a signed build, then wrap it in a notarized
# DMG. Run once per architecture after package.sh has produced a Developer-ID
# signed app (SIGN_ID set).
#
# Prereqs:
#   - dist/<arch>/Brother WiFi Setup.app already signed (package.sh + SIGN_ID)
#   - notarytool credentials stored in a keychain profile, e.g.:
#       xcrun notarytool store-credentials brother-notary \
#         --apple-id you@example.com --team-id TEAMID --password <app-pw>
#
# Usage:
#   SIGN_ID="Developer ID Application: Name (TEAMID)" \
#     ./packaging/notarize.sh <arm64|x86_64> [version] [notary-profile]
set -euo pipefail
cd "$(dirname "$0")/.."

ARCH="${1:?arch required: universal, arm64, or x86_64}"
VERSION="${2:-1.1.1}"
PROFILE="${3:-brother-notary}"
SIGN_ID="${SIGN_ID:?set SIGN_ID to your Developer ID Application identity}"
APP_NAME="Brother WiFi Setup"
APP="dist/$ARCH/$APP_NAME.app"
[ -d "$APP" ] || { echo "No signed app at $APP — build it first" >&2; exit 1; }

# Universal ships as one chip-agnostic download; per-arch keeps arch in the name.
if [ "$ARCH" = "universal" ]; then
  DMG="dist/Brother-WiFi-Setup.dmg"
else
  DMG="dist/Brother.WiFi.Setup-$VERSION-$ARCH.dmg"
fi

submit() { # $1 = path to a zip/dmg to notarize (blocks until Apple responds)
  echo "==> Submitting $(basename "$1") to Apple notary service (waits)…"
  xcrun notarytool submit "$1" --keychain-profile "$PROFILE" --wait
}

# 1. Notarize + staple the .app. notarytool needs a zip/dmg/pkg as transport;
#    the ticket is stapled onto the .app itself so it works once dragged out.
APPZIP="dist/notarize-$ARCH.zip"
ditto -c -k --keepParent "$APP" "$APPZIP"
submit "$APPZIP"
xcrun stapler staple "$APP"
rm -f "$APPZIP"

# 2. Build the DMG from the now-stapled app.
STAGE="build/dmg-$ARCH"; rm -rf "$STAGE"; mkdir -p "$STAGE"
cp -R "$APP" "$STAGE/"
ln -s /Applications "$STAGE/Applications"
hdiutil create -quiet -volname "$APP_NAME" -srcfolder "$STAGE" -ov -format UDZO "$DMG"

# 3. Sign, notarize, and staple the DMG itself, so the downloaded container is
#    notarized too (not just the app inside it).
codesign --force --sign "$SIGN_ID" "$DMG"
submit "$DMG"
xcrun stapler staple "$DMG"

# 4. Confirm Gatekeeper accepts it with no prompt.
echo "==> Gatekeeper verdict for $DMG:"
spctl -a -t open --context context:primary-signature -vv "$DMG" 2>&1 | head -3
xcrun stapler validate "$DMG" 2>&1 | tail -1
echo "Done: $DMG"
