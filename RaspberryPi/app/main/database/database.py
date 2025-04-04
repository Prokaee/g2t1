from sqlalchemy.ext.asyncio import create_async_engine, async_sessionmaker

# Database-URL
DB_URL = "sqlite+aiosqlite:///./state.db"

# Asyncio-compartible Engine -> eco false so no SQLAlchemy logs
engine = create_async_engine(DB_URL, echo=False)

# Sessionmaker
async_session = async_sessionmaker(engine, expire_on_commit=False)