from sqlalchemy import create_engine
from sqlalchemy.ext.declarative import declarative_base
from sqlalchemy.orm import sessionmaker
import os

# Create the app directory if it doesn't exist
if not os.path.exists("app"):
    os.makedirs("app")

SQLALCHEMY_DATABASE_URL = "sqlite:///app/fashion_app.db"

engine = create_engine(
    SQLALCHEMY_DATABASE_URL, connect_args={"check_same_thread": False}
)
SessionLocal = sessionmaker(autocommit=False, autoflush=False, bind=engine)

Base = declarative_base()

def get_db():
    db = SessionLocal()
    try:
        yield db
    finally:
        db.close()

# Import models after Base is defined
from .models import user

# Create tables
Base.metadata.create_all(bind=engine)
