# beans

A coffee bean tracker. Logs beans you own, each time you've bought them with a rating for that bag, and brews you've pulled. Built as a Kotlin Multiplatform app running on Android and iOS, with shared UI via Compose Multiplatform.

## Stack

Kotlin 2.3.21 · Compose Multiplatform 1.10.3 · SQLDelight 2.3.2 · AGP 9.2.0 · Gradle 9.5.0

## Quick start

**Android** (with an emulator running):

```bash
./gradlew :composeApp:installDebug
```

**iOS** (macOS only):

```bash
open iosApp/iosApp.xcodeproj
```

Then hit Run in Xcode.

Most day-to-day code lives in `composeApp/src/commonMain/`.

## Loading the coffee sheet

Open the app once so its database exists, then load the purchases, ratings, notes and espresso pulls from `Coffee  - Sheet1.csv`:

```bash
python3 scripts/import_purchases.py --ios
python3 scripts/import_purchases.py --android
```

It only adds what is missing, so it is safe to run again.

## Docs

- [Setup](docs/setup.md) — environment variables, IDE setup, troubleshooting
- [Database](docs/database.md) — SQLDelight schema reference
- [General](docs/general.md) — stack details and project links
- [Kotlin cheatsheet](docs/kotlin-cheatsheet.md)
- [TODO](docs/TODO.md) — open work
