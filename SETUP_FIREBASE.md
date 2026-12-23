# Turn on live sync between phones (Firebase) — ~5 minutes, free

The app works on one device with no setup. To make the **parent** and **child**
phones talk to each other over the internet, add a free Firebase backend. You
only add one file — the app detects it and switches to cloud sync automatically.

## Steps (you do these once, in your Google account)

1. Go to https://console.firebase.google.com → **Add project** → name it
   (e.g. "Family Shield") → create it (you can disable Analytics).
2. In the project, click **Add app → Android**.
   - **Android package name:** `com.familyshield.app`  (must match exactly)
   - Register the app.
3. Download the **google-services.json** file it gives you.
4. Put that file in the repo at **`app/google-services.json`**
   (same folder as `app/build.gradle.kts`).
   - On GitHub web: open the `app` folder → **Add file → Upload files** → upload it.
5. In the Firebase console left menu:
   - **Build → Firestore Database → Create database** (start in test mode, or paste
     the rules from `firestore.rules`).
   - **Build → Authentication → Get started → enable "Anonymous"** sign-in.
6. Rebuild the APK (the Actions tab rebuilds automatically after you upload the file).

That's it. The next build detects `google-services.json`, and both phones using
the same group code will sync location, screen-time, alerts and SOS live.

## Security
`app/google-services.json` is **not secret** (it only identifies your project),
but your Firestore **rules** are what protect the data. Use `firestore.rules` in
this repo as a starting point and tighten before real use.

> Note: `.gitignore` currently ignores `app/google-services.json` for local Android
> Studio builds. If you build via GitHub Actions, upload the file to the repo so CI
> can see it (or remove that line from `.gitignore`).
