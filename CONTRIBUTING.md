# Contributing to BAV Train Audit

Thank you for your interest in contributing to BAV Train Audit. This project is published as open source in accordance with Article 9 of the Swiss Federal Act on the Use of Electronic Means to Carry Out Official Tasks (EMOTA/EMBAG).

Contributions in **German, French, Italian, or English** are all welcome.

---

## Table of Contents

- [Reporting Bugs](#reporting-bugs)
- [Requesting Features](#requesting-features)
- [Development Setup](#development-setup)
- [Branching and Pull Requests](#branching-and-pull-requests)
- [Code Conventions](#code-conventions)
- [License](#license)

---

## Reporting Bugs

Please open an issue and include:

- A clear description of the problem
- Steps to reproduce
- Expected vs. actual behaviour
- Device model and Android version
- App version (visible in the app settings / about screen)

---

## Requesting Features

Open an issue with the label `enhancement`. Describe the use case and the expected behaviour. Keep in mind that the app is scoped to BAV freight-train operational inspections and changes must remain compatible with the BAV error catalogue and inspection workflow.

---

## Development Setup

### Prerequisites

| Tool | Version |
|---|---|
| Android Studio | Hedgehog or newer |
| JDK | **17** (not 21) |
| Android SDK | API 35 (target), API 26 (min) |
| Gradle | 8.x (wrapper included) |

### Build

```bash
# Debug build (dev flavour)
./gradlew assembleDevDebug --no-daemon --no-configuration-cache

# Unit tests
./gradlew :app:testDevDebugUnitTest --no-daemon --no-configuration-cache
```

### google-services.json

The `app/src/dev/google-services.json` file is excluded from the repository (contains Firebase credentials). For local dev builds you can either:
- Obtain the file from the project maintainer, or
- Create a placeholder Firebase project and generate your own `google-services.json`

---

## Branching and Pull Requests

1. Fork the repository
2. Create a feature branch from `development`:
   ```bash
   git checkout -b feature/your-feature-name
   ```
3. Make your changes following the code conventions below
4. Ensure the project builds without errors:
   ```bash
   ./gradlew assembleDevDebug --no-daemon --no-configuration-cache
   ```
5. Open a pull request against the `development` branch
6. Describe what the PR changes and why

Branch naming:
- `feature/` — new functionality
- `fix/` — bug fixes
- `chore/` — maintenance, dependency updates, refactoring

---

## Code Conventions

### General

- **Language:** Kotlin only; no new Java files
- **Target:** Java/Kotlin 17 (`JavaVersion.VERSION_17` / `jvmTarget = "17"`)
- **UI:** Jetpack Compose — no new XML layouts
- **DI:** Koin — add new dependencies to `di/appModule`, `di/databaseModule`, or `di/viewModelModule`
- **Database:** Room with KSP — always export schema (`exportSchema = true`) and commit the generated JSON in `app/schemas/`; write a real `Migration` for any schema change (do not rely on `fallbackToDestructiveMigration` beyond dev)

### State and architecture

Follow the existing nesting convention documented in `ui/state/README.md`:

```
TrainInfoState -> WagonDataState -> WagonErrorEntryState -> WagonErrorCodeState
```

Every state class must expose `toDatabase()` / `fromDatabase(...)`.

### Multilingual content

New data fields that have user-visible text must be added as parallel columns per language (DE/FR/IT/EN), not via Android string resources. Use the `TrainLanguage` enum to gate display.

### Commit messages

Use the existing format: `[type] short description`

Examples:
```
[feat] add export filter by date range
[fix] correct column alignment in WagonErrorListHeader
[chore] bump Room to 2.7.0
```

### SPDX headers

Every new `.kt` source file under `app/src/main` must start with:

```kotlin
// SPDX-FileCopyrightText: 2025 Collana Solutions AG
// SPDX-License-Identifier: AGPL-3.0-or-later
//
```

---

## License

By contributing to this project, you agree that your contributions will be licensed under the **GNU Affero General Public License v3.0** — the same license that covers the project. See [LICENSE](LICENSE) for the full text.
