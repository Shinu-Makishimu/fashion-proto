from sqlalchemy.orm import relationship
from .user import User, BodyType, EyeColor, HairColor, ClothingSize
from .wardrobe import ClothingItem, ClothingCategory

# Update User model with relationship
User.wardrobe_items = relationship("ClothingItem", back_populates="user")
