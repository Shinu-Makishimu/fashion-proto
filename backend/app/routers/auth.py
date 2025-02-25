from fastapi import APIRouter, Depends, HTTPException, status
from sqlalchemy.orm import Session
from ..database import get_db
from ..schemas.user import (
    UserAuth, PhysicalCharacteristics, ClothingSizes,
    StyleFocus, StyleExclusions, UserProfile
)
from ..models.user import User
from passlib.context import CryptContext

router = APIRouter(prefix="/auth", tags=["authentication"])
pwd_context = CryptContext(schemes=["bcrypt"], deprecated="auto")

@router.post("/register/step1", status_code=status.HTTP_201_CREATED)
async def register_step1(user_data: UserAuth, db: Session = Depends(get_db)):
    """Step 1: Basic authentication details"""
    # Check if user already exists
    existing_user = db.query(User).filter(User.email == user_data.email).first()
    if existing_user:
        raise HTTPException(
            status_code=status.HTTP_400_BAD_REQUEST,
            detail="Email already registered"
        )
    
    # Create new user
    user = User(
        email=user_data.email,
        hashed_password=pwd_context.hash(user_data.password),
        registration_complete=False
    )
    db.add(user)
    db.commit()
    db.refresh(user)
    
    return {"message": "Step 1 completed", "email": user_data.email}

@router.post("/register/step2/{email}")
async def register_step2(email: str, characteristics: PhysicalCharacteristics, db: Session = Depends(get_db)):
    """Step 2: Physical characteristics"""
    user = db.query(User).filter(User.email == email).first()
    if not user:
        raise HTTPException(status_code=404, detail="User not found")
    
    # Update user characteristics
    for key, value in characteristics.model_dump().items():
        setattr(user, key, value)
    
    db.commit()
    return {"message": "Step 2 completed"}

@router.post("/register/step3/{email}")
async def register_step3(email: str, sizes: ClothingSizes, db: Session = Depends(get_db)):
    """Step 3: Clothing sizes"""
    user = db.query(User).filter(User.email == email).first()
    if not user:
        raise HTTPException(status_code=404, detail="User not found")
    
    # Update user sizes
    for key, value in sizes.model_dump().items():
        setattr(user, key, value)
    
    db.commit()
    return {"message": "Step 3 completed"}

@router.post("/register/step4/{email}")
async def register_step4(email: str, style: StyleFocus, db: Session = Depends(get_db)):
    """Step 4: Style focus and preferences"""
    user = db.query(User).filter(User.email == email).first()
    if not user:
        raise HTTPException(status_code=404, detail="User not found")
    
    # Update user style preferences
    for key, value in style.model_dump().items():
        setattr(user, key, value)
    
    db.commit()
    return {"message": "Step 4 completed"}

@router.post("/register/step5/{email}")
async def register_step5(email: str, exclusions: StyleExclusions, db: Session = Depends(get_db)):
    """Step 5: Style exclusions and complete registration"""
    user = db.query(User).filter(User.email == email).first()
    if not user:
        raise HTTPException(status_code=404, detail="User not found")
    
    # Update user style exclusions
    for key, value in exclusions.model_dump().items():
        setattr(user, key, value)
    
    # Mark registration as complete
    user.registration_complete = True
    db.commit()
    
    return {"message": "Registration completed successfully"}

@router.get("/profile/{email}", response_model=UserProfile)
async def get_user_profile(email: str, db: Session = Depends(get_db)):
    """Get user profile"""
    user = db.query(User).filter(User.email == email).first()
    if not user:
        raise HTTPException(status_code=404, detail="User not found")
    if not user.registration_complete:
        raise HTTPException(status_code=400, detail="Registration not completed")
    return user
