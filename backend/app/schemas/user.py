from pydantic import BaseModel, Field
from typing import List, Optional

# Step 1: Basic Authentication
class UserAuth(BaseModel):
    email: str  
    password: str

# Step 2: Physical Characteristics
class PhysicalCharacteristics(BaseModel):
    body_type: str  
    eye_color: str  
    hair_color: str  
    height: float = Field(gt=0, lt=300)  # in cm
    weight: float = Field(gt=0, lt=500)  # in kg

    class Config:
        json_schema_extra = {
            "examples": [
                {
                    "body_type": "athletic",
                    "eye_color": "brown",
                    "hair_color": "black",
                    "height": 170.0,
                    "weight": 65.0
                }
            ]
        }

# Step 3: Clothing Sizes
class ClothingSizes(BaseModel):
    tops_size: str  
    bottoms_size: str  
    bra_size: str = ""  

# Step 4: Style Focus
class StyleFocus(BaseModel):
    work_focus: int = Field(ge=1, le=10)
    free_time_focus: int = Field(ge=1, le=10)
    evening_focus: int = Field(ge=1, le=10)
    budget_preference: int = Field(gt=0)

# Step 5: Style Exclusions
class StyleExclusions(BaseModel):
    excluded_styles: List[str] = []
    excluded_colors: List[str] = []

# Complete User Profile
class UserProfile(BaseModel):
    email: str  
    body_type: str
    eye_color: str
    hair_color: str
    height: float
    weight: float
    tops_size: str
    bottoms_size: str
    bra_size: str = ""
    work_focus: int
    free_time_focus: int
    evening_focus: int
    budget_preference: int
    excluded_styles: List[str] = []
    excluded_colors: List[str] = []
    registration_complete: bool = False

    class Config:
        from_attributes = True
