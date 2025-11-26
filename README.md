# BAV Train Audit

Mobile application for operational inspections of freight trains for the Swiss Federal Office of Transport (BAV).

## Project Overview

This Android native application enables offline inspection and auditing of cargo trains and wagons. Inspectors can import train data, record defects, and generate PDF reports directly on tablets in the field.

## Technology Stack

- **Language**: Kotlin
- **UI Framework**: Jetpack Compose with Material 3
- **Architecture**: MVVM with Clean Architecture
- **Dependency Injection**: Koin
- **Database**: Room (SQLite)
- **CSV Processing**: Apache Commons CSV
- **PDF Generation**: iText 7
- **Async**: Kotlin Coroutines & Flow
- **Navigation**: Jetpack Navigation Compose

## Prerequisites

- Android Studio Hedgehog (2023.1.1) or newer
- JDK 21
- Android SDK 34
- Kotlin 1.9.22

## Project Structure

```
app/src/main/java/ch/collanasolutions/bavtrainaudit/
├── data/
│   ├── local/
│   │   ├── database/      # Room database
│   │   ├── entities/      # Room entities
│   │   └── dao/           # Data Access Objects
│   ├── repository/        # Repository pattern implementation
│   └── csv/               # CSV import/export utilities
├── domain/
│   ├── model/             # Domain models
│   └── usecase/           # Business logic
├── ui/
│   ├── screens/           # Compose screens
│   ├── navigation/        # Navigation setup
│   └── theme/             # Material 3 theme
├── di/                    # Koin dependency injection modules
└── util/                  # Utility classes
```

## Setup Instructions

1. **Clone the repository**
   ```bash
   git clone <repository-url>
   cd BAV_train_audit
   ```

2. **Open in Android Studio**
   - Open Android Studio
   - Select "Open an existing project"
   - Navigate to the project directory
   - Wait for Gradle sync to complete

3. **Run the application**
   - Connect an Android device or start an emulator
   - Click "Run" or press Shift+F10
   - Select your device/emulator

## Build & Run

```bash
# Build debug APK
./gradlew assembleDebug

# Build release APK
./gradlew assembleRelease

# Run tests
./gradlew test

# Run on connected device
./gradlew installDebug
```

## Features (Planned)

- ✅ Project setup with Jetpack Compose
- ⏳ Master data import (CSV)
- ⏳ Train list import (CSV)
- ⏳ Offline inspection workflow
- ⏳ Error code catalog
- ⏳ PDF report generation
- ⏳ Email integration
- ⏳ Multi-language support (DE, FR, IT, EN)

## Configuration

### Minimum Requirements
- **Min SDK**: 26 (Android 8.0)
- **Target SDK**: 34 (Android 14)
- **Screen**: Tablet optimized (landscape mode)

## License

[To be determined - Open Source as per EMBAG requirements]

## Contact

Collana Solutions AG
- Website: https://collana.com
- Email: info@collana.com

---

**Version**: 1.0.0
**Last Updated**: November 2025
