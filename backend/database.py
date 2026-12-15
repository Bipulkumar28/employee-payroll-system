import os
from sqlalchemy import create_engine
from sqlalchemy.orm import declarative_base
from sqlalchemy.orm import sessionmaker

# DB_URL = os.getenv("DATABASE_URL", "postgresql://medassist_user:medassist_password@localhost/medassist")

# Use this snippet to use SQLite if you can't start postgresql
DB_URL = os.getenv("DATABASE_URL", "sqlite:///./medassist.db")
connect_args = {"check_same_thread": False} if DB_URL.startswith("sqlite") else {}

engine = create_engine(DB_URL, connect_args=connect_args)

SessionLocal = sessionmaker(autocommit=False, autoflush=False, bind=engine)

Base = declarative_base()

def get_db():
    db = SessionLocal()
    try:
        yield db
    finally:
        db.close()
