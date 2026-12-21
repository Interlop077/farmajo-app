# FARMAJO TV (Android TV)

First Android TV prototype for sideload installation. It packages the current `public/` web app inside the APK and serves it locally through AndroidX WebViewAssetLoader. The TV app does not request the screen HTML from Netlify at runtime.

## Build

GitHub Actions workflow: **Build FARMAJO TV APK**. Run it manually from Actions or push a change to `android-tv/` or `public/`. Download the `FARMAJO-TV-APK` artifact from a successful run.

The current prototype uses a debug-signed APK for private sideload testing. It is not a production release signature.

## First launch

Choose Screen 1, Screen 2, or Шашлычная. The choice is saved on the TV. Press Back or Menu on the remote to choose another screen.

## Network requirements

The HTML, local logo/background assets, and `config.js` are packaged in the APK. Supabase data/realtime, remote dish photos/videos, and externally hosted fonts/libraries still require internet access. Netlify is not used to serve the screen page at runtime. Updates to the bundled screen code require building and installing a new APK.
