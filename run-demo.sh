#!/bin/bash
# Run the app in demo mode. Runtime files (wdsw.ini, images, help pages)
# are loaded relative to the working directory, so run from resources/.
cd "$(dirname "$0")/resources"
rm -f /tmp/SetupWiz.lock
java -jar ../build/BrotherWiFiSetup.jar -DEMO
