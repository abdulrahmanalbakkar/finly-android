# 💰 Finly - Personal Money Manager

<p align="center">
  <img src="app/src/main/res/mipmap-xxxhdpi/ic_launcher.webp" width="120" alt="Finly Logo"/>
</p>

<p align="center">
  <strong>A beautiful, modern personal finance tracker built with Jetpack Compose</strong>
</p>

<p align="center">
  <img src="https://img.shields.io/badge/Platform-Android-green.svg" alt="Platform"/>
  <img src="https://img.shields.io/badge/Language-Kotlin-blue.svg" alt="Language"/>
  <img src="https://img.shields.io/badge/UI-Jetpack%20Compose-purple.svg" alt="UI"/>
  <img src="https://img.shields.io/badge/Architecture-MVVM%20%2B%20Clean-orange.svg" alt="Architecture"/>
</p>

---

## ✨ Features

- 📊 **Dashboard** — Track total balance, income, and expenses at a glance
- 💳 **Multi-Currency** — Support for 150+ currencies with localized names
- 🏷️ **Categories** — Organize transactions with default and custom categories
- 🔍 **Search & Filter** — Find transactions by text, date, or category
- 🌍 **Localization** — 10+ languages including Arabic, Turkish, Spanish, and more
- 🎨 **Dark Mode** — Beautiful dark and light themes
- 💾 **Backup/Restore** — Export and import your data as JSON
- 📱 **Responsive** — Optimized for both portrait and landscape modes

---

## 🛠️ Tech Stack

| Layer | Technology |
|-------|------------|
| **UI** | Jetpack Compose + Material 3 |
| **Architecture** | MVVM + Clean Architecture |
| **DI** | Hilt |
| **Database** | Room |
| **Async** | Kotlin Coroutines & Flow |
| **State** | StateFlow + Compose State |
| **Preferences** | DataStore |
| **Serialization** | Kotlinx Serialization |

---

## 📁 Architecture

```
com.finly.app/
├── common/              # Utilities, formatters, extensions
├── data/
│   ├── local/           # Room database, DAOs, entities
│   └── repository/      # Repository implementations
├── di/                  # Hilt dependency injection modules
├── domain/
│   ├── model/           # Domain models (Transaction, Category, etc.)
│   ├── repository/      # Repository interfaces
│   └── usecase/         # Business logic use cases
├── presentation/
│   ├── add_transaction/ # Add/Edit transaction screen
│   ├── home/            # Dashboard with transactions list
│   ├── manage_categories/ # Category management
│   ├── navigation/      # Navigation routes
│   └── settings/        # App settings & preferences
└── ui/theme/            # Material 3 theming
```

---

## 🚀 Getting Started

### Prerequisites
- Android Studio Hedgehog (2023.1.1) or later
- JDK 17
- Android SDK 36

### Build & Run

```bash
# Clone the repository
git clone https://github.com/yourusername/finly.git

# Open in Android Studio
# Sync Gradle dependencies
# Run on emulator or device
```

---

## 🌐 Supported Languages

| Language | Code |
|----------|------|
| 🇺🇸 English | `en` |
| 🇸🇦 Arabic | `ar` |
| 🇹🇷 Turkish | `tr` |
| 🇪🇸 Spanish | `es` |
| 🇫🇷 French | `fr` |
| 🇩🇪 German | `de` |
| 🇮🇳 Hindi | `hi` |
| 🇯🇵 Japanese | `ja` |
| 🇧🇷 Portuguese | `pt` |
| 🇷🇺 Russian | `ru` |

---

## 📸 Screenshots

*Coming soon*

---

<div align="center">

**Made with ❤️ using Kotlin & Jetpack Compose**

</div>
