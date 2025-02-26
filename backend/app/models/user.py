from sqlalchemy import Column, Integer, String, Float, Boolean, JSON, ARRAY
from ..database import Base

class User(Base):
    __tablename__ = "users"

    id = Column(Integer, primary_key=True, index=True)
    email = Column(String, unique=True, index=True)
    hashed_password = Column(String)
    
    # Physical characteristics
    body_type = Column(String)  
    eye_color = Column(String)  
    hair_color = Column(String)  
    height = Column(Float)  
    weight = Column(Float)  
    
    # Sizing
    tops_size = Column(String)  
    bottoms_size = Column(String)  
    bra_size = Column(String)  
    
    # Style preferences
    work_focus = Column(Integer)  
    free_time_focus = Column(Integer)  
    evening_focus = Column(Integer)  
    budget_preference = Column(Integer)  
    
    # Exclusions stored as JSON arrays
    excluded_styles = Column(JSON)  
    excluded_colors = Column(JSON)  
    
    # Registration status
    registration_complete = Column(Boolean, default=False)
