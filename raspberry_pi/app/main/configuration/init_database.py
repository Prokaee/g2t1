import asyncio
from main.database import init_db
from main.models import Base

if __name__ == "__main__":
    asyncio.run(init_db())
