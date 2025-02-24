# Fashion App

A modern fashion recommendation app built with Android (Jetpack Compose) and FastAPI.

## Features

- Multi-step registration process
- User profile creation with:
  - Physical characteristics
  - Body type selection
  - Style preferences
  - Style exclusions
- Modern Material Design 3 UI
- Responsive and user-friendly interface

## Tech Stack

### Android App
- Kotlin
- Jetpack Compose
- Material Design 3
- ViewModel
- Navigation Component

### Backend
- FastAPI
- SQLAlchemy
- PostgreSQL

## Getting Started

### Prerequisites
- Android Studio Arctic Fox or newer
- Python 3.8+
- JDK 17

### Running the Android App
1. Open the project in Android Studio
2. Sync Gradle files
3. Run the app on an emulator or physical device

### Running the Backend
1. Navigate to the backend directory
2. Install dependencies: `pip install -r requirements.txt`
3. Run the server: `uvicorn main:app --reload`

## Project Structure

```
├── android_app/          # Android application
│   ├── app/
│   │   ├── src/
│   │   │   ├── main/
│   │   │   │   ├── java/
│   │   │   │   └── res/
│   │   │   ├── test/
│   │   │   └── androidTest/
│   │   └── build.gradle.kts
│   └── build.gradle.kts
│
└── backend/             # FastAPI backend
    ├── app/
    │   ├── models/
    │   ├── routers/
    │   └── main.py
    └── requirements.txt
```
