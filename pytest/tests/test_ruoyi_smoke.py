"""若依基础接口冒烟测试：验证登录与鉴权链路可用。"""

import pytest

from client import RuoYiClient
from config import BASE_URL, PASSWORD, USERNAME


@pytest.mark.smoke
@pytest.mark.api
class TestRuoYiSmoke:
    """若依核心接口连通性测试。"""

    def test_login_returns_token(self):
        """POST /login 应返回 code=200 与 token。"""
        client = RuoYiClient(base_url=BASE_URL)
        try:
            token = client.login(USERNAME, PASSWORD)
            assert isinstance(token, str)
            assert len(token) > 20
        finally:
            client.close()

    def test_get_info_with_auth(self, ruoyi_client: RuoYiClient):
        """GET /getInfo 应返回当前用户信息。"""
        response = ruoyi_client.get("/getInfo")
        assert response.status_code == 200

        payload = response.json()
        assert payload.get("code") == 200, payload.get("msg")
        assert payload.get("user", {}).get("userName") == USERNAME
        assert "roles" in payload
        assert "permissions" in payload

    def test_get_routers_with_auth(self, ruoyi_client: RuoYiClient):
        """GET /getRouters 应返回菜单路由。"""
        response = ruoyi_client.get("/getRouters")
        assert response.status_code == 200

        payload = response.json()
        assert payload.get("code") == 200, payload.get("msg")
        assert isinstance(payload.get("data"), list)

    def test_unauthorized_without_token(self):
        """未携带 token 访问受保护接口应被拒绝。"""
        client = RuoYiClient(base_url=BASE_URL)
        try:
            response = client.session.get(f"{BASE_URL}/getInfo", timeout=client.timeout)
            assert response.status_code == 200
            payload = response.json()
            assert payload.get("code") == 401
        finally:
            client.close()
