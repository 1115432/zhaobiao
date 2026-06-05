"""
pytest配置文件

提供全局fixture定义，包括：
1. auth_headers：认证请求头fixture
2. base_url：基础URL fixture
"""

import pytest
import sys
import os

# 添加测试基类路径
sys.path.append(os.path.join(os.path.dirname(__file__), '..'))

from base_test import BaseAPITest


@pytest.fixture(scope="session")
def base_url():
    """
    基础URL fixture

    返回：
        后端服务基础URL
    """
    return BaseAPITest.BASE_URL


@pytest.fixture(scope="session")
def auth_headers():
    """
    认证请求头fixture

    通过admin账户登录获取Bearer Token，
    session级别复用同一Token避免重复登录

    返回：
        包含Authorization头的字典
    """
    token = BaseAPITest.login_and_get_token("admin", "admin123")
    assert token is not None, "登录失败，无法获取Token"
    headers = {
        "Content-Type": "application/json",
        "Authorization": f"Bearer {token}"
    }
    return headers


@pytest.fixture(scope="session")
def base_test_instance():
    """
    BaseAPITest实例fixture

    返回：
        BaseAPITest实例，用于调用封装的请求方法
    """
    return BaseAPITest()
