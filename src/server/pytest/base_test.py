"""
API接口测试基类

提供统一的HTTP请求封装、认证管理和响应处理，
所有接口测试类必须继承此基类
"""

import json
import requests
import time


class BaseAPITest:
    """
    API接口测试基类

    功能说明：
    1. 封装GET/POST/PUT/DELETE请求方法
    2. 统一管理Bearer Token认证头
    3. 提供统一的请求/响应打印格式
    4. 自动处理JSON序列化与中文显示
    """

    # 基础URL，根据实际环境修改
    BASE_URL = "http://localhost:8081"

    # 登录接口路径
    LOGIN_URL = "/login"

    # 认证Token缓存
    _token_cache = {}

    def _get_headers(self, token=None):
        """
        获取请求头

        参数：
            token: Bearer Token，为空则返回普通请求头
        返回：
            包含Authorization的请求头字典
        """
        headers = {"Content-Type": "application/json"}
        if token:
            headers["Authorization"] = f"Bearer {token}"
        return headers

    def _print_request(self, method, url, headers, data=None):
        """
        打印请求信息

        参数：
            method: 请求方法
            url: 请求URL
            headers: 请求头
            data: 请求体数据
        """
        print(f"→ 请求URL: {url}")
        print(f"→ 请求方法: {method}")
        if data:
            print(f"→ 请求参数: {json.dumps(data, ensure_ascii=False, indent=2)}")
        print(f"→ 请求头: {headers}")

    def _print_response(self, response):
        """
        打印响应信息

        参数：
            response: requests.Response对象
        """
        print(f"← 响应状态码: {response.status_code}")
        try:
            print(f"← 响应数据: {json.dumps(response.json(), ensure_ascii=False, indent=2)}")
        except Exception:
            print(f"← 响应文本: {response.text}")

    def get(self, url, params=None, headers=None):
        """
        发送GET请求

        参数：
            url: 请求URL
            params: 查询参数
            headers: 请求头
        返回：
            requests.Response对象
        """
        self._print_request("GET", url, headers, params)
        response = requests.get(url, params=params, headers=headers)
        self._print_response(response)
        return response

    def post(self, url, json=None, data=None, headers=None):
        """
        发送POST请求

        参数：
            url: 请求URL
            json: JSON请求体
            data: 表单数据
            headers: 请求头
        返回：
            requests.Response对象
        """
        self._print_request("POST", url, headers, json or data)
        response = requests.post(url, json=json, data=data, headers=headers)
        self._print_response(response)
        return response

    def put(self, url, json=None, data=None, headers=None):
        """
        发送PUT请求

        参数：
            url: 请求URL
            json: JSON请求体
            data: 表单数据
            headers: 请求头
        返回：
            requests.Response对象
        """
        self._print_request("PUT", url, headers, json or data)
        response = requests.put(url, json=json, data=data, headers=headers)
        self._print_response(response)
        return response

    def delete(self, url, headers=None):
        """
        发送DELETE请求

        参数：
            url: 请求URL
            headers: 请求头
        返回：
            requests.Response对象
        """
        self._print_request("DELETE", url, headers)
        response = requests.delete(url, headers=headers)
        self._print_response(response)
        return response

    @classmethod
    def login_and_get_token(cls, username="admin", password="admin123"):
        """
        登录系统并获取Bearer Token

        参数：
            username: 用户名
            password: 密码
        返回：
            Bearer Token字符串
        """
        # 使用缓存避免重复登录
        cache_key = f"{username}_{password}"
        if cache_key in cls._token_cache:
            token = cls._token_cache[cache_key]
            # 验证token是否仍然有效
            verify_url = f"{cls.BASE_URL}/getInfo"
            verify_headers = {"Authorization": f"Bearer {token}"}
            try:
                resp = requests.get(verify_url, headers=verify_headers)
                if resp.status_code == 200 and resp.json().get("code") == 200:
                    return token
            except Exception:
                pass
            # token失效，清除缓存重新登录
            del cls._token_cache[cache_key]

        # 执行登录
        login_url = f"{cls.BASE_URL}{cls.LOGIN_URL}"
        login_data = {"username": username, "password": password}
        response = requests.post(login_url, json=login_data,
                                 headers={"Content-Type": "application/json"})
        if response.status_code == 200:
            data = response.json()
            if data.get("code") == 200:
                # RuoYi登录接口token直接在data字段中返回
                token = data.get("token")
                if token:
                    cls._token_cache[cache_key] = token
                    return token
        return None

    @classmethod
    def clear_token_cache(cls):
        """清除Token缓存"""
        cls._token_cache = {}
