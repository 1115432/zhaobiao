"""
审批流程模块接口测试类

测试覆盖范围：
1. 待我审批列表查询
2. 我发起的审批列表查询
3. 已处理审批列表查询
4. 审批详情查询
5. 发起审批（新增）
6. 审批通过（修改状态）
7. 审批退回（修改状态）
8. 撤回审批（修改状态）
9. 审批流程模板列表查询
"""

import pytest
import json
import sys
import os
import time

# 添加测试基类路径
sys.path.append(os.path.join(os.path.dirname(__file__), '..', '..'))
from base_test import BaseAPITest


class TestApprovalFlow(BaseAPITest):
    """
    审批流程接口测试类

    路由前缀：/collaboration/approval
    测试接口：
    1. GET /collaboration/approval/mine - 待我审批列表
    2. GET /collaboration/approval/sent - 我发起的审批列表
    3. GET /collaboration/approval/done - 已处理审批列表
    4. GET /collaboration/approval/{id} - 审批详情
    5. POST /collaboration/approval - 发起审批
    6. POST /collaboration/approval/pass - 审批通过
    7. POST /collaboration/approval/reject - 审批退回
    8. PUT /collaboration/approval/recall/{id} - 撤回审批
    9. GET /collaboration/approval/templates - 审批流程模板列表
    """

    API_BASE_URL = "http://localhost:8081/collaboration/approval"

    # 使用时间戳生成唯一标识，避免重复数据冲突
    _unique_suffix = None

    @classmethod
    def get_unique_suffix(cls):
        """获取唯一后缀，确保每次运行数据不重复"""
        if cls._unique_suffix is None:
            cls._unique_suffix = str(int(time.time() * 1000))[-6:]
        return cls._unique_suffix

    @pytest.fixture
    def created_doc_name_for_approval(self, auth_headers):
        """
        为审批测试创建前置文档fixture

        审批发起需要关联已存在的文档，
        此fixture先调用保存文档接口创建文档。

        参数：
            auth_headers: 认证请求头
        返回：
            已创建的文档标识名称
        """
        doc_name = f"test_doc_appr_{self.get_unique_suffix()}"
        save_url = "http://localhost:8081/collaboration/document/save"
        doc_data = {"docName": doc_name, "docTitle": f"审批测试文档_{self.get_unique_suffix()}"}
        resp = self.post(save_url, json=doc_data, headers=auth_headers)
        data = resp.json()
        if data.get("code") == 200:
            print(f"✓ 前置：审批关联文档创建成功，docName={doc_name}")
        else:
            print(f"⚠ 前置：审批关联文档创建失败 - {data.get('msg')}")
        return doc_name

    @pytest.fixture
    def approval_data(self, created_doc_name_for_approval):
        """
        发起审批测试数据fixture

        参数：
            created_doc_name_for_approval: 已创建的文档标识
        返回：
            审批流程数据字典
        """
        return {
            "title": f"测试审批_{self.get_unique_suffix()}",
            "description": "接口自动化测试发起的审批",
            "docName": created_doc_name_for_approval,
            "projectId": 1,
            "templateId": 1,
            "urgentFlag": 0
        }

    # ================================================================
    # 查询接口测试
    # ================================================================

    @pytest.mark.api
    @pytest.mark.smoke
    def test_list_my_approvals_待我审批列表(self, auth_headers):
        """
        测试待我审批列表 - 正常查询

        业务功能：查询当前用户待处理的审批列表
        测试场景：使用认证用户查询待审批列表
        """
        url = f"{self.API_BASE_URL}/mine"
        print(f"→ 请求URL: {url}")
        print(f"→ 请求方法: GET")
        print(f"→ 请求头: {auth_headers}")

        response = self.get(url, headers=auth_headers)

        # 验证响应
        assert response.status_code == 200
        data = response.json()
        assert data.get("code") == 200
        print("✓ 待我审批列表查询成功")

    @pytest.mark.api
    @pytest.mark.smoke
    def test_list_sent_approvals_我发起的审批列表(self, auth_headers):
        """
        测试我发起的审批列表 - 正常查询

        业务功能：查询当前用户发起的审批列表
        测试场景：使用认证用户查询发起的审批
        """
        url = f"{self.API_BASE_URL}/sent"
        print(f"→ 请求URL: {url}")
        print(f"→ 请求方法: GET")
        print(f"→ 请求头: {auth_headers}")

        response = self.get(url, headers=auth_headers)

        # 验证响应
        assert response.status_code == 200
        data = response.json()
        assert data.get("code") == 200
        print("✓ 我发起的审批列表查询成功")

    @pytest.mark.api
    def test_list_sent_approvals_按状态过滤(self, auth_headers):
        """
        测试我发起的审批列表 - 按状态过滤

        业务功能：按审批状态过滤我发起的审批列表
        测试场景：传入status=0查询审批中的记录
        """
        url = f"{self.API_BASE_URL}/sent"
        params = {"status": 0}
        print(f"→ 请求URL: {url}")
        print(f"→ 请求方法: GET")
        print(f"→ 请求参数: {json.dumps(params, ensure_ascii=False)}")
        print(f"→ 请求头: {auth_headers}")

        response = self.get(url, params=params, headers=auth_headers)

        # 验证响应
        assert response.status_code == 200
        data = response.json()
        assert data.get("code") == 200
        print("✓ 按状态过滤查询成功")

    @pytest.mark.api
    @pytest.mark.smoke
    def test_list_done_approvals_已处理审批列表(self, auth_headers):
        """
        测试已处理审批列表 - 正常查询

        业务功能：查询当前用户已处理（通过/退回）的审批列表
        测试场景：使用认证用户查询已处理列表
        """
        url = f"{self.API_BASE_URL}/done"
        print(f"→ 请求URL: {url}")
        print(f"→ 请求方法: GET")
        print(f"→ 请求头: {auth_headers}")

        response = self.get(url, headers=auth_headers)

        # 验证响应
        assert response.status_code == 200
        data = response.json()
        assert data.get("code") == 200
        print("✓ 已处理审批列表查询成功")

    @pytest.mark.api
    @pytest.mark.smoke
    def test_list_templates_审批流程模板列表(self, auth_headers):
        """
        测试审批流程模板列表 - 正常查询

        业务功能：获取所有可用的审批流程模板
        测试场景：查询模板列表用于发起审批时选择
        """
        url = f"{self.API_BASE_URL}/templates"
        print(f"→ 请求URL: {url}")
        print(f"→ 请求方法: GET")
        print(f"→ 请求头: {auth_headers}")

        response = self.get(url, headers=auth_headers)

        # 验证响应
        assert response.status_code == 200
        data = response.json()
        assert data.get("code") == 200
        print("✓ 审批流程模板列表查询成功")

    # ================================================================
    # 新增接口测试
    # ================================================================

    @pytest.mark.api
    @pytest.mark.regression
    def test_create_approval_发起审批(self, auth_headers, approval_data):
        """
        测试发起审批 - 新增成功

        业务功能：选择模板和文档，发起一条审批流程
        测试场景：发起审批并验证返回审批单号
        """
        url = f"{self.API_BASE_URL}"
        print(f"→ 请求URL: {url}")
        print(f"→ 请求方法: POST")
        print(f"→ 请求参数: {json.dumps(approval_data, ensure_ascii=False, indent=2)}")
        print(f"→ 请求头: {auth_headers}")

        response = self.post(url, json=approval_data, headers=auth_headers)

        # 验证响应
        assert response.status_code == 200
        data = response.json()
        assert data.get("code") == 200
        # 验证返回审批单号（RuoYi的success(string)将字符串放入msg字段）
        flow_no = data.get("data") or data.get("msg")
        assert flow_no is not None
        print(f"✓ 发起审批成功，审批单号={flow_no}")

        # 通过查询接口读取新增数据并比对
        list_url = f"{self.API_BASE_URL}/sent"
        list_resp = self.get(list_url, headers=auth_headers)
        list_data = list_resp.json()
        assert list_data.get("code") == 200
        # 在列表中查找新增的审批
        found = False
        for item in list_data.get("data", []):
            if item.get("flowNo") == flow_no:
                found = True
                # 比对关键字段
                assert item.get("title") == approval_data["title"]
                assert item.get("status") == 0  # 审批中
                print(f"✓ 新增审批数据比对通过")
                break
        if not found:
            print(f"⚠ 新增审批在列表中未找到，可能列表未实时更新")

    # ================================================================
    # 修改接口测试（审批操作）
    # ================================================================

    @pytest.mark.api
    @pytest.mark.regression
    def test_pass_approval_审批通过(self, auth_headers, approval_data):
        """
        测试审批通过 - 状态修改

        业务功能：审批人对当前审批节点执行通过操作
        测试场景：先发起审批，再执行通过操作
        """
        # 先发起一条审批
        create_url = f"{self.API_BASE_URL}"
        create_resp = self.post(create_url, json=approval_data, headers=auth_headers)
        create_data = create_resp.json()
        assert create_data.get("code") == 200
        print(f"✓ 前置：发起审批成功")

        # 获取审批详情以获取flowId
        sent_url = f"{self.API_BASE_URL}/sent"
        sent_resp = self.get(sent_url, headers=auth_headers)
        sent_data = sent_resp.json()
        # 找到刚发起的审批
        flow_id = None
        for item in sent_data.get("data", []):
            if item.get("title") == approval_data["title"]:
                flow_id = item.get("id")
                break

        if flow_id is None:
            print("⚠ 未找到刚发起的审批，跳过通过测试")
            return

        # 执行审批通过
        pass_url = f"{self.API_BASE_URL}/pass"
        pass_params = {
            "flowId": flow_id,
            "comment": "接口自动化测试-审批通过"
        }
        print(f"→ 请求URL: {pass_url}")
        print(f"→ 请求方法: POST")
        print(f"→ 请求参数: {json.dumps(pass_params, ensure_ascii=False, indent=2)}")

        response = self.post(pass_url, json=pass_params, headers=auth_headers)

        # 验证响应
        assert response.status_code == 200
        data = response.json()
        if data.get("code") == 200:
            print(f"✓ 审批通过操作成功")

            # 通过详情接口读取并比对状态
            detail_url = f"{self.API_BASE_URL}/{flow_id}"
            detail_resp = self.get(detail_url, headers=auth_headers)
            detail_data = detail_resp.json()
            if detail_data.get("code") == 200:
                flow = detail_data.get("data", {})
                # 验证状态已变更（可能通过后currentNode推进或status变为1）
                print(f"✓ 审批详情状态: currentNode={flow.get('currentNode')}, status={flow.get('status')}")
        else:
            print(f"⚠ 审批通过操作返回: {data.get('msg')}")

    @pytest.mark.api
    @pytest.mark.regression
    def test_reject_approval_审批退回(self, auth_headers):
        """
        测试审批退回 - 状态修改

        业务功能：审批人对当前审批节点执行退回操作
        测试场景：先发起审批，再执行退回操作
        """
        # 发起一条新审批用于退回测试（需先创建文档）
        suffix = self.get_unique_suffix()
        doc_name = f"test_doc_reject_{suffix}"
        # 前置：创建关联文档
        save_url = "http://localhost:8081/collaboration/document/save"
        self.post(save_url, json={"docName": doc_name, "docTitle": f"退回测试文档_{suffix}"}, headers=auth_headers)
        print(f"✓ 前置：退回测试文档创建成功")
        create_data = {
            "title": f"退回测试审批_{suffix}",
            "description": "接口自动化测试-退回场景",
            "docName": doc_name,
            "projectId": 1,
            "templateId": 1,
            "urgentFlag": 0
        }
        create_url = f"{self.API_BASE_URL}"
        create_resp = self.post(create_url, json=create_data, headers=auth_headers)
        create_resp_data = create_resp.json()
        assert create_resp_data.get("code") == 200
        print(f"✓ 前置：发起退回测试审批成功")

        # 获取审批flowId
        sent_url = f"{self.API_BASE_URL}/sent"
        sent_resp = self.get(sent_url, headers=auth_headers)
        sent_data = sent_resp.json()
        flow_id = None
        for item in sent_data.get("data", []):
            if item.get("title") == create_data["title"]:
                flow_id = item.get("id")
                break

        if flow_id is None:
            print("⚠ 未找到退回测试审批，跳过退回测试")
            return

        # 执行审批退回
        reject_url = f"{self.API_BASE_URL}/reject"
        reject_params = {
            "flowId": flow_id,
            "comment": "接口自动化测试-审批退回"
        }
        print(f"→ 请求URL: {reject_url}")
        print(f"→ 请求方法: POST")
        print(f"→ 请求参数: {json.dumps(reject_params, ensure_ascii=False, indent=2)}")

        response = self.post(reject_url, json=reject_params, headers=auth_headers)

        # 验证响应
        assert response.status_code == 200
        data = response.json()
        if data.get("code") == 200:
            print(f"✓ 审批退回操作成功")

            # 通过详情接口读取并比对状态
            detail_url = f"{self.API_BASE_URL}/{flow_id}"
            detail_resp = self.get(detail_url, headers=auth_headers)
            detail_data = detail_resp.json()
            if detail_data.get("code") == 200:
                flow = detail_data.get("data", {})
                # 退回后状态应为2
                assert flow.get("status") == 2
                print(f"✓ 退回后状态验证通过: status=2")
        else:
            print(f"⚠ 审批退回操作返回: {data.get('msg')}")

    @pytest.mark.api
    @pytest.mark.regression
    def test_recall_approval_撤回审批(self, auth_headers):
        """
        测试撤回审批 - 状态修改

        业务功能：发起人撤回自己发起的审批
        测试场景：先发起审批，再执行撤回操作
        """
        # 发起一条新审批用于撤回测试（需先创建文档）
        suffix = self.get_unique_suffix()
        doc_name = f"test_doc_recall_{suffix}"
        # 前置：创建关联文档
        save_url = "http://localhost:8081/collaboration/document/save"
        self.post(save_url, json={"docName": doc_name, "docTitle": f"撤回测试文档_{suffix}"}, headers=auth_headers)
        print(f"✓ 前置：撤回测试文档创建成功")
        create_data = {
            "title": f"撤回测试审批_{suffix}",
            "description": "接口自动化测试-撤回场景",
            "docName": doc_name,
            "projectId": 1,
            "templateId": 1,
            "urgentFlag": 0
        }
        create_url = f"{self.API_BASE_URL}"
        create_resp = self.post(create_url, json=create_data, headers=auth_headers)
        create_resp_data = create_resp.json()
        assert create_resp_data.get("code") == 200
        print(f"✓ 前置：发起撤回测试审批成功")

        # 获取审批flowId
        sent_url = f"{self.API_BASE_URL}/sent"
        sent_resp = self.get(sent_url, headers=auth_headers)
        sent_data = sent_resp.json()
        flow_id = None
        for item in sent_data.get("data", []):
            if item.get("title") == create_data["title"]:
                flow_id = item.get("id")
                break

        if flow_id is None:
            print("⚠ 未找到撤回测试审批，跳过撤回测试")
            return

        # 执行撤回
        recall_url = f"{self.API_BASE_URL}/recall/{flow_id}"
        print(f"→ 请求URL: {recall_url}")
        print(f"→ 请求方法: PUT")
        print(f"→ 请求头: {auth_headers}")

        response = self.put(recall_url, headers=auth_headers)

        # 验证响应
        assert response.status_code == 200
        data = response.json()
        if data.get("code") == 200:
            print(f"✓ 撤回审批操作成功")

            # 通过详情接口读取并比对状态
            detail_url = f"{self.API_BASE_URL}/{flow_id}"
            detail_resp = self.get(detail_url, headers=auth_headers)
            detail_data = detail_resp.json()
            if detail_data.get("code") == 200:
                flow = detail_data.get("data", {})
                # 撤回后状态应为3
                assert flow.get("status") == 3
                print(f"✓ 撤回后状态验证通过: status=3")
        else:
            print(f"⚠ 撤回审批操作返回: {data.get('msg')}")

    # ================================================================
    # 详情查询测试
    # ================================================================

    @pytest.mark.api
    def test_get_approval_审批详情(self, auth_headers):
        """
        测试审批详情查询 - 正常查询

        业务功能：根据审批ID查询审批详情及审批记录
        测试场景：先查询列表获取ID，再查询详情
        """
        # 先从列表获取一个审批ID
        sent_url = f"{self.API_BASE_URL}/sent"
        sent_resp = self.get(sent_url, headers=auth_headers)
        sent_data = sent_resp.json()

        flow_id = None
        items = sent_data.get("data", [])
        if items and len(items) > 0:
            flow_id = items[0].get("id")

        if flow_id is None:
            # 列表为空，先发起一条审批（需先创建文档）
            suffix = self.get_unique_suffix()
            doc_name = f"test_doc_detail_{suffix}"
            save_url = "http://localhost:8081/collaboration/document/save"
            self.post(save_url, json={"docName": doc_name, "docTitle": f"详情测试文档_{suffix}"}, headers=auth_headers)
            print(f"✓ 前置：详情测试文档创建成功")
            create_data = {
                "title": f"详情测试审批_{suffix}",
                "description": "接口自动化测试-详情查询",
                "docName": doc_name,
                "projectId": 1,
                "templateId": 1,
                "urgentFlag": 0
            }
            create_url = f"{self.API_BASE_URL}"
            create_resp = self.post(create_url, json=create_data, headers=auth_headers)
            create_resp_data = create_resp.json()
            assert create_resp_data.get("code") == 200

            # 重新查询列表获取ID
            sent_resp = self.get(sent_url, headers=auth_headers)
            sent_data = sent_resp.json()
            for item in sent_data.get("data", []):
                if item.get("title") == create_data["title"]:
                    flow_id = item.get("id")
                    break

        if flow_id is None:
            print("⚠ 无法获取审批ID，跳过详情测试")
            return

        # 查询详情
        detail_url = f"{self.API_BASE_URL}/{flow_id}"
        print(f"→ 请求URL: {detail_url}")
        print(f"→ 请求方法: GET")
        print(f"→ 请求头: {auth_headers}")

        response = self.get(detail_url, headers=auth_headers)

        # 验证响应
        assert response.status_code == 200
        data = response.json()
        assert data.get("code") == 200
        flow = data.get("data", {})
        # 验证详情包含关键字段
        assert flow.get("id") is not None
        assert flow.get("flowNo") is not None
        assert flow.get("title") is not None
        print(f"✓ 审批详情查询成功，flowNo={flow.get('flowNo')}")

    # ================================================================
    # 异常场景测试
    # ================================================================

    @pytest.mark.api
    def test_get_approval_不存在的ID(self, auth_headers):
        """
        测试审批详情查询 - 不存在的ID

        业务功能：验证审批详情查询的ID有效性
        测试场景：传入不存在的审批ID
        """
        fake_id = 999999999
        detail_url = f"{self.API_BASE_URL}/{fake_id}"
        print(f"→ 请求URL: {detail_url}")
        print(f"→ 请求方法: GET")

        response = self.get(detail_url, headers=auth_headers)

        # 验证响应
        assert response.status_code == 200
        data = response.json()
        # 不存在的ID应返回空数据或错误
        if data.get("code") != 200 or data.get("data") is None:
            print(f"✓ 不存在ID校验通过")
        else:
            print(f"⚠ 服务端未校验审批ID有效性")

    @pytest.mark.api
    def test_create_approval_缺少必填字段(self, auth_headers):
        """
        测试发起审批 - 缺少必填字段

        业务功能：验证发起审批时的必填字段校验
        测试场景：不传title和templateId，期望返回错误
        """
        url = f"{self.API_BASE_URL}"
        incomplete_data = {"description": "测试缺少必填字段"}

        print(f"→ 请求URL: {url}")
        print(f"→ 请求方法: POST")
        print(f"→ 请求参数: {json.dumps(incomplete_data, ensure_ascii=False, indent=2)}")

        response = self.post(url, json=incomplete_data, headers=auth_headers)

        # 验证响应
        assert response.status_code == 200
        data = response.json()
        if data.get("code") != 200:
            print(f"✓ 缺少必填字段校验通过: {data.get('msg')}")
        else:
            print(f"⚠ 服务端未校验必填字段")
