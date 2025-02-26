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

@app.post("/login")
async def login(request: Request, db: Session = Depends(get_db)):
    try:
        data = await request.json()
        print("\nReceived login attempt for email:", data["email"])
        
        # Find user by email
        user = db.query(User).filter(User.email == data["email"]).first()
        
        # Check if user exists and password matches
        if not user:
            print(f"User not found: {data['email']}")
            raise HTTPException(status_code=401, detail="Invalid credentials")
            
        if user.hashed_password != data["password"]:  # Direct password comparison for prototype
            print(f"Invalid password for user: {data['email']}")
            raise HTTPException(status_code=401, detail="Invalid credentials")

        print(f"Login successful for user: {data['email']}")
        return {"message": "Login successful"}
        
    except KeyError as e:
        print(f"Missing field in login request: {str(e)}")
        raise HTTPException(status_code=400, detail=f"Missing required field: {str(e)}")
    except Exception as e:
        print(f"Login error: {str(e)}")
        raise HTTPException(status_code=400, detail=str(e))

@app.get("/auth/profile")
async def get_user_profile(request: Request, db: Session = Depends(get_db)):
    try:
        # For prototype, we'll return the last registered user
        user = db.query(User).order_by(User.id.desc()).first()
        if not user:
            raise HTTPException(status_code=404, detail="User not found")

        return {
            "email": user.email,
            "body_type": user.body_type,
            "eye_color": user.eye_color,
            "hair_color": user.hair_color,
            "height": user.height,
            "weight": user.weight,
            "tops_size": user.tops_size,
            "bottoms_size": user.bottoms_size,
            "bra_size": user.bra_size,
            "work_focus": user.work_focus,
            "free_time_focus": user.free_time_focus,
            "evening_focus": user.evening_focus,
            "budget_preference": user.budget_preference,
            "excluded_styles": user.excluded_styles,
            "excluded_colors": user.excluded_colors
        }
    except Exception as e:
        print(f"Error getting user profile: {str(e)}")
        raise HTTPException(status_code=400, detail=str(e))

@app.get("/")
async def root():
    return {"message": "Welcome to Fashion App API"}

@app.get("/health")
async def health_check():
    return {"status": "healthy"}
