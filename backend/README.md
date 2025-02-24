# Fashion App - Capsule Wardrobe Creator

A smart fashion application that helps users create personalized capsule wardrobes by combining their existing clothes with recommended pieces from various retailers.

## Features (Planned)

- User wardrobe management
- Style preference selection (swipe mechanism)
- Body type and size profiling
- Color palette analysis
- Outfit recommendations
- Integration with online retailers (ZARA, H&M, Amazon)
- Capsule wardrobe creation

## Tech Stack

### Backend
- Python 3.9+
- FastAPI
- SQLite
- SQLAlchemy

### Mobile App
- Android (Kotlin)
- Jetpack Compose

## Setup

1. Install Python dependencies:
```bash
pip install -r requirements.txt
```

2. Run the backend server:
```bash
uvicorn app.main:app --reload
```

## Project Structure

```
fashion_app_proto/
├── app/
│   ├── __init__.py
│   ├── main.py
│   ├── database.py
│   ├── models/
│   ├── schemas/
│   ├── routers/
│   └── services/
├── tests/
├── requirements.txt
└── README.md
```
