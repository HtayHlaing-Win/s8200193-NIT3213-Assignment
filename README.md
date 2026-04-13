# NIT3213 Final Assignment – Android Application

## Overview

This Android application demonstrates API integration, dependency injection with Hilt, clean architecture, and unit testing. It consists of three screens: **Login**, **Dashboard**, and **Details**.

---

## Features

- **Login Screen** – Authenticates the user via a POST request to the NIT3213 API
- **Dashboard Screen** – Displays a list of entities from the API in a RecyclerView
- **Details Screen** – Shows all properties and the description of a selected entity

---

## Tech Stack

| Concern | Library |
|---|---|
| Language | Kotlin |
| UI | Fragments + ViewBinding |
| Navigation | Jetpack Navigation Component (Safe Args) |
| Dependency Injection | Hilt (Dagger) |
| Networking | Retrofit 2 + Moshi |
| Architecture | MVVM (ViewModel + StateFlow) |
| Testing | JUnit 4, Mockito-Kotlin, Coroutines Test |

---

## Project Structure

```
app/src/main/java/com/vu/nit3213/
├── di/
│   └── AppModule.kt            # Hilt DI module (Retrofit, API services)
├── login/
│   ├── data/
│   │   ├── LoginModels.kt      # LoginRequest / LoginResponse
│   │   └── LoginRepository.kt
│   ├── network/
│   │   └── LoginApiService.kt  # Retrofit interface
│   └── ui/
│       ├── LoginFragment.kt
│       └── LoginViewModel.kt
├── dashboard/
│   ├── data/
│   │   ├── DashboardModels.kt  # Entity / DashboardResponse
│   │   └── DashboardRepository.kt
│   ├── network/
│   │   └── DashboardApiService.kt
│   └── ui/
│       ├── DashboardFragment.kt
│       ├── DashboardViewModel.kt
│       └── recyclerview/
│           ├── EntityAdapter.kt
│           └── EntityViewHolder.kt
├── details/
│   └── ui/
│       └── DetailsFragment.kt
├── MainActivity.kt
└── NIT3213Application.kt       # @HiltAndroidApp entry point
```

---

## Setup Instructions

### Prerequisites

- Android Studio Hedgehog (2023.1.1) or later
- JDK 8+
- Android SDK 28+

### Steps

1. **Clone the repository**
   ```bash
   git clone https://github.com/HtayHlaing-Win/s8200193-NIT3213-Assignment
   cd NIT3213-Assignment
   ```

2. **Set your campus endpoint**

   Open `C:\Users\palat\AndroidStudioProjects\MyFinalApp\app\src\main\java\com\vu\nit3213\login\network\LoginApiService.kt` and update the `@POST` annotation to match my class location:

   ```kotlin
   @POST("sydney/auth")      // VU Sydney


3. **Open in Android Studio**
   - Select **File → Open** and choose the project root folder.
   - Let Gradle sync complete.

4. **Run the app**
   - Connect a device or start an emulator (API 28+).
   - Click **Run ▶** or press `Shift+F10`.

---

## Running Unit Tests

```bash
./gradle test
```

Or in Android Studio: right-click on `app/src/test/` → **Run Tests**

Tests cover:
- `LoginViewModelTest` – idle state, blank field validation, successful login, failed login
- `DashboardViewModelTest` – loading state, success with entities, network error, empty response

---

## API Reference

**Base URL:** `https://nit3213api.onrender.com/`

| Endpoint | Method | Description |
|---|---|---|
| `/{campus}/auth` | POST | Authenticates user, returns `keypass` |
| `/dashboard/{keypass}` | GET | Returns list of entities for the topic |

### Login Request Body
```json
{
  "username": "s8200193",
  "password": "Htay Hlaing"
}
```

### Login Response
```json
{ "keypass": "science" }
```

### Dashboard Response
```json
{
  "entities": [
    { "property1": "value1", "description": "Detailed text..." }
  ],
  "entityTotal": 7
}
```

---

## Author

- **Name:** HTAY HLAING WIN
- **Student ID:** S8200193  
- **Unit:** NIT3213 – Android Application Development

- **Cold Starts:** The API is hosted on a free Render instance. Initial requests (like Login) may take 30+ seconds if the server is sleeping. OkHttp timeouts have been increased to 60s to accommodate this.
- **JVM Target:** This project uses JVM Target 11 to support modern library features and inlining. Ensure your build environment is using JDK 11+.
