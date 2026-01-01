# Finly

Personal finance tracker for Android.

## Features

- Multi-currency support (150+ currencies)
- Custom categories
- Search & filter transactions
- Backup/restore (JSON)
- 10+ languages
- Light/dark themes
- Reminders

## Tech Stack

| Layer | Technology |
|-------|------------|
| UI | Jetpack Compose + Material 3 |
| Architecture | MVVM + Clean Architecture |
| DI | Hilt |
| Database | Room |
| Async | Coroutines & Flow |
| Preferences | DataStore |

## Project Structure

```
com.finly.app/
├── common/         # Utilities, extensions
├── data/           # Room DB, repositories
├── di/             # Hilt modules
├── domain/         # Models, use cases, interfaces
├── presentation/   # Screens, ViewModels
├── ui/theme/       # Theming
└── worker/         # Background tasks
```

## Setup

Requires Android Studio, JDK 17, SDK 36.

```bash
git clone https://github.com/yourusername/finly.git
# Open in Android Studio → Sync → Run
```

## Documentation

See [docs/DEVELOPER_TUTORIAL.md](docs/DEVELOPER_TUTORIAL.md) for a comprehensive codebase walkthrough.

## Languages

English, Arabic, Turkish, Spanish, French, German, Hindi, Japanese, Portuguese, Russian
