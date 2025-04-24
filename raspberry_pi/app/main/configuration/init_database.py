import asyncio
from main.database import init_db
from main.models import Base

# This file initializes the database by creating the necessary tables.
# only execute this file once to create the database and tables.

if __name__ == "__main__":
    asyncio.run(init_db())
    print("Database initialized.")