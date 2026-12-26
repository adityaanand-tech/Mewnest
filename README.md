> [!NOTE]
> **100% Local & Private:** Everything in Mewnest runs locally on your phone. We do not collect, track, or upload any personal data, analytics, or usage stats — there are no ads, no accounts, and no `INTERNET` permission in the app.

<div align="center">
  <img src="docs/mewnest-logo.png" width="128" height="128" alt="Mewnest App Logo" />
  <h1>Mewnest</h1>
  <p><strong>A free, offline Android virtual pet that lives in a cozy meadow — and walks over your other apps.</strong></p>
  <p>
    <a href="https://github.com/adityaanand-tech/Mewnest/releases/latest"><strong>Download Latest APK</strong></a>
    &nbsp;·&nbsp;
    <a href="https://adityaanand-tech.github.io/Mewnest/"><strong>Interactive Preview &amp; Setup Guide</strong></a>
    &nbsp;·&nbsp;
    <a href="docs/privacy.html"><strong>Offline Privacy Note</strong></a>
  </p>
  <p>Android 8.0+ (API 26) · Targets Android 16 (API 36) · Zero Ads · Zero Internet Permissions · Built by <strong>Aditya Anand</strong></p>
</div>

---

## Download & Install on Android

1. **Download the APK:** Open [**GitHub Releases**](https://github.com/adityaanand-tech/Mewnest/releases/latest) on your Android phone and tap the latest `.apk` file under **Assets**.
2. **Allow installation & Play Protect check:** Open the downloaded `.apk` from Chrome or your Files app. If Android asks about unknown apps, tap **Settings** → switch on **Allow from this source** → go back and tap **Install**. *(Because Mewnest is an independent release outside Google Play, Play Protect may show "Unrecognized developer" — tap **More details** → **Install anyway** only on signed releases verified against the `.sha256` checksum.)*
3. **Open Mewnest:** Complete the quick 3-step welcome cards to pick your companion and start playing.

---

## First-Time Setup Guide

1. **Choose from 20 cats & dogs:** Tap **10 Cats** or **10 Dogs**, cycle through breeds with `<` and `>`, give your pet a name (up to 20 characters), swipe the quick care tips, and tap **Let’s Play**.
2. **Enable care reminders *(Android 13+)*:** Tap **Feed** at the bottom and drop a **Treat**, **Kibble**, or **Fish** onto your pet. Mewnest prompts **"Care reminders for &lt;Pet&gt;"** — tap **Allow** to get gentle reminders (max 1 every 4 hours, silent during sleep and `22:00–08:00` quiet hours).
3. **Walk your pet over other apps *(Optional)*:** Open **Settings** (top-right) → enable **Display pet in background** → tap **Open Settings** → toggle on **Allow display over other apps**, then minimize Mewnest. *(On Android 13–15, if the toggle is greyed out as "Restricted setting", tap **Open App Info** in the prompt → tap the **⋮** menu at the top right → **Allow restricted settings**, then enable the toggle.)* Drag the floating pet anywhere on screen, or tap/return via notification.

---

## Features & Pet Roster

### 20 Unlocked Breeds

- **10 Cats:** Grey Tabby, Ginger Tabby, Tuxedo, Calico, Siamese, Russian Blue, Ragdoll, Bengal, Midnight Cat, Snow Persian
- **10 Dogs:** Shiba Inu, Corgi, Golden Pup, Husky, Beagle, Pug, Dalmatian, Frenchie, Choco Lab, Samoyed

### Daily Care & Moods

- **Feed:** Drag or tap to drop **Treat** (`+15` hunger), **Kibble** (`+25`), or **Fish** (`+40`) with flying crumbs and chew sounds.
- **Pet & Play:** Tap/stroke for hearts (`+5` happiness, 5 s cooldown), flick the **Ball** for your pet to chase back (`+15` happiness), or scrub with bubbles (`+40` cleanliness).
- **Day & Night Living:** Meadow art shifts automatically by local time (`06:00–18:59` day / `19:00–05:59` night); offline timestamps calculate gentle decay capped at 24 hours and floored at `10` so pets never die.
- **All Vector Artwork:** Every pet layer, expression, meadow hill, and adaptive app icon is rendered cleanly from vector path data (`200×200` viewBox, zero raster sprites).

---

## Privacy & Security

Mewnest is built **100% offline**:

- **Zero network access:** The Android manifest declares no `INTERNET` permission and bundles no analytics or ad SDKs.
- **No external backups:** `allowBackup="false"` with explicit Android 12+ data-extraction exclusions keeps local Room save data (`mewnest.db`) on-device.
- **Minimal permissions:** Requests only optional `POST_NOTIFICATIONS`, `SYSTEM_ALERT_WINDOW`, and `FOREGROUND_SERVICE_SPECIAL_USE` when enabled by you — zero background location, contacts, storage, or overlay-hiding permissions.

---

## Build From Source

Want to inspect the code or build an APK yourself?

```powershell
# Run all 48 unit tests
.\gradlew.bat testDebugUnitTest

# Build debug APK (ready for local adb install)
.\gradlew.bat assembleDebug

# Build minified release APK and Play Store App Bundle (.aab)
.\gradlew.bat assembleRelease bundleRelease
```

> **Automated GitHub Releases (`.github/workflows/release.yml`):** Pushing any `v*` tag (or running **Actions → Release APK → Run workflow**) runs unit tests, Lint, builds the minified `assembleRelease` APK, signs it via `apksigner` (using persistent `RELEASE_KEYSTORE_*` secrets when configured, or an ephemeral RSA-2048 release cert otherwise), and publishes `Mewnest-<tag>.apk` + `.sha256` to GitHub Releases.

### Project Structure

```text
app/src/main/java/com/mewnest/pet/
  ui/       Compose screens, Canvas pet renderer, Settings, Onboarding, PetSelector
  art/      SVG path constants (`200x200` viewBox), 20 breeds, day/night garden scenes
  game/     Pure Kotlin state machine, roaming bounds, stats decay, GameBalance, sanitizer
  data/     Room database, DAOs, migrations, offline PetRepository
  work/     WorkManager hourly ReminderWorker, Notifications, PetOverlayService
  audio/    SoundPool short sound effects
docs/       GitHub Pages showcase website, interactive simulator, and post-install setup guide
```
