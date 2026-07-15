# BAV Train Audit

[![License: AGPL v3](https://img.shields.io/badge/License-AGPL_v3-blue.svg)](https://www.gnu.org/licenses/agpl-3.0)

Android tablet application for operational inspections of freight trains for the Swiss Federal Office of Transport (BAV/FOT).

Published as open source in accordance with [Article 9 EMOTA](https://www.fedlex.admin.ch/eli/cc/2023/682/de#art_9) (Swiss Federal Act on the Use of Electronic Means to Carry Out Official Tasks).

---

## Overview

BAV Train Audit enables field inspectors to conduct structured offline inspections of freight trains and wagons. Inspectors can import train and master data, record defects against the BAV error catalogue, and generate PDF inspection reports directly on Android tablets.

---

## Technology Stack

| Component | Technology |
|---|---|
| Language | Kotlin |
| UI | Jetpack Compose with Material 3 |
| Architecture | MVVM (ViewModel + Koin DI) |
| Database | Room (SQLite, version 3) |
| CSV processing | Apache Commons CSV |
| PDF generation | iText 8 (AGPL v3) |
| Async | Kotlin Coroutines & Flow |
| Navigation | Jetpack Navigation Compose |

---

## Prerequisites

| Tool | Version |
|---|---|
| Android Studio | Hedgehog or newer |
| JDK | **17** |
| Android SDK | API 35 (target), API 26 (min) |
| Kotlin | 1.9.22 |

---

## Project Structure

```
app/src/main/java/ch/collanasolutions/bavtrainaudit/
├── data/
│   ├── local/
│   │   ├── database/          # Room database setup
│   │   ├── entities/          # Room entities
│   │   └── dao/               # Data Access Objects
│   ├── repository/            # Repository implementations
│   ├── mappers/               # Entity <-> State mappers
│   ├── csv/                   # CSV import/export (Apache Commons CSV, semicolon delimiter)
│   ├── pdf/                   # PDF report generation (iText 8)
│   ├── email/                 # Email export helpers
│   └── service/               # DatabaseService facade
├── ui/
│   ├── screens/
│   │   ├── imports/           # Data import screen
│   │   ├── info/              # Train info screen
│   │   ├── overview/          # Train overview screen
│   │   ├── wagonerrors/       # Wagon error entry screen
│   │   └── wagonoverview/     # Wagon overview screen
│   ├── common/                # Shared composables
│   │   └── form/              # Custom form-field framework
│   └── state/
│       ├── data/              # UI state classes
│       ├── enums/             # Enums (TrainLanguage, etc.)
│       └── viewmodels/        # Koin-injected ViewModels
└── di/                        # Koin modules (appModule, databaseModule, viewModelModule)
```

---

## Setup

1. **Clone the repository**
   ```bash
   git clone <repository-url>
   cd BAV_train_audit
   ```

2. **google-services.json**
   The file `app/src/dev/google-services.json` is not included in the repository (Firebase credentials). For local dev builds, obtain it from the project maintainer or generate one from your own Firebase project.

3. **Open in Android Studio**
   - Open Android Studio and select the project directory
   - Wait for Gradle sync to complete

---

## Build

```bash
# Dev flavor debug build
./gradlew assembleDevDebug --no-daemon --no-configuration-cache

# Dev flavor release build (requires signing env vars)
./gradlew assembleDevRelease --no-daemon --no-configuration-cache

# Unit tests
./gradlew :app:testDevDebugUnitTest --no-daemon --no-configuration-cache

# Install on connected device
./gradlew installDevDebug --no-daemon --no-configuration-cache
```

### Product flavors

| Flavor | App ID suffix | Purpose |
|---|---|---|
| `dev` | `.dev` | Development / Firebase App Distribution |
| `staging` | `.test` | Staging / acceptance testing |
| `prod` | (none) | Production (Play Store AAB) |

### Release signing

Release builds require these environment variables:

```
S1M_KEYSTORE      # Path to the signing keystore file
KEYSTORE_PASSWORD # Keystore password
KEY_ALIAS         # Key alias
```

---

## Features

- Import master data and train lists from CSV (semicolon-delimited BAV format)
- Structured wagon defect recording using the BAV error catalogue
- Wagon-level status tracking including "Not Present" state
- PDF inspection report generation
- CSV export of inspection results
- Email export of reports
- Offline-first — no network required during inspections
- Full multilingual support: German, French, Italian, English

---

## Multilingual Content

User-visible text for domain data (error codes, station names, measures) is stored as parallel columns per language in the database, not via Android string resources. The `TrainLanguage` enum gates all display logic. Supported languages: `DE`, `FR`, `IT`, `EN`.

---

## Database

Room database (`bav_train_audit.db`, version 3). Schema exports are committed to `app/schemas/`. UTF-8 encoding is enforced on database creation for correct handling of German and French characters.

> **Note:** The database uses `fallbackToDestructiveMigration()` in the dev flavor. For production schema changes, write a proper `Migration` and bump the version.

---

## Contributing

See [CONTRIBUTING.md](CONTRIBUTING.md) for how to report bugs, request features, and submit pull requests.

---

## Security

See [SECURITY.md](SECURITY.md) for the vulnerability disclosure policy.

---

## License

This project is licensed under the **GNU Affero General Public License v3.0**.
See [LICENSE](LICENSE) for the full text.

Copyright (C) 2025 Collana Solutions AG

This software is published as open source in compliance with Article 9 of the Swiss Federal Act on the Use of Electronic Means to Carry Out Official Tasks (EMOTA/EMBAG).

---

## Contact

Collana Solutions AG
- Website: https://collanasolutions.ch
- Email: info@collanasolutions.ch

---

**Version:** 1.0.15
**Last Updated:** July 2025
