from fastapi import FastAPI, Request, HTTPException, Depends
from fastapi.middleware.cors import CORSMiddleware
from .database import engine, Base, get_db
from .routers import auth
from .models.user import User
from sqlalchemy.orm import Session
import json
import traceback

# Create database tables
Base.metadata.create_all(bind=engine)

app = FastAPI(
    title="Fashion App API",
    description="API for Fashion App Capsule Wardrobe Creator",
    version="1.0.0"
)

# Configure CORS
app.add_middleware(
    CORSMiddleware,
    allow_origins=["*"],  # Modify this in production
    allow_credentials=True,
    allow_methods=["*"],
    allow_headers=["*"],
)

# Include routers
app.include_router(auth.router)

@app.post("/register")
async def register(request: Request, db: Session = Depends(get_db)):
    try:
        # Get and print raw JSON data
        data = await request.json()
        print("Received registration data:")
        print(json.dumps(data, indent=2))

        # Check if user exists
        existing_user = db.query(User).filter(User.email == data["email"]).first()
        if existing_user:
            raise HTTPException(status_code=400, detail="Email already registered")

        # Create new user
        user_data = dict(data)
        user_data["hashed_password"] = data["password"]  # Store password directly for now
        user_data.pop("password")
        user_data["registration_complete"] = True

        print("\nTrying to create user with data:")
        print(json.dumps(user_data, indent=2))

        # Create and save user
        try:
            new_user = User(**user_data)
            db.add(new_user)
            db.commit()
            db.refresh(new_user)
            print("\nUser created successfully!")
        except Exception as db_error:
            print(f"\nDatabase error: {str(db_error)}")
            print(traceback.format_exc())
            raise

        return {"message": "Registration completed successfully"}
    except Exception as e:
        error_trace = traceback.format_exc()
        print(f"\nError during registration:")
        print(error_trace)
        raise HTTPException(status_code=400, detail=str(e))

@app.get("/")
async def root():
    return {"message": "Welcome to Fashion App API"}

@app.get("/health")
async def health_check():
    return {"status": "healthy"}
