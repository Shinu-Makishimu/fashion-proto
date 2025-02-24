from sqlalchemy import Column, Integer, String, Float, ForeignKey, Enum, Boolean
from sqlalchemy.orm import relationship
from ..database import Base
import enum

class ClothingCategory(str, enum.Enum):
    TOPS = "tops"
    BOTTOMS = "bottoms"
    DRESSES = "dresses"
    OUTERWEAR = "outerwear"
    SHOES = "shoes"
    ACCESSORIES = "accessories"

class ClothingItem(Base):
    __tablename__ = "clothing_items"

    id = Column(Integer, primary_key=True, index=True)
    user_id = Column(Integer, ForeignKey("users.id"))
    category = Column(Enum(ClothingCategory))
    name = Column(String)
    brand = Column(String)
    color = Column(String)
    size = Column(String)
    image_url = Column(String)
    is_user_owned = Column(Boolean, default=True)  # False for suggested items
    retailer_url = Column(String, nullable=True)  # For suggested items
    price = Column(Float, nullable=True)  # For suggested items

    user = relationship("User", back_populates="wardrobe_items")
