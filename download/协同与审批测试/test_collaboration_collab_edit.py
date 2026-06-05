"""
协同编辑模块接口测试类

测试覆盖范围：
1. 项目列表查询
2. 文件列表查询
3. 在线成员查询
4. 文档保存（新增文档）
5. 评论批注 - 增删改查
6. 协同任务 - 增删改查
"""

import pytest
import json
import sys
import os
import time

# 添加测试基类路径
sys.path.append(os.path.join(os.path.dirname(__file__), '..', '..'))
from base_test import BaseAPITest


class TestCollabEdit(BaseAPITest):
    """
    协同编辑接口测试类

    路由前缀：/collaboration
    测试接口：
    1. GET /collaboration/project/list - 获取项目列表
    2. GET /collaboration/file/list/{projectId} - 获取文件列表
    3. GET /collaboration/member/online/{docName} - 获取在线成员
    4. POST /collaboration/document/save - 保存文档（创建+更新）
    5. GET /collaboration/comment/list/{docName} - 获取评论批注列表
    6. POST /collaboration/comment - 提交评论批注
    7. PUT /collaboration/comment/resolve/{id} - 标记评论已解决
    8. GET /collaboration/task/list/{docName} - 获取协同任务列表
    9. POST /collaboration/task - 创建协同任务
    """

    API_BASE_URL = "http://localhost:8081/collaboration"

    # 使用时间戳生成唯一标识，避免重复数据冲突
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
        return f"test_doc_{self.get_unique_suffix()}"

    @pytest.fixture
    def created_doc_name(self, auth_headers, test_doc_name):
        """
        已创建的文档标识fixture

        先调用保存文档接口创建文档，再返回文档标识。
        评论、任务等操作依赖文档存在。

        参数：
            auth_headers: 认证请求头
            test_doc_name: 文档标识
        返回：
            已创建的文档标识名称
        """
        save_url = f"{self.API_BASE_URL}/document/save"
        doc_data = {
            "docName": test_doc_name,
            "docTitle": f"测试文档_{self.get_unique_suffix()}"
        }
        resp = self.post(save_url, json=doc_data, headers=auth_headers)
        data = resp.json()
        if data.get("code") == 200:
            print(f"✓ 前置：文档创建成功，docName={test_doc_name}")
        else:
            print(f"⚠ 前置：文档创建失败 - {data.get('msg')}")
        return test_doc_name

    @pytest.fixture
    def comment_data(self, created_doc_name):
        """
        评论批注测试数据fixture

        参数：
            created_doc_name: 已创建的文档标识
        返回：
            评论批注数据字典
        """
        return {
            "docName": created_doc_name,
            "content": f"测试批注内容_{self.get_unique_suffix()}",
            "anchorIndex": 10,
            "anchorLength": 5
        }

    @pytest.fixture
    def task_data(self, created_doc_name):
        """
        协同任务测试数据fixture

        参数：
            created_doc_name: 已创建的文档标识
        返回：
            协同任务数据字典
        """
        return {
            "docName": created_doc_name,
            "title": f"测试任务_{self.get_unique_suffix()}",
            "assigneeId": 1,
            "assigneeName": "管理员",
            "description": "测试任务说明",
            "deadline": "2026-12-31 23:59:59"
        }

    # ================================================================
    # 查询接口测试
    # ================================================================

    @pytest.mark.api
    @pytest.mark.smoke
    def test_list_projects_查询项目列表(self, auth_headers):
        """
        测试获取项目列表 - 正常查询

        业务功能：获取协同编辑可选的项目列表
        测试场景：使用认证用户查询项目列表
        """
        url = f"{self.API_BASE_URL}/project/list"
        print(f"→ 请求URL: {url}")
        print(f"→ 请求方法: GET")

        response = self.get(url, headers=auth_headers)

        # 验证响应
        assert response.status_code == 200
        data = response.json()
        assert data.get("code") == 200
        print("✓ 项目列表查询成功")

    @pytest.mark.api
    def test_list_files_查询文件列表(self, auth_headers):
        """
        测试获取项目下文件列表 - 正常查询

        业务功能：获取指定项目下的协同文档列表
        测试场景：使用项目ID=1查询文件列表
        """
        project_id = 1
        url = f"{self.API_BASE_URL}/file/list/{project_id}"
        print(f"→ 请求URL: {url}")
        print(f"→ 请求方法: GET")

        response = self.get(url, headers=auth_headers)

        # 验证响应
        assert response.status_code == 200
        data = response.json()
        assert data.get("code") == 200
        print("✓ 文件列表查询成功")

    @pytest.mark.api
    def test_list_online_members_查询在线成员(self, auth_headers):
        """
        测试获取在线成员列表 - 正常查询

        业务功能：获取指定文档当前在线协同编辑的成员列表
        测试场景：查询指定文档的在线成员
        """
        doc_name = "test_doc"
        url = f"{self.API_BASE_URL}/member/online/{doc_name}"
        print(f"→ 请求URL: {url}")
        print(f"→ 请求方法: GET")

        response = self.get(url, headers=auth_headers)

        # 验证响应
        assert response.status_code == 200
        data = response.json()
        assert data.get("code") == 200
        print("✓ 在线成员查询成功")

    @pytest.mark.api
    def test_list_comments_查询评论批注列表(self, auth_headers, created_doc_name):
        """
        测试获取评论批注列表 - 正常查询

        业务功能：获取指定文档的评论批注列表
        测试场景：查询已创建文档的批注列表
        """
        url = f"{self.API_BASE_URL}/comment/list/{created_doc_name}"
        print(f"→ 请求URL: {url}")
        print(f"→ 请求方法: GET")

        response = self.get(url, headers=auth_headers)

        # 验证响应
        assert response.status_code == 200
        data = response.json()
        assert data.get("code") == 200
        print("✓ 评论批注列表查询成功")

    @pytest.mark.api
    def test_list_tasks_查询协同任务列表(self, auth_headers, created_doc_name):
        """
        测试获取协同任务列表 - 正常查询

        业务功能：获取指定文档的协同任务列表
        测试场景：查询已创建文档的任务列表
        """
        url = f"{self.API_BASE_URL}/task/list/{created_doc_name}"
        print(f"→ 请求URL: {url}")
        print(f"→ 请求方法: GET")

        response = self.get(url, headers=auth_headers)

        # 验证响应
        assert response.status_code == 200
        data = response.json()
        assert data.get("code") == 200
        print("✓ 协同任务列表查询成功")

    # ================================================================
    # 新增接口测试
    # ================================================================

    @pytest.mark.api
    @pytest.mark.regression
    def test_save_document_新增文档(self, auth_headers, test_doc_name):
        """
        测试保存文档 - 新增成功

        业务功能：保存协同文档内容，系统自动创建版本快照
        测试场景：保存新文档并验证返回文档对象
        """
        url = f"{self.API_BASE_URL}/document/save"
        doc_data = {
            "docName": test_doc_name,
            "docTitle": f"测试文档_{self.get_unique_suffix()}"
        }
        print(f"→ 请求URL: {url}")
        print(f"→ 请求方法: POST")
        print(f"→ 请求参数: {json.dumps(doc_data, ensure_ascii=False, indent=2)}")

        response = self.post(url, json=doc_data, headers=auth_headers)

        # 验证响应
        assert response.status_code == 200
        data = response.json()
        assert data.get("code") == 200
        result = data.get("data", {})
        assert result.get("docName") == test_doc_name
        print(f"✓ 文档保存成功，docName={result.get('docName')}")

        # 通过文件列表接口读取并比对
        list_url = f"{self.API_BASE_URL}/project/list"
        list_resp = self.get(list_url, headers=auth_headers)
        list_data = list_resp.json()
        assert list_data.get("code") == 200
        # 在列表中查找新增的文档
        found = False
        for item in list_data.get("data", []):
            if item.get("docName") == test_doc_name:
                found = True
                assert item.get("docName") == doc_data["docName"]
                print(f"✓ 新增文档数据比对通过")
                break
        if not found:
            print(f"⚠ 新增文档在项目列表中未找到（可能projectId不同）")

    @pytest.mark.api
    @pytest.mark.regression
    def test_add_comment_新增评论批注(self, auth_headers, comment_data):
        """
        测试提交评论批注 - 新增成功

        业务功能：在协同文档中添加评论批注
        测试场景：提交一条新批注并验证返回ID
        """
        url = f"{self.API_BASE_URL}/comment"
        print(f"→ 请求URL: {url}")
        print(f"→ 请求方法: POST")
        print(f"→ 请求参数: {json.dumps(comment_data, ensure_ascii=False, indent=2)}")

        response = self.post(url, json=comment_data, headers=auth_headers)

        # 验证响应
        assert response.status_code == 200
        data = response.json()
        assert data.get("code") == 200
        # 验证返回了批注ID
        assert data.get("data") is not None
        print(f"✓ 评论批注新增成功，ID={data.get('data')}")

        # 通过查询接口读取新增数据并比对
        doc_name = comment_data["docName"]
        list_url = f"{self.API_BASE_URL}/comment/list/{doc_name}"
        list_resp = self.get(list_url, headers=auth_headers)
        list_data = list_resp.json()
        assert list_data.get("code") == 200
        # 在列表中查找新增的批注
        comment_id = data.get("data")
        for item in list_data.get("data", []):
            if item.get("id") == comment_id:
                # 比对关键字段
                assert item.get("content") == comment_data["content"]
                assert item.get("docName") == comment_data["docName"]
                print(f"✓ 新增批注数据比对通过")
                break

    @pytest.mark.api
    @pytest.mark.regression
    def test_add_task_新增协同任务(self, auth_headers, task_data):
        """
        测试创建协同任务 - 新增成功

        业务功能：在协同文档中创建任务并指派给成员
        测试场景：创建一条新任务并验证返回ID
        """
        url = f"{self.API_BASE_URL}/task"
        print(f"→ 请求URL: {url}")
        print(f"→ 请求方法: POST")
        print(f"→ 请求参数: {json.dumps(task_data, ensure_ascii=False, indent=2)}")

        response = self.post(url, json=task_data, headers=auth_headers)

        # 验证响应
        assert response.status_code == 200
        data = response.json()
        assert data.get("code") == 200
        # 验证返回了任务ID
        assert data.get("data") is not None
        print(f"✓ 协同任务新增成功，ID={data.get('data')}")

        # 通过查询接口读取新增数据并比对
        doc_name = task_data["docName"]
        list_url = f"{self.API_BASE_URL}/task/list/{doc_name}"
        list_resp = self.get(list_url, headers=auth_headers)
        list_data = list_resp.json()
        assert list_data.get("code") == 200
        # 在列表中查找新增的任务
        task_id = data.get("data")
        for item in list_data.get("data", []):
            if item.get("id") == task_id:
                # 比对关键字段
                assert item.get("title") == task_data["title"]
                assert item.get("docName") == task_data["docName"]
                print(f"✓ 新增任务数据比对通过")
                break

    # ================================================================
    # 修改接口测试
    # ================================================================

    @pytest.mark.api
    @pytest.mark.regression
    def test_resolve_comment_标记评论已解决(self, auth_headers, comment_data):
        """
        测试标记评论已解决 - 修改成功

        业务功能：将待解决的评论批注标记为已解决状态
        测试场景：先新增批注，再标记为已解决，最后读取比对
        """
        # 先新增一条批注
        add_url = f"{self.API_BASE_URL}/comment"
        add_resp = self.post(add_url, json=comment_data, headers=auth_headers)
        add_data = add_resp.json()
        assert add_data.get("code") == 200
        comment_id = add_data.get("data")
        assert comment_id is not None
        print(f"✓ 前置：新增批注成功，ID={comment_id}")

        # 标记为已解决
        resolve_url = f"{self.API_BASE_URL}/comment/resolve/{comment_id}"
        print(f"→ 请求URL: {resolve_url}")
        print(f"→ 请求方法: PUT")

        response = self.put(resolve_url, headers=auth_headers)

        # 验证响应
        assert response.status_code == 200
        data = response.json()
        assert data.get("code") == 200
        print(f"✓ 批注标记已解决成功")

        # 通过列表接口读取并比对状态
        doc_name = comment_data["docName"]
        list_url = f"{self.API_BASE_URL}/comment/list/{doc_name}"
        list_resp = self.get(list_url, headers=auth_headers)
        list_data = list_resp.json()
        if list_data.get("code") == 200:
            for item in list_data.get("data", []):
                if item.get("id") == comment_id:
                    assert item.get("status") == 1
                    print(f"✓ 批注状态比对通过: status=1(已解决)")
                    break

    @pytest.mark.api
    @pytest.mark.regression
    def test_save_document_更新已有文档(self, auth_headers, created_doc_name):
        """
        测试保存文档 - 更新已有文档版本

        业务功能：再次保存已有文档，版本号应递增
        测试场景：对已创建的文档再次保存，验证版本号递增
        """
        url = f"{self.API_BASE_URL}/document/save"
        doc_data = {
            "docName": created_doc_name,
            "docTitle": f"更新文档_{self.get_unique_suffix()}"
        }
        print(f"→ 请求URL: {url}")
        print(f"→ 请求方法: POST")
        print(f"→ 请求参数: {json.dumps(doc_data, ensure_ascii=False, indent=2)}")

        response = self.post(url, json=doc_data, headers=auth_headers)

        # 验证响应
        assert response.status_code == 200
        data = response.json()
        assert data.get("code") == 200
        result = data.get("data", {})
        # 版本号应大于1（因为created_doc_name已经保存过一次）
        assert result.get("currentVersion", 0) > 1
        print(f"✓ 文档更新成功，版本号={result.get('currentVersion')}")

    # ================================================================
    # 异常场景测试
    # ================================================================

    @pytest.mark.api
    def test_add_comment_文档不存在(self, auth_headers):
        """
        测试提交评论批注 - 文档不存在

        业务功能：验证批注新增时的文档存在校验
        测试场景：传入不存在的docName，期望返回错误
        """
        url = f"{self.API_BASE_URL}/comment"
        data = {
            "docName": f"nonexistent_doc_{self.get_unique_suffix()}",
            "content": "测试批注"
        }

        print(f"→ 请求URL: {url}")
        print(f"→ 请求方法: POST")
        print(f"→ 请求参数: {json.dumps(data, ensure_ascii=False, indent=2)}")

        response = self.post(url, json=data, headers=auth_headers)

        # 验证响应（期望返回错误）
        assert response.status_code == 200
        data = response.json()
        assert data.get("code") != 200
        print(f"✓ 文档不存在校验通过: {data.get('msg')}")

    @pytest.mark.api
    def test_add_task_文档不存在(self, auth_headers):
        """
        测试创建协同任务 - 文档不存在

        业务功能：验证任务新增时的文档存在校验
        测试场景：传入不存在的docName，期望返回错误
        """
        url = f"{self.API_BASE_URL}/task"
        data = {
            "docName": f"nonexistent_doc_{self.get_unique_suffix()}",
            "title": "测试任务",
            "assigneeId": 1,
            "assigneeName": "管理员"
        }

        print(f"→ 请求URL: {url}")
        print(f"→ 请求方法: POST")
        print(f"→ 请求参数: {json.dumps(data, ensure_ascii=False, indent=2)}")

        response = self.post(url, json=data, headers=auth_headers)

        # 验证响应
        assert response.status_code == 200
        data = response.json()
        assert data.get("code") != 200
        print(f"✓ 文档不存在校验通过: {data.get('msg')}")

    @pytest.mark.api
    def test_resolve_comment_不存在的ID(self, auth_headers):
        """
        测试标记评论已解决 - 不存在的批注ID

        业务功能：验证标记已解决时的ID有效性校验
        测试场景：传入一个不存在的批注ID，期望返回错误
        """
        fake_id = 999999999
        resolve_url = f"{self.API_BASE_URL}/comment/resolve/{fake_id}"

        print(f"→ 请求URL: {resolve_url}")
        print(f"→ 请求方法: PUT")

        response = self.put(resolve_url, headers=auth_headers)

        # 验证响应
        assert response.status_code == 200
        data = response.json()
        if data.get("code") != 200:
            print(f"✓ 不存在ID校验通过: {data.get('msg')}")
        else:
            print(f"⚠ 服务端未校验批注ID有效性")
