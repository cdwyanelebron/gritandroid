# Grit - Habit Tracker Android App

A modern, feature-rich habit tracking application built with **Jetpack Compose** and **Material Design 3** for Android.

## 📱 Overview

Grit is a beautifully designed habit tracker that helps you build better daily habits with streak tracking, statistics, and personalized habit organization. Track your progress, maintain consistency, and achieve your goals.

## ✨ Key Features

- **Daily Habit Tracking** - Track habits with completion status for each day
- **Streak Counter** - Maintain motivation with visual streak tracking
- **Emoji Icons** - 40+ customizable emoji icons for personalization
- **Vibrant Colors** - 18+ color themes to match your style
- **Statistics & Analytics** - Visual progress reports and completion rates
- **Habit Grouping** - Organize habits by custom categories
- **Dark/Light Mode** - Full system theme support
- **Local Database** - All data stored securely on device using Room SQLite
- **Smooth Animations** - Polished UI with Material Design 3 animations
- **Notification Reminders** - Get reminded to complete your habits

## 🛠 Tech Stack

| Component | Technology |
|-----------|-----------|
| **Language** | Kotlin |
| **UI Framework** | Jetpack Compose |
| **Design System** | Material Design 3 |
| **Architecture** | MVVM + Repository Pattern |
| **Dependency Injection** | Hilt |
| **Database** | Room (SQLite) |
| **State Management** | StateFlow / ViewModel |
| **Navigation** | Jetpack Navigation Compose |
| **Target API** | 34 (Android 14) |
| **Min API** | 26 (Android 8.0) |
| **Build System** | Gradle 8.5 |

## 📋 Project Structure

```
grit-android/
├── app/
│   └── src/
│       └── main/
│           ├── java/com/grit/app/
│           │   ├── GritApplication.kt          # App entry point
│           │   ├── MainActivity.kt              # Main activity
│           │   ├── data/
│           │   │   ├── local/
│           │   │   │   ├── GritDatabase.kt      # Room database
│           │   │   │   ├── dao/
│           │   │   │   │   └── Daos.kt          # Database access objects
│           │   │   │   └── entity/
│           │   │   │       └── Entities.kt      # Database entities
│           │   │   └── repository/
│           │   │       └── HabitRepository.kt   # Data repository
│           │   ├── domain/
│           │   │   └── model/
│           │   │       └── Models.kt            # Domain models
│           │   ├── di/
│           │   │   └── AppModule.kt             # Hilt dependency injection
│           │   ├── notification/
│           │   │   └── HabitAlarmReceiver.kt    # Alarm notifications
│           │   └── ui/
│           │       ├── components/
│           │       │   └── Components.kt        # Reusable UI components
│           │       ├── navigation/
│           │       │   └── NavGraph.kt          # Navigation setup
│           │       ├── screens/
│           │       │   ├── home/
│           │       │   │   ├── HomeScreen.kt
│           │       │   │   └── HomeViewModel.kt
│           │       │   ├── addhabit/
│           │       │   │   ├── AddHabitScreen.kt
│           │       │   │   └── AddHabitViewModel.kt
│           │       │   ├── statistics/
│           │       │   │   ├── StatisticsScreen.kt
│           │       │   │   └── StatisticsViewModel.kt
│           │       │   ├── achievements/
│           │       │   │   └── AchievementsScreen.kt
│           │       │   └── settings/
│           │       │       └── SettingsScreen.kt
│           │       └── theme/
│           │           ├── Color.kt             # Color palette
│           │           ├── Theme.kt             # Material 3 theme
│           │           └── Type.kt              # Typography
│           └── res/
│               └── values/
│                   ├── strings.xml              # String resources
│                   └── themes.xml               # Theme resources
├── build.gradle.kts                             # App-level build config
├── settings.gradle.kts                          # Project settings
└── proguard-rules.pro                           # ProGuard rules

```

## 🎨 Screens

### Home Screen
- Display all active habits
- Date selector for viewing specific days
- Quick toggle to mark habits as complete
- Floating action button to add new habits
- Long-press actions for edit/delete/archive

### Add/Edit Habit Screen
- Habit name and description input
- Icon picker with 40+ emoji options
- Color selector with 18+ vibrant colors
- Frequency settings (daily, weekly, etc.)
- Category/group assignment
- Live preview card

### Statistics Screen
- Completion rate visualization
- Streak tracking and milestones
- Weekly/monthly progress graphs
- Habit performance metrics

### Settings Screen
- Theme preferences
- Notification settings
- Data management options

### Achievements Screen
- Badges and milestones
- Streak achievements
- Progress towards goals

## 🚀 Getting Started

### Prerequisites
- Android Studio (latest)
- Android SDK 26+ (API Level 26 - Android 8.0)
- Java 17 or higher
- Gradle 8.5

### Installation

1. **Clone the repository**
   ```bash
   git clone https://github.com/cdwyanelebron/gritandroid.git
   cd gritandroid
   ```

2. **Open in Android Studio**
   - File → Open → Select `grit-android` folder
   - Wait for Gradle sync to complete

3. **Build the project**
   ```bash
   ./gradlew build
   ```

4. **Run on emulator or device**
   - Click the **Run** button in Android Studio (▶️)
   - Or use: `./gradlew installDebug`

### Building APK

**Debug APK:**
```bash
./gradlew assembleDebug
# Output: app/build/outputs/apk/debug/app-debug.apk
```

**Release APK:**
```bash
./gradlew assembleRelease
# Output: app/build/outputs/apk/release/app-release.apk
```

## 📦 Dependencies

Key dependencies include:
- `androidx.compose.*` - Jetpack Compose UI framework
- `androidx.room:room-*` - Room database
- `com.google.dagger:hilt-*` - Dependency injection
- `androidx.navigation:navigation-compose` - Navigation
- `androidx.lifecycle:lifecycle-*` - Lifecycle components
- `androidx.datastore:datastore-preferences` - Preferences storage

See `app/build.gradle.kts` for the complete list.

## 🏗 Architecture

The project follows **MVVM (Model-View-ViewModel)** architecture:

```
UI (Screens)
    ↓
ViewModel (State Management)
    ↓
Repository (Data Access)
    ↓
Database (Room/SQLite)
```

**Benefits:**
- Separation of concerns
- Testable code
- Reactive data flow
- Easy to maintain and extend

## 🔔 Notifications

The app includes:
- Daily habit reminders via `HabitAlarmReceiver`
- Customizable notification times
- LocalNotificationManager integration

## 🎯 Future Enhancements

- [ ] Cloud sync with Firebase
- [ ] Social sharing of achievements
- [ ] Habit templates
- [ ] Advanced analytics
- [ ] Wearable support
- [ ] Widget support
- [ ] Export data functionality

## 🐛 Known Issues

None currently reported.

## 📄 License

This project is open source and available under the MIT License.

## 👤 Author

**cdwyanelebron** - [GitHub](https://github.com/cdwyanelebron)

## 🤝 Contributing

Contributions are welcome! Please feel free to:
1. Fork the repository
2. Create a feature branch (`git checkout -b feature/AmazingFeature`)
3. Commit your changes (`git commit -m 'Add AmazingFeature'`)
4. Push to the branch (`git push origin feature/AmazingFeature`)
5. Open a Pull Request

## 📞 Support

For issues, questions, or suggestions, please open an issue on GitHub.

---

**Made with ❤️ using Kotlin & Jetpack Compose**