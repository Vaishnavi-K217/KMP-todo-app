# KMP Todo App

A simple Todo application built with **Kotlin Multiplatform (KMP)** and **Compose Multiplatform**. Todos are saved in a local SQLite database, so they are still there after the app is closed and reopened.

> Built as part of the Mobile Developer Internship, Week 1 task.

## Table of Contents

1. [Features](#features)
2. [Screenshots](#screenshots)
3. [Tech Stack](#tech-stack)
4. [Project Setup](#project-setup)
5. [Project Structure](#project-structure)
6. [How the App Works](#how-the-app-works)
7. [Database / Storage Implementation](#database--storage-implementation)
8. [How to Run the Project](#how-to-run-the-project)
9. [Known Limitations](#known-limitations)
10. [Possible Improvements](#possible-improvements)

## Features

| Feature | Description |
|---|---|
| Create Todo | Tap **+**, enter a title and save. |
| View Todos | All todos are shown in a list, newest first. |
| Edit Todo | Tap **Edit** on a todo to change its title. |
| Mark Done | Tick the checkbox. The title gets a strike-through. |
| Mark Not Done | Untick the checkbox to make it active again. |
| Local Storage | Todos are saved in a SQLite database and survive app restarts. |

## Screenshots

| Empty state | Add todo | Todo list |
|---|---|---|
| ![Empty](docs/screenshots/01-empty.png) | ![Add](docs/screenshots/02-add-dialog.png) | ![List](docs/screenshots/03-list.png) |

| Edit todo | Marked done | Marked not done |
|---|---|---|
| ![Edit](docs/screenshots/04-edit-dialog.png) | ![Done](docs/screenshots/05-done.png) | ![Not done](docs/screenshots/06-not-done.png) |

| After restart (data persisted) | Database file |
|---|---|
| ![Restart](docs/screenshots/07-after-restart.png) | ![DB file](docs/screenshots/08-database-file.png) |

## Tech Stack

| Component | Version / Choice |
|---|---|
| IDE | Android Studio Rabbit 2 (2026.2.2 Patch 3) |
| Language | Kotlin 2.4.21 |
| UI | Compose Multiplatform 1.13.0 with Material 3 |
| Build tool | Gradle 9.9.3 with Android Gradle Plugin 9.3.1 |
| JDK | 21 |
| Database | SQLite, accessed with `sqlite-jdbc` 3.46.1.3 |
| Target platform (tested) | Desktop (Windows, JVM) and Android (Physical Phone)|

## Project Setup

### 1. Install the tools

1. Install **Android Studio Rabbit 2** from <https://developer.android.com/studio>.
2. Complete the first-launch setup wizard (Standard install). It downloads the Android SDK and required components.
3. Install the **Kotlin Multiplatform** plugin: **Settings > Plugins > Marketplace**, search for "Kotlin Multiplatform", install it and restart the IDE.
4. Make sure the Gradle JDK is set to a JDK between 17 and 23 (JDK 21 was used): **Settings > Build, Execution, Deployment > Build Tools > Gradle**.

### 2. Create the Hello World project

1. **New Project > Kotlin Multiplatform**.
2. Name: `KMPHelloWorld`, package: `com.example.kmphelloworld`.
3. Select the **Android** and **Desktop** targets (iOS requires a Mac).
4. Wait for the Gradle sync to finish, then run the sample app on Desktop to confirm the setup works.

### 3. Turn it into the Todo app

1. Add the `sqlite-jdbc` library to `gradle/libs.versions.toml` and to the `jvmMain` dependencies of the `shared` module.
2. Add the `data` package (model, repository interface, platform implementations).
3. Replace the template UI in `App.kt` with the Todo screen.
4. Set the desktop window to a phone-like size in `Main.kt`.

## Project Structure

```
KMPHelloWorld/
├── androidApp/                 Android application wrapper
├── desktopApp/                 Desktop (JVM) application wrapper
│   └── src/main/kotlin/.../Main.kt      Window setup, launches App()
├── shared/                     Shared code used by all platforms
│   └── src/
│       ├── commonMain/kotlin/com/example/kmphelloworld/
│       │   ├── App.kt                   Todo screen (Compose UI)
│       │   └── data/
│       │       ├── Todo.kt              Data model
│       │       └── TodoRepository.kt    Repository interface + expect function
│       ├── jvmMain/kotlin/.../data/
│       │   └── TodoRepository.jvm.kt    SQLite implementation (Desktop)
│       └── androidMain/kotlin/.../data/
│           └── TodoRepository.android.kt  Temporary in-memory implementation
├── docs/screenshots/           Screenshots used in this README
├── gradle/libs.versions.toml   Version catalog
└── README.md
```

### Modules

| Module | Purpose |
|---|---|
| `shared` | Holds the UI and logic shared across platforms. Most of the app lives here. |
| `desktopApp` | Opens the shared UI in a Windows desktop window. |
| `androidApp` | Hosts the shared UI on Android. |

## How the App Works

- `App.kt` contains a single Compose screen. It shows the list of todos, a floating **+** button, and a dialog used for both adding and editing.
- The UI talks only to the `TodoRepository` interface, never directly to the database.
- `createTodoRepository()` is declared with `expect` in common code and given an `actual` implementation per platform. This is how KMP lets shared code use platform-specific storage.
- After every change (add, edit, toggle) the UI reloads the list from the repository, so the screen always reflects what is stored.

## Database / Storage Implementation

### Repository interface

```kotlin
interface TodoRepository {
    fun getAll(): List<Todo>
    fun add(title: String)
    fun updateTitle(id: Long, title: String)
    fun setDone(id: Long, isDone: Boolean)
}

expect fun createTodoRepository(): TodoRepository
```

### Table schema

Todos are stored in a single SQLite table:

```sql
CREATE TABLE IF NOT EXISTS todo (
    id      INTEGER PRIMARY KEY AUTOINCREMENT,
    title   TEXT NOT NULL,
    is_done INTEGER NOT NULL DEFAULT 0
);
```

| Column | Meaning |
|---|---|
| `id` | Unique ID, generated automatically |
| `title` | Text of the todo |
| `is_done` | `0` = not done, `1` = done |

### Android implementation

- `TodoRepository.android.kt` uses Android's built-in `SQLiteOpenHelper`
(no extra library). 
- The database `todos.db` lives in the app's private
storage on the device. 
- `MainActivity` passes the application context to
`AndroidAppContext` before the UI starts.

### Desktop implementation

`TodoRepository.jvm.kt` uses plain JDBC with the `sqlite-jdbc` driver:

- On startup it opens (or creates) the database file and runs `CREATE TABLE IF NOT EXISTS`.
- Inserts and updates use prepared statements with `?` placeholders.
- The list is read with `SELECT ... ORDER BY id DESC`, so the newest todo appears first.

### Where the data is stored

| Platform | Location |
|---|---|
| Desktop (Windows) | `C:\Users\<your-username>\.kmp-todo-app\todos.db` |
| Android | App's private storage on the device (`todos.db`) |

On Desktop, the file lives in the user's home folder, outside the project, so
personal todos are never committed to Git. Deleting this file while the app
is closed resets the app to an empty list.

On Android, the database is in the app's private storage and can't be browsed
from a PC. Uninstalling the app or clearing its data deletes the todos.

### Why plain JDBC?

SQLDelight and Room are popular KMP database options, but they need extra Gradle plugins and code generation, and the project uses a very recent Android Gradle Plugin (9.x). To keep the build light and reliable, a single small library (`sqlite-jdbc`) was used instead.

## How to Run the Project

### Requirements

- Android Studio Rabbit 2 (or newer) with the Kotlin Multiplatform plugin
- JDK 17 to 23 (JDK 21 recommended)
- Internet connection for the first Gradle sync

### Steps

1. Clone the repository:
   ```
   git clone https://github.com/Vaishnavi-K217/KMP-todo-list.git
   ```
2. Open the project folder in Android Studio and wait for the Gradle sync to finish.
3. Open the terminal in the project folder and run:
   ```
   .\gradlew :desktopApp:run
   ```
   On macOS or Linux use `./gradlew :desktopApp:run`.
4. The Todo app window opens.

### Test the persistence

1. Add a few todos and mark one as done.
2. Close the app window completely.
3. Run the command again. The todos and their done status are still there.

## Known Limitations

- iOS is not included.
- Database calls run on the UI thread. This is fine for a small list, but a larger app should move them to a background thread.
- There is no delete function (it was not part of the task requirements).

## Possible Improvements

- Delete todos and a "clear completed" option.
- Filter by All / Active / Done.
- Run database operations in coroutines on a background dispatcher.
- Add unit tests for the repository.
