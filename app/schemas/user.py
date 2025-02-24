from pydantic import BaseModel, EmailStr, Field
from typing import List, Optional
from enum import Enum

# Enums (matching the SQLAlchemy models)
class BodyType(str, Enum):
    TRIANGLE = "triangle"
    OVAL = "oval"
    INVERTED_TRIANGLE = "inverted_triangle"
    RECTANGLE = "rectangle"

class EyeColor(str, Enum):
    HAZEL = "hazel"
    AMBER = "amber"
    DARK_BROWN = "dark_brown"
    GREEN = "green"
    BLUE = "blue"
    GRAY = "gray"

class HairColor(str, Enum):
    GREY = "grey"
    PLATINUM = "platinum"
    BLONDE = "blonde"
    CHESTNUT_BROWN = "chestnut_brown"
    RED = "red"
    CHOCOLATE_BROWN = "chocolate_brown"
    BLACK = "black"

class ClothingSize(str, Enum):
    XS = "xs"
    S = "s"
    M = "m"
    L = "l"
    XL = "xl"
    XXL = "2xl"
    XXXL = "3xl"
    XXXXL = "4xl"

# Step 1: Basic Authentication
class UserAuth(BaseModel):
    email: EmailStr
    password: str

# Step 2: Physical Characteristics
class PhysicalCharacteristics(BaseModel):
    body_type: BodyType
    eye_color: EyeColor
    hair_color: HairColor
    height: float = Field(..., gt=0, lt=300)  # in cm
    weight: float = Field(..., gt=0, lt=500)  # in kg

# Step 3: Clothing Sizes
class ClothingSizes(BaseModel):
    tops_size: ClothingSize
    bottoms_size: ClothingSize
    bra_size: str = Field(..., pattern="^[0-9]{2}[A-H]$")  # e.g., "34B"

# Step 4: Style Focus
class StyleFocus(BaseModel):
    work_focus: int = Field(..., ge=1, le=10)
    free_time_focus: int = Field(..., ge=1, le=10)
    evening_focus: int = Field(..., ge=1, le=10)
    budget_preference: int = Field(..., gt=0)  # Monthly budget in currency

# Step 5: Style Exclusions
class StyleExclusions(BaseModel):
    excluded_styles: List[str] = []
    excluded_colors: List[str] = []

# Complete User Profile
class UserProfile(BaseModel):
    email: EmailStr
    body_type: BodyType
    eye_color: EyeColor
    hair_color: HairColor
    height: float
    weight: float
    tops_size: ClothingSize
    bottoms_size: ClothingSize
    bra_size: str
    work_focus: int
    free_time_focus: int
    evening_focus: int
    budget_preference: int
    excluded_styles: List[str]
    excluded_colors: List[str]

    class Config:
        from_attributes = True
