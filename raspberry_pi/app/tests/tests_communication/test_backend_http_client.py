import pytest
from sqlalchemy.ext.asyncio import AsyncSession 
from unittest.mock import AsyncMock 
from main.communication.backend.http_client import build_base_url

pytestmark = pytest.mark.asyncio

async def test_build_base_url_success(mocker):
    """Test build_base_url when helper provides valid data."""
    # ARRANGE
    mock_session = AsyncMock(spec=AsyncSession) 
    expected_address = "test.example.com"
    expected_port = 9000
    expected_pi_id = "pi-007"
    
    mocker.patch(
        "main.communication.backend_http_client.get_webapp_port_generated_id", 
        return_value=(expected_address, expected_port, expected_pi_id)
    )

    # ACT
    base_url, pi_id = await build_base_url(mock_session)

    # ASSERT
    assert base_url == f"http://{expected_address}:{expected_port}/device/raspberry-pi"
    assert pi_id == expected_pi_id