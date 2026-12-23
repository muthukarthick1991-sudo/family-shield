# How to turn this project into an installable APK

I couldn't compile it inside the Claude workspace (its network blocks Google's
Android SDK servers). Here are two ways to get the APK yourself — pick one.

---

## Option A — GitHub builds it for you (no software to install)

Best if you don't have Android Studio.

1. Create a free account at https://github.com and make a new repository (e.g. `family-shield`).
2. Upload the contents of this project folder to it
   (on the repo page: **Add file → Upload files**, drag everything in, commit).
   Make sure `.github/workflows/build-apk.yml` is included.
3. Go to the **Actions** tab → the "Build APK" workflow runs automatically.
   (If it doesn't, click it and press **Run workflow**.)
4. When it finishes (green tick, ~3–5 min), open the run and download the
   **FamilyShield-debug-apk** artifact at the bottom. Unzip it → `app-debug.apk`.
5. Copy that APK to your Android phone and install it
   (you'll need to allow "Install unknown apps" for your file manager).

That's a **debug** APK — fine for installing on your own phones. For the Play Store
you'd build a signed **release** build (Option B covers signing).

---

## Option B — Android Studio on your computer

Best if you want to change the app or ship a signed release.

1. Install **Android Studio** (free): https://developer.android.com/studio
2. `File → Open` → select this `FamilyShield` folder. Let Gradle sync finish
   (first time downloads the SDK bits automatically).
3. **Build a debug APK:** menu **Build → Build Bundle(s) / APK(s) → Build APK(s)**.
   When done, click **locate** → that's your `app-debug.apk`.
4. **Or just run it:** plug in a phone (USB debugging on) or start an emulator,
   press the green **Run** ▶ button.

### Signed release APK (for distribution)
1. **Build → Generate Signed Bundle / APK → APK**.
2. Create a new keystore (keep the file + passwords safe — you need them for every update).
3. Choose **release**, finish → `app-release.apk`.

---

## Installing on the phone
- Transfer the APK (USB, Google Drive, email to yourself).
- Tap it in a file manager. Android will ask to allow installs from that app once.
- Set up one phone as **Parent** (shows a group code) and the other as
  **Family member**, enter the code, choose what to share.

Nothing runs hidden: the family-member phone shows a permanent "Sharing is ON"
notification whenever anything is shared, and can pause or stop it anytime.
