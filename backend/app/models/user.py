from sqlalchemy import Column, Integer, String, Float, Enum, JSON, Boolean
from ..database import Base
import enum

class BodyType(str, enum.Enum):
    TRIANGLE = "triangle"
    OVAL = "oval"
    INVERTED_TRIANGLE = "inverted_triangle"
    RECTANGLE = "rectangle"

class EyeColor(str, enum.Enum):
    HAZEL = "hazel"
    AMBER = "amber"
    DARK_BROWN = "dark_brown"
    GREEN = "green"
    BLUE = "blue"
    GRAY = "gray"

class HairColor(str, enum.Enum):
    GREY = "grey"
    PLATINUM = "platinum"
    BLONDE = "blonde"
    CHESTNUT_BROWN = "chestnut_brown"
    RED = "red"
    CHOCOLATE_BROWN = "chocolate_brown"
    BLACK = "black"

class ClothingSize(str, enum.Enum):
    XS = "xs"
    S = "s"
    M = "m"
    L = "l"
    XL = "xl"
    XXL = "2xl"
    XXXL = "3xl"
    XXXXL = "4xl"

class User(Base):
    __tablename__ = "users"

    id = Column(Integer, primary_key=True, index=True)
    email = Column(String, unique=True, index=True)
    hashed_password = Column(String)
    
    # Physical characteristics
    body_type = Column(Enum(BodyType))
    eye_color = Column(Enum(EyeColor))
    hair_color = Column(Enum(HairColor))
    height = Column(Float)  # in cm
    weight = Column(Float)  # in kg
    
    # Clothing sizes
    tops_size = Column(Enum(ClothingSize))
    bottoms_size = Column(Enum(ClothingSize))
    bra_size = Column(String)  # Stored as string due to complex sizing (e.g., "34B")
    
    # Style preferences
    work_focus = Column(Integer)  # 1-10
    free_time_focus = Column(Integer)  # 1-10
    evening_focus = Column(Integer)  # 1-10
    budget_preference = Column(Integer)  # Monthly budget in currency
    
    # Exclusions and preferences
    excluded_styles = Column(JSON)  # List of excluded clothing types
    excluded_colors = Column(JSON)  # List of excluded colors/prints/textures

    # Registration status
    registration_complete = Column(Boolean, default=False)
