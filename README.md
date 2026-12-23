# Family Shield — Transparent Family-Safety App (Android)

A consent-first, **non-covert** family-safety app with two modes in one codebase:
**Parent** (dashboard) and **Child / family member** (what-I-share). It is built to be
legally and ethically acceptable: the monitored person always knows, always consents,
and can always pause or stop.

---

## Why this is legally defensible (and KidsGuard-style apps are not)

| Design choice | Family Shield | Covert "spy" apps |
|---|---|---|
| App icon | Always visible | Hidden |
| Persistent notification while sharing | **Yes, non-dismissible** | None |
| Message / call-log / keylog capture | **Never** | Yes |
| Mic / camera / screen recording | **Never** | Silent capture |
| Consent | Explicit, itemised, timestamped, revocable | None |
| Can the user pause/stop? | **Yes, anytime** | No |

Under India's IT Act (§43, §66E, §72) and similar laws elsewhere, secretly intercepting
another person's communications is an offence. Transparent, consented location/screen-time
sharing — the Google Family Link model — is lawful. This app follows that model.

> Still get written consent from any adult, and for a child use it within your rights as a
> parent/guardian. This project is not legal advice.

---

## What it does

**Child/family-member mode**
- Itemised opt-in: location, app-usage summary, daily screen-time, place alerts.
- A permanent foreground-service notification whenever anything is shared.
- One-tap **Pause** and **Change what I share**; **Leave group & reset**.
- Uses only official APIs: `FusedLocationProvider`, `UsageStatsManager`
  (Usage Access is granted by hand in Settings — it cannot be enabled silently).

**Parent mode**
- Generates a 6-char group code to share.
- Dashboard that shows **only** what each member consented to.
- Geofence/place-alert scaffolding (`GeofenceReceiver`).

---

## Build it

1. Install **Android Studio** (Koala/Ladybug or newer).
2. `File > Open` → select this `FamilyShield` folder.
3. Let Gradle sync (it downloads Gradle 8.9 + the Android SDK components).
4. Plug in a device or start an emulator (API 26+), then **Run**.

CLI alternative (needs Gradle 8.9+ and the Android SDK):
```bash
gradle wrapper        # generates the full wrapper once
./gradlew assembleDebug
# APK at app/build/outputs/apk/debug/app-debug.apk
```

### Permissions you'll grant on the device (manually — by design)
- Location (incl. "Allow all the time" for background) — only if you enabled location sharing.
- Notifications (Android 13+).
- **Usage Access**: Settings → Special app access → Usage access → Family Shield → Allow.

---

## Turn on real cloud sync (optional)

Out of the box, sync just logs locally (`LoggingSyncRepository`) so it builds with zero setup.
To make parent/child devices talk to each other:

1. Create a Firebase project → add an Android app with id `com.familyshield.app`.
2. Download `google-services.json` into `app/`.
3. In `build.gradle.kts` (root + app), uncomment the `google-services` plugin and the
   Firebase dependencies.
4. In `sync/SyncRepository.kt`, uncomment `FirestoreSyncRepository` and set
   `Sync.repo = FirestoreSyncRepository()`.
5. Add Firestore security rules so a member can only write to their own group/member doc,
   and only the group's parent can read members. (Starter rules in `firestore.rules`.)

---

## Project layout

```
app/src/main/java/com/familyshield/app/
  FamilyShieldApp.kt        App class + notification channel
  MainActivity.kt           Compose host
  data/                     Models, DataStore prefs, consent record
  consent/ (in ui/)         Itemised opt-in screen
  child/                    Location + usage collectors (official APIs only)
  service/                  Visible foreground service + boot receiver
  parent/                   Geofence receiver
  sync/                     Repository abstraction + WorkManager periodic sync
  ui/                       Compose screens + navigation + ViewModel
```

## Extending it responsibly
Good next features that keep the transparent model: web-content filtering with the child's
awareness, app time-limits the child can see, SOS/check-in button, battery alerts. Avoid
anything that reads private content or runs without the visible notification.
