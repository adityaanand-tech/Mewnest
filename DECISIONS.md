# Architectural Decisions

1. **Package name (`com.mewnest.pet`)**: Chosen to match the app name **Mewnest**.
2. **Manual Dependency Injection (`AppContainer`)**: Chosen over Hilt for v1.0 to keep build times fast, avoid annotation-processing complexity on AGP 9.x, and keep constructor dependencies explicit.
3. **Offline-first (`minSdk = 26`, `targetSdk = 36`)**: No `INTERNET` permission in `AndroidManifest.xml`. All persistence is local via Room.
4. **Stat floor of 10**: Stats range `0..100` and never drop below `10` in v1.0 so the pet never dies or punishes players harshly.
5. **Pure Kotlin `game` package**: Zero Android imports inside `com.mewnest.pet.game` so all decay math and state-machine behavior run in fast JVM unit tests with an injected `java.time.Clock`.
6. **SVG Path Data Art (`200x200` viewBox)**: All pet layers are stored as SVG `d="..."` path strings parsed via Compose `PathParser` and drawn on `Canvas`—no raster sprites or raw `.svg` file loading.
7. **Optional Background Overlay Pet (`SYSTEM_ALERT_WINDOW` + `specialUse` FGS)**: Added an opt-in floating overlay pet (`PetOverlayService`) in v1.0 per user request so the pet can roam on screen when Mewnest is in the background, while keeping it disabled until the user grants overlay permission.

