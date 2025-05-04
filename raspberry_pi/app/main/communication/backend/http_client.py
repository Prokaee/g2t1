import httpx
from sqlalchemy.future import select
from sqlalchemy.ext.asyncio import AsyncSession
from fastapi import HTTPException
from sqlalchemy import Tuple
from sqlalchemy.ext.asyncio import AsyncSession
from app.main.database.database_helpers import get_webapp_port_generated_id


async def build_base_url(session: AsyncSession) -> str:
    webapp_address , webapp_port, generated_id= await get_webapp_port_generated_id(session)
    return f"{webapp_address}:{webapp_port}/device/raspberry-pi", generated_id


async def fetch_json(url: str) -> dict:
    async with httpx.AsyncClient(timeout=5.0) as client:
        r = await client.get(url)
        r.raise_for_status()
        return r.json()

async def download_song_bytes(url: str) -> Tuple[bytes, str]:
    async with httpx.AsyncClient(timeout=5.0) as client:
        r = await client.get(url)
        r.raise_for_status()
        cd = r.headers.get("Content-Disposition", "")
        if "filename=" not in cd:
            raise HTTPException(500, "Filename missing")
        filename = cd.split("filename=")[1].strip('"')
        return r.content, filename
