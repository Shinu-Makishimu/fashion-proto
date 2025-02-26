from fastapi import APIRouter, Depends, HTTPException, status
from sqlalchemy.orm import Session
from ..database import get_db
from ..schemas.user import (
    UserAuth, PhysicalCharacteristics, ClothingSizes,
    StyleFocus, StyleExclusions, UserProfile
)
from ..models.user import User
from passlib.context import CryptContext
from typing import Dict
import json

router = APIRouter(prefix="/auth", tags=["authentication"])
pwd_context = CryptContext(schemes=["bcrypt"], deprecated="auto")

@router.post("/register")
async def register(request_data: dict):
    """Single endpoint for full registration"""
    print(json.dumps(request_data))  # Print raw JSON to console
    return {"message": "Registration data received"}

# Temporary storage for registration data
temp_registrations: Dict[str, dict] = {}

@router.post("/register/step1", status_code=status.HTTP_201_CREATED)
async def register_step1(user_data: UserAuth, db: Session = Depends(get_db)):
    """Step 1: Basic authentication details"""
    try:
        print(json.dumps(user_data.model_dump()))
        
        # Check if user already exists
        existing_user = db.query(User).filter(User.email == user_data.email).first()
        if existing_user:
            raise HTTPException(
                status_code=status.HTTP_400_BAD_REQUEST,
                detail="Email already registered"
            )
        
        # Store in temporary memory
        temp_registrations[user_data.email] = {
            "email": user_data.email,
            "hashed_password": pwd_context.hash(user_data.password)
        }
        
        return {"message": "Step 1 completed", "email": user_data.email}
    except Exception as e:
        raise HTTPException(
            status_code=status.HTTP_400_BAD_REQUEST,
            detail=str(e)
        )

@router.post("/register/step2/{email}")
async def register_step2(email: str, characteristics: PhysicalCharacteristics):
    """Step 2: Physical characteristics"""
    try:
        if email not in temp_registrations:
            raise HTTPException(status_code=404, detail="Registration not started")
        
        print(json.dumps(characteristics.model_dump()))
        
        # Update temporary data
        temp_registrations[email].update(characteristics.model_dump())
        return {"message": "Step 2 completed"}
    except Exception as e:
        raise HTTPException(status_code=400, detail=str(e))

@router.post("/register/step3/{email}")
async def register_step3(email: str, sizes: ClothingSizes):
    """Step 3: Clothing sizes"""
    try:
        if email not in temp_registrations:
            raise HTTPException(status_code=404, detail="Registration not started")
        
        print(json.dumps(sizes.model_dump()))
        
        # Update temporary data
        temp_registrations[email].update(sizes.model_dump())
        return {"message": "Step 3 completed"}
    except Exception as e:
        raise HTTPException(status_code=400, detail=str(e))

@router.post("/register/step4/{email}")
async def register_step4(email: str, style: StyleFocus):
    """Step 4: Style focus and preferences"""
    try:
        if email not in temp_registrations:
            raise HTTPException(status_code=404, detail="Registration not started")
        
        print(json.dumps(style.model_dump()))
        
        # Update temporary data
        temp_registrations[email].update(style.model_dump())
        return {"message": "Step 4 completed"}
    except Exception as e:
        raise HTTPException(status_code=400, detail=str(e))

@router.post("/register/step5/{email}")
async def register_step5(email: str, exclusions: StyleExclusions, db: Session = Depends(get_db)):
    """Step 5: Style exclusions and complete registration"""
    try:
        if email not in temp_registrations:
            raise HTTPException(status_code=404, detail="Registration not started")
        
        print(json.dumps(exclusions.model_dump()))
        
        # Get all registration data
        registration_data = temp_registrations[email]
        registration_data.update(exclusions.model_dump())
        
        print(json.dumps(registration_data))
        
        # Create new user
        new_user = User(**registration_data)
        db.add(new_user)
        db.commit()
        db.refresh(new_user)
        
        # Clear temporary data
        del temp_registrations[email]
        
        return {"message": "Registration completed successfully"}
    except Exception as e:
        raise HTTPException(status_code=400, detail=str(e))

@router.get("/profile/{email}", response_model=UserProfile)
async def get_user_profile(email: str, db: Session = Depends(get_db)):
    """Get user profile"""
    user = db.query(User).filter(User.email == email).first()
    if not user:
        raise HTTPException(status_code=404, detail="User not found")
    return user
