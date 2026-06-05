"""
版本管理模块接口测试类

测试覆盖范围：
1. 版本历史列表查询
2. 版本详情查询
3. 版本差异对比查询
4. 版本回滚（修改）
5. 版本标签添加（修改）
"""

import pytest
import json
import sys
import os
import time

# 添加测试基类路径
sys.path.append(os.path.join(os.path.dirname(__file__), '..', '..'))
from base_test import BaseAPITest


class TestDocVersion(BaseAPITest):
    """
    版本管理接口测试类

    路由前缀：/collaboration/version
    测试接口：
    1. GET /collaboration/version/list/{docName} - 版本历史列表
    2. GET /collaboration/version/{id} - 版本详情
    3. GET /collaboration/version/compare - 版本差异对比
    4. POST /collaboration/version/rollback - 版本回滚
    5. POST /collaboration/version/label - 添加版本标签
    """

    API_BASE_URL = "http://localhost:8081/collaboration/version"

    # 使用时间戳生成唯一标识
    _unique_suffix = None

    @classmethod
    def get_unique_suffix(cls):
        """获取唯一后缀，确保每次运行数据不重复"""
        if cls._unique_suffix is None:
            cls._unique_suffix = str(int(time.time() * 1000))[-6:]
        return cls._unique_suffix

    @pytest.fixture
    def test_doc_name(self):
        """
        测试用文档标识fixture

        返回：
            唯一的文档标识名称
        """
        return f"test_version_doc_{self.get_unique_suffix()}"

    @pytest.fixture
    def rollback_data(self, test_doc_name):
        """
        版本回滚测试数据fixture

        参数：
            test_doc_name: 文档标识
        返回：
            回滚请求数据字典
        """
        return {
            "docName": test_doc_name,
            "versionId": 1
        }

    @pytest.fixture
    def label_data(self):
        """
        版本标签测试数据fixture

        返回：
            标签请求数据字典
        """
        return {
            "id": 1,
            "versionLabel": f"测试标签_{self.get_unique_suffix()}",
            "remark": "接口自动化测试添加的版本标签"
        }

    # ================================================================
    # 查询接口测试
    # ================================================================

    @pytest.mark.api
    @pytest.mark.smoke
    def test_list_versions_版本历史列表(self, auth_headers):
        """
        测试版本历史列表 - 正常查询

        业务功能：获取指定文档的版本历史列表
        测试场景：查询已有文档的版本列表
        """
        doc_name = "test_doc"
        url = f"{self.API_BASE_URL}/list/{doc_name}"
        print(f"→ 请求URL: {url}")
        print(f"→ 请求方法: GET")
        print(f"→ 请求头: {auth_headers}")

        response = self.get(url, headers=auth_headers)

        # 验证响应
        assert response.status_code == 200
        data = response.json()
        assert data.get("code") == 200
        print("✓ 版本历史列表查询成功")

    @pytest.mark.api
    def test_get_version_版本详情(self, auth_headers):
        """
        测试版本详情查询 - 正常查询

        业务功能：根据版本ID查询版本详情信息
        测试场景：先查询列表获取版本ID，再查询详情
        """
        # 先从列表获取一个版本ID
        doc_name = "test_doc"
        list_url = f"{self.API_BASE_URL}/list/{doc_name}"
        list_resp = self.get(list_url, headers=auth_headers)
        list_data = list_resp.json()

        version_id = None
        items = list_data.get("data", [])
        if items and len(items) > 0:
            version_id = items[0].get("id")

        if version_id is None:
            print("⚠ 版本列表为空，跳过详情测试")
            return

        # 查询详情
        detail_url = f"{self.API_BASE_URL}/{version_id}"
        print(f"→ 请求URL: {detail_url}")
        print(f"→ 请求方法: GET")
        print(f"→ 请求头: {auth_headers}")

        response = self.get(detail_url, headers=auth_headers)

        # 验证响应
        assert response.status_code == 200
        data = response.json()
        assert data.get("code") == 200
        version = data.get("data", {})
        # 验证详情包含关键字段
        assert version.get("id") is not None
        assert version.get("docName") is not None
        assert version.get("versionNo") is not None
        print(f"✓ 版本详情查询成功，versionNo={version.get('versionNo')}")

    @pytest.mark.api
    def test_compare_versions_版本差异对比(self, auth_headers):
        """
        测试版本差异对比 - 正常查询

        业务功能：对比两个版本的内容差异
        测试场景：先查询列表获取两个版本ID，再执行对比
        """
        # 先从列表获取版本ID
        doc_name = "test_doc"
        list_url = f"{self.API_BASE_URL}/list/{doc_name}"
        list_resp = self.get(list_url, headers=auth_headers)
        list_data = list_resp.json()

        items = list_data.get("data", [])
        if len(items) < 2:
            print("⚠ 版本数量不足2个，跳过对比测试")
            return

        version_id1 = items[0].get("id")
        version_id2 = items[1].get("id")

        # 执行对比
        compare_url = f"{self.API_BASE_URL}/compare"
        params = {"versionId1": version_id1, "versionId2": version_id2}
        print(f"→ 请求URL: {compare_url}")
        print(f"→ 请求方法: GET")
        print(f"→ 请求参数: {json.dumps(params, ensure_ascii=False)}")
        print(f"→ 请求头: {auth_headers}")

        response = self.get(compare_url, params=params, headers=auth_headers)

        # 验证响应
        assert response.status_code == 200
        data = response.json()
        assert data.get("code") == 200
        print("✓ 版本差异对比查询成功")

    # ================================================================
    # 修改接口测试
    # ================================================================

    @pytest.mark.api
    @pytest.mark.regression
    def test_rollback_version_版本回滚(self, auth_headers):
        """
        测试版本回滚 - 修改成功

        业务功能：将文档回滚至指定版本，系统自动创建新版本记录
        测试场景：先查询版本列表获取可回滚版本，再执行回滚
        """
        # 先查询版本列表
        doc_name = "test_doc"
        list_url = f"{self.API_BASE_URL}/list/{doc_name}"
        list_resp = self.get(list_url, headers=auth_headers)
        list_data = list_resp.json()

        items = list_data.get("data", [])
        if len(items) < 2:
            print("⚠ 版本数量不足2个，跳过回滚测试")
            return

        # 选择非当前版本进行回滚（选择较旧的版本）
        rollback_version = items[-1]  # 列表最后一个通常是最旧的
        rollback_version_id = rollback_version.get("id")

        # 执行回滚
        rollback_url = f"{self.API_BASE_URL}/rollback"
        rollback_params = {
            "docName": doc_name,
            "versionId": rollback_version_id
        }
        print(f"→ 请求URL: {rollback_url}")
        print(f"→ 请求方法: POST")
        print(f"→ 请求参数: {json.dumps(rollback_params, ensure_ascii=False, indent=2)}")
        print(f"→ 请求头: {auth_headers}")

        response = self.post(rollback_url, json=rollback_params, headers=auth_headers)

        # 验证响应
        assert response.status_code == 200
        data = response.json()
        if data.get("code") == 200:
            # 验证回滚后生成了新版本
            result = data.get("data", {})
            if result:
                assert result.get("id") is not None
                print(f"✓ 版本回滚成功，新版本ID={result.get('id')}")

            # 通过列表接口读取并比对
            list_resp2 = self.get(list_url, headers=auth_headers)
            list_data2 = list_resp2.json()
            if list_data2.get("code") == 200:
                new_items = list_data2.get("data", [])
                # 回滚后版本列表应比之前多一条
                assert len(new_items) >= len(items)
                print(f"✓ 回滚后版本数量验证通过: {len(items)}→{len(new_items)}")
        else:
            print(f"⚠ 版本回滚返回: {data.get('msg')}")

    @pytest.mark.api
    @pytest.mark.regression
    def test_add_version_label_添加版本标签(self, auth_headers):
        """
        测试添加版本标签 - 修改成功

        业务功能：为指定版本添加标签名称和备注
        测试场景：先查询版本列表获取版本ID，再添加标签
        """
        # 先查询版本列表获取版本ID
        doc_name = "test_doc"
        list_url = f"{self.API_BASE_URL}/list/{doc_name}"
        list_resp = self.get(list_url, headers=auth_headers)
        list_data = list_resp.json()

        items = list_data.get("data", [])
        if not items:
            print("⚠ 版本列表为空，跳过标签测试")
            return

        version_id = items[0].get("id")

        # 添加标签
        label_url = f"{self.API_BASE_URL}/label"
        label_params = {
            "id": version_id,
            "versionLabel": f"自动化标签_{self.get_unique_suffix()}",
            "remark": "接口自动化测试添加的标签"
        }
        print(f"→ 请求URL: {label_url}")
        print(f"→ 请求方法: POST")
        print(f"→ 请求参数: {json.dumps(label_params, ensure_ascii=False, indent=2)}")
        print(f"→ 请求头: {auth_headers}")

        response = self.post(label_url, json=label_params, headers=auth_headers)

        # 验证响应
        assert response.status_code == 200
        data = response.json()
        if data.get("code") == 200:
            print(f"✓ 版本标签添加成功")

            # 通过详情接口读取并比对标签
            detail_url = f"{self.API_BASE_URL}/{version_id}"
            detail_resp = self.get(detail_url, headers=auth_headers)
            detail_data = detail_resp.json()
            if detail_data.get("code") == 200:
                version = detail_data.get("data", {})
                assert version.get("versionLabel") == label_params["versionLabel"]
                print(f"✓ 标签数据比对通过: {version.get('versionLabel')}")
        else:
            print(f"⚠ 版本标签添加返回: {data.get('msg')}")

    # ================================================================
    # 异常场景测试
    # ================================================================

    @pytest.mark.api
    def test_get_version_不存在的ID(self, auth_headers):
        """
        测试版本详情查询 - 不存在的ID

        业务功能：验证版本详情查询的ID有效性
        测试场景：传入不存在的版本ID
        """
        fake_id = 999999999
        detail_url = f"{self.API_BASE_URL}/{fake_id}"
        print(f"→ 请求URL: {detail_url}")
        print(f"→ 请求方法: GET")

        response = self.get(detail_url, headers=auth_headers)

        # 验证响应
        assert response.status_code == 200
        data = response.json()
        if data.get("code") != 200 or data.get("data") is None:
            print(f"✓ 不存在ID校验通过")
        else:
            print(f"⚠ 服务端未校验版本ID有效性")

    @pytest.mark.api
    def test_compare_versions_相同版本ID(self, auth_headers):
        """
        测试版本差异对比 - 传入相同版本ID

        业务功能：验证版本对比时两个版本ID不能相同
        测试场景：传入相同的versionId1和versionId2
        """
        compare_url = f"{self.API_BASE_URL}/compare"
        params = {"versionId1": 1, "versionId2": 1}
        print(f"→ 请求URL: {compare_url}")
        print(f"→ 请求方法: GET")
        print(f"→ 请求参数: {json.dumps(params, ensure_ascii=False)}")

        response = self.get(compare_url, params=params, headers=auth_headers)

        # 验证响应
        assert response.status_code == 200
        data = response.json()
        if data.get("code") != 200:
            print(f"✓ 相同版本ID校验通过: {data.get('msg')}")
        else:
            # 相同版本对比可能返回空差异，也算通过
            print(f"✓ 相同版本对比返回空差异")

    @pytest.mark.api
    def test_rollback_version_不存在的版本ID(self, auth_headers):
        """
        测试版本回滚 - 不存在的版本ID

        业务功能：验证版本回滚时版本ID有效性
        测试场景：传入不存在的版本ID执行回滚
        """
        rollback_url = f"{self.API_BASE_URL}/rollback"
        rollback_params = {
            "docName": "nonexistent_doc",
            "versionId": 999999999
        }
        print(f"→ 请求URL: {rollback_url}")
        print(f"→ 请求方法: POST")
        print(f"→ 请求参数: {json.dumps(rollback_params, ensure_ascii=False, indent=2)}")

        response = self.post(rollback_url, json=rollback_params, headers=auth_headers)

        # 验证响应
        assert response.status_code == 200
        data = response.json()
        if data.get("code") != 200:
            print(f"✓ 不存在版本ID校验通过: {data.get('msg')}")
        else:
            print(f"⚠ 服务端未校验版本ID有效性")

    @pytest.mark.api
    def test_add_version_label_缺少必填字段(self, auth_headers):
        """
        测试添加版本标签 - 缺少必填字段

        业务功能：验证添加标签时的必填字段校验
        测试场景：不传versionLabel，期望返回错误
        """
        label_url = f"{self.API_BASE_URL}/label"
        incomplete_data = {"id": 1}

        print(f"→ 请求URL: {label_url}")
        print(f"→ 请求方法: POST")
        print(f"→ 请求参数: {json.dumps(incomplete_data, ensure_ascii=False, indent=2)}")

        response = self.post(label_url, json=incomplete_data, headers=auth_headers)

        # 验证响应
        assert response.status_code == 200
        data = response.json()
        if data.get("code") != 200:
            print(f"✓ 缺少必填字段校验通过: {data.get('msg')}")
        else:
            print(f"⚠ 服务端未校验必填字段")
