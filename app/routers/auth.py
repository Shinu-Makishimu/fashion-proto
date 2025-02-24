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

# Store temporary user data during registration
temp_users = {}

@router.post("/register/step1", status_code=status.HTTP_201_CREATED)
async def register_step1(user_data: UserAuth):
    """Step 1: Basic authentication details"""
    user_dict = {
        "email": user_data.email,
        "hashed_password": pwd_context.hash(user_data.password)
    }
    temp_users[user_data.email] = user_dict
    return {"message": "Step 1 completed", "email": user_data.email}

@router.post("/register/step2/{email}")
async def register_step2(email: str, characteristics: PhysicalCharacteristics):
    """Step 2: Physical characteristics"""
    if email not in temp_users:
        raise HTTPException(status_code=404, detail="Registration not started")
    
    temp_users[email].update(characteristics.model_dump())
    return {"message": "Step 2 completed"}

@router.post("/register/step3/{email}")
async def register_step3(email: str, sizes: ClothingSizes):
    """Step 3: Clothing sizes"""
    if email not in temp_users:
        raise HTTPException(status_code=404, detail="Registration not started")
    
    temp_users[email].update(sizes.model_dump())
    return {"message": "Step 3 completed"}

@router.post("/register/step4/{email}")
async def register_step4(email: str, style: StyleFocus):
    """Step 4: Style focus and preferences"""
    if email not in temp_users:
        raise HTTPException(status_code=404, detail="Registration not started")
    
    temp_users[email].update(style.model_dump())
    return {"message": "Step 4 completed"}

@router.post("/register/step5/{email}")
async def register_step5(
    email: str,
    exclusions: StyleExclusions,
    db: Session = Depends(get_db)
):
    """Step 5: Style exclusions and complete registration"""
    if email not in temp_users:
        raise HTTPException(status_code=404, detail="Registration not started")
    
    user_data = temp_users[email]
    user_data.update(exclusions.model_dump())
    
    # Create user in database
    db_user = User(**user_data)
    db.add(db_user)
    try:
        db.commit()
        db.refresh(db_user)
    except Exception as e:
        db.rollback()
        raise HTTPException(
            status_code=status.HTTP_400_BAD_REQUEST,
            detail="Could not complete registration"
        )
    
    # Clean up temporary data
    del temp_users[email]
    
    return {"message": "Registration completed successfully"}

@router.get("/profile/{email}", response_model=UserProfile)
async def get_user_profile(email: str, db: Session = Depends(get_db)):
    """Get user profile"""
    user = db.query(User).filter(User.email == email).first()
    if not user:
        raise HTTPException(status_code=404, detail="User not found")
    return user
