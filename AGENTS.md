# AGENTS.md

Android tablet app for BAV freight-train inspections. Package: `ch.collanasolutions.bavtrainaudit`.

## Build / toolchain

- Single Gradle module: `:app`. The `shared/` directory contains orphan KMP-style files (`com.sensormonitor.*`) NOT included in `settings.gradle.kts` — ignore unless explicitly wiring it in.
- **Java/Kotlin target = 17**, not 21. `README.md` says JDK 21 but `app/build.gradle.kts` pins `JavaVersion.VERSION_17` / `jvmTarget = "17"` and Azure CI uses `JAVA_HOME_17_X64`. Trust the build files.
- Gradle 8.x with **configuration cache enabled** (`org.gradle.configuration-cache=true`). CI disables it (`--no-configuration-cache`) — do the same if a task is non‑cache‑safe.
- Room uses **KSP** (not kapt): `id("com.google.devtools.ksp")`, plus `ksp("androidx.room:room-compiler:...")`.
- Compose compiler `1.5.10` is pinned to Kotlin `1.9.22`. Bumping Kotlin requires bumping `composeOptions.kotlinCompilerExtensionVersion` and the KSP plugin version in lockstep.

## Commands

```
./gradlew assembleDevDebug              # dev flavor, debug
./gradlew assembleDevRelease            # what CI builds for development branch (needs signing env)
./gradlew assembleStagingRelease        # CI build when pipeline var `test=true`
./gradlew bundleProdRelease             # CI build for master branch (AAB)
./gradlew test                          # JVM unit tests
./gradlew :app:testDevDebugUnitTest     # one variant
./gradlew connectedDevDebugAndroidTest  # instrumented tests (device needed)
./gradlew installDevDebug
```

> **Always append `--no-daemon --no-configuration-cache` to every Gradle command run locally by agents.** Example: `./gradlew :app:testDevDebugUnitTest --no-daemon --no-configuration-cache`

Release builds require these env vars (otherwise Gradle config fails because `file(System.getenv(...))` resolves to null):
`S1M_KEYSTORE`, `KEYSTORE_PASSWORD`, `KEY_ALIAS`.

APK output names are customized in `app/build.gradle.kts`: `BAV_[buildType]_[flavor]_[version].apk`.

## Product flavors

Dimension `version` -> `dev` (`.dev` appId suffix), `staging` (`.test`), `prod`. Pipeline maps:
- branch `development` + var `test!=true` -> `assembleDevRelease` -> Firebase App Distribution
- branch `development` + var `test=true` -> `assembleStagingRelease` -> Firebase
- branch `master` -> `bundleProdRelease` -> AAB artifact

`app/src/dev/google-services.json` exists but **no Firebase Gradle plugin is applied** — the file is currently inert; Firebase distribution happens via Firebase CLI in CI, not the SDK.

## Architecture (actual, not what README claims)

README mentions Clean Architecture / `domain/` / `usecase/` — those folders do NOT exist. Real layout under `app/src/main/java/ch/collanasolutions/bavtrainaudit/`:

- `data/local/{entities,dao,database}` — Room (DB name `bav_train_audit.db`, version 3, `exportSchema = true`, schemas in `app/schemas/`).
- `data/repository/`, `data/mappers/`, `data/csv/`, `data/pdf/`, `data/email/`, `data/service/` (`DatabaseService` + `DatabaseServiceImp` aggregate facade).
- `ui/screens/{imports,info,overview,wagonerrors,wagonoverview}` — Compose screens, with per-screen `composables/` subfolders.
- `ui/common/` shared composables; `ui/common/form/` is the custom form-field framework (`CustomField` + `FormField` + renderers).
- `ui/state/{data,enums,viewmodels}` — UI state holders and Koin-injected ViewModels. See `ui/state/README.md`: every state class exposes `toDatabase()` / `fromDatabase(...)`; nesting is `TrainInfoState -> WagonDataState -> WagonErrorEntryState -> WagonErrorCodeState`. Keep this convention when adding state classes.
- `di/` — Koin modules: `appModule` includes `databaseModule` + `viewModelModule`. Start Koin in `TrainAuditApplication`.

Room DB uses `fallbackToDestructiveMigration()` — **schema changes wipe user data**. For anything beyond dev, write a real `Migration` and bump `version`. Always commit the new JSON in `app/schemas/` (exportSchema is on).

## Conventions / gotchas

- DB encoding is forced to UTF-8 in `onCreate` for German/French characters; preserve this if rebuilding the database setup.
- CSV parsers use Apache Commons CSV with **semicolon delimiter** (BAV source files). Source CSVs live in `docs/` and `requirements/`.
- PDF generation uses **iText 7** (`com.itextpdf:itext7-core` — AGPL/commercial; keep this in mind for licensing).
- Multilingual content (DE/FR/IT/EN) is stored as parallel columns per entity, not via Android resources. `TrainLanguage` enum gates display.
- `firebender.json` at repo root currently contains a **plaintext Zeplin access token**. Treat as a secret leak — do not propagate, and flag to the user before committing changes that touch it.
- `local.properties` is git-ignored but **currently committed** at the repo root; do not edit/commit it.
- Search/filter in `SelectFieldRenderer.kt` uses a 3-tier ranking (exact -> starts-with -> contains) capped at 50 results — preserve when modifying.

## Tests

- No instrumented or unit tests of substance currently exist beyond the default scaffolding. CI does **not** publish JUnit results (`publishJUnitResults: false`). Adding tests is fine but don't assume an existing harness.

## Reference docs in-repo (verify before trusting)

- `README.md` — partially stale (JDK version, Clean Architecture claim).
- `docs/DATABASE_STRUCTURE.md`, `docs/IMPORT_GUIDE.md` — schema/import details.
- `IMPLEMENTATION_SUMMARY.md`, `SEARCH_SORTING_IMPLEMENTATION.md` — historical change logs.
- `requirements/` — original spec PDFs and email templates.
- `before_azure-pipelines.yaml` — old pipeline; `azure-pipelines.yaml` is the live one.
