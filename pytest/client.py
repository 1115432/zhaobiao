"""若依 API 客户端封装。"""

from __future__ import annotations

import requests

from config import BASE_URL, PASSWORD, REQUEST_TIMEOUT, USERNAME


class RuoYiClient:
    """封装若依登录与鉴权请求。"""

    def __init__(self, base_url: str = BASE_URL, timeout: int = REQUEST_TIMEOUT):
        self.base_url = base_url.rstrip("/")
        self.timeout = timeout
        self.session = requests.Session()
        self.session.headers.update({"Content-Type": "application/json"})
        self._token: str | None = None

    def login(self, username: str = USERNAME, password: str = PASSWORD) -> str:
        """登录并缓存 Bearer Token。"""
        response = self.session.post(
            f"{self.base_url}/login",
            json={"username": username, "password": password},
            timeout=self.timeout,
        )
        response.raise_for_status()
        payload = response.json()
        assert payload.get("code") == 200, f"登录失败: {payload.get('msg')}"
        token = payload.get("token")
        assert token, "登录响应缺少 token"
        self._token = token
        self.session.headers["Authorization"] = f"Bearer {token}"
        return token

    def ensure_login(self) -> str:
        """确保已登录，返回 token。"""
        if not self._token:
            return self.login()
        return self._token

    def get(self, path: str, **kwargs):
        self.ensure_login()
        return self.session.get(f"{self.base_url}{path}", timeout=self.timeout, **kwargs)

    def post(self, path: str, **kwargs):
        self.ensure_login()
        return self.session.post(f"{self.base_url}{path}", timeout=self.timeout, **kwargs)

    def put(self, path: str, **kwargs):
        self.ensure_login()
        return self.session.put(f"{self.base_url}{path}", timeout=self.timeout, **kwargs)

    def delete(self, path: str, **kwargs):
        self.ensure_login()
        return self.session.delete(f"{self.base_url}{path}", timeout=self.timeout, **kwargs)

    def upload(self, path: str, **kwargs):
        """multipart 上传（绕过 session 的 JSON Content-Type）。"""
        self.ensure_login()
        headers = dict(kwargs.pop("headers", {}) or {})
        headers["Authorization"] = f"Bearer {self._token}"
        return requests.post(
            f"{self.base_url}{path}",
            headers=headers,
            timeout=self.timeout,
            **kwargs,
        )

    def close(self) -> None:
        self.session.close()
