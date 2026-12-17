#!/usr/bin/env bash
# Builds the iOS app and exports an installable .ipa. Run this on macOS with Xcode 15+.
#
#   ./scripts/make_ipa.sh                 # development export (installs on registered devices)
#   METHOD=ad-hoc ./scripts/make_ipa.sh   # ad-hoc export
#   METHOD=app-store-connect ./scripts/make_ipa.sh
#
# Set TEAM_ID in iosApp/Configuration/Config.xcconfig (or export TEAM_ID) before running.
set -euo pipefail
cd "$(dirname "$0")/.."

METHOD="${METHOD:-development}"
TEAM_ID="${TEAM_ID:-$(grep -E '^TEAM_ID=' iosApp/Configuration/Config.xcconfig | cut -d= -f2- | tr -d ' ')}"

if [ -z "${TEAM_ID}" ]; then
  echo "No TEAM_ID. Put your Apple Team ID in iosApp/Configuration/Config.xcconfig (TEAM_ID=XXXXXXXXXX)." >&2
  exit 1
fi

echo "==> Archiving (team ${TEAM_ID})"
xcodebuild \
  -project iosApp/iosApp.xcodeproj \
  -scheme iosApp \
  -configuration Release \
  -archivePath build/Atlas.xcarchive \
  -destination 'generic/platform=iOS' \
  DEVELOPMENT_TEAM="${TEAM_ID}" \
  -allowProvisioningUpdates \
  archive

echo "==> Exporting .ipa (method: ${METHOD})"
sed "s|<string>development</string>|<string>${METHOD}</string>|" scripts/ExportOptions.plist > build/ExportOptions.plist
xcodebuild \
  -exportArchive \
  -archivePath build/Atlas.xcarchive \
  -exportPath build/ipa \
  -exportOptionsPlist build/ExportOptions.plist \
  -allowProvisioningUpdates

echo
echo "Done. Your .ipa:"
ls -1 build/ipa/*.ipa
echo
echo "Install on a registered iPhone:  xcrun devicectl device install app --device <UDID> build/ipa/*.ipa"
echo "(or drag the .ipa into Apple Configurator / Xcode's Devices window)"
