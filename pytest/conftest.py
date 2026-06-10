"""pytest 全局 fixture。"""

import pytest

from client import RuoYiClient
from config import BASE_URL


@pytest.fixture(scope="session")
def ruoyi_client() -> RuoYiClient:
    """会话级若依客户端，自动登录并复用 token。"""
    client = RuoYiClient(base_url=BASE_URL)
    client.login()
    yield client
    client.close()


@pytest.fixture(scope="session")
def auth_headers(ruoyi_client: RuoYiClient) -> dict[str, str]:
    """带 Authorization 的请求头。"""
    ruoyi_client.ensure_login()
    return dict(ruoyi_client.session.headers)
