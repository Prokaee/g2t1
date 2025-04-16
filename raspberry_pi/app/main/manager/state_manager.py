from ..models import Base, StateFile
from sqlalchemy.ext.asyncio import AsyncSession


class StateFileManager:
    def __init__(self, session: AsyncSession):
        self.session = session

    async def _get_statefile(self) -> StateFile | None:
        return await self.session.get(StateFile, 1)

    async def get(self, field: str):
        statefile = await self._get_statefile()
        return getattr(statefile, field) if statefile else None

    async def set(self, field: str, value: str) -> bool:
        statefile = await self._get_statefile()
        if not statefile:
            return False
        setattr(statefile, field, value)
        await self.session.commit()
        return True
