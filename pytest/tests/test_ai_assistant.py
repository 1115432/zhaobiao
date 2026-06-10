"""
AI 智能助手模块接口集成测试

测试覆盖范围：
1. 招标文件解析 (parse) - 增删改查 + 状态变更
2. 投标文件生成 (generate) - 增删改查 + 状态变更 + 审核
3. 文件智能检查 (check) - 增删改查 + 状态变更
4. 偏离表 (deviation) - 增删改查 + 批量新增
5. 合规审查 (compliance) - 增删改查 + 批量新增
6. 风险预警 (risk) - 增删改查 + 条件查询 + 处理

路由前缀：/ai-assistant
"""

from __future__ import annotations

import json

import pytest

from test_utils import (
    api_delete,
    api_get,
    api_post,
    api_put,
    assert_code_ok,
    find_row_by_field,
    unique_suffix,
)

# 模块基础路径
API_PREFIX = "/ai-assistant"


@pytest.mark.api
class TestAiAssistant:
    """AI 智能助手六大子模块 CRUD 接口测试类。"""

    # 类级缓存：跨用例共享创建的记录 ID，避免重复创建
    _parse_id: str | None = None
    _generate_id: str | None = None
    _check_id: str | None = None
    _deviation_id: str | None = None
    _compliance_id: str | None = None
    _risk_id: str | None = None
    _suffix: str | None = None

    @classmethod
    def _get_suffix(cls) -> str:
        """获取本次测试运行的唯一后缀。"""
        if cls._suffix is None:
            cls._suffix = unique_suffix()
        return cls._suffix

    # ============================================================
    # 一、招标文件解析模块
    # ============================================================

    def test_01_parse_add(self, ruoyi_client):
        """
        新增解析结果

        业务功能：创建招标文件解析记录
        测试场景：POST /parse 后通过列表回读并逐字段 assert 比对
        """
        suffix = self._get_suffix()
        project_id = 100000 + int(suffix)
        add_data = {
            "projectId": project_id,
            "fileUrl": f"/files/bid/parse_{suffix}.pdf",
            "fileName": f"测试招标文件_{suffix}.pdf",
            "parseStatus": "parsing",
            "projectSummary": f"测试项目概况_{suffix}",
            "qualificationReq": json.dumps({"资质等级": "一级"}, ensure_ascii=False),
            "scoringCriteria": json.dumps({"技术分": 40}, ensure_ascii=False),
            "isValid": 1,
        }
        payload = api_post(ruoyi_client, f"{API_PREFIX}/parse", add_data)
        assert_code_ok(payload, "新增解析结果")

        # 通过唯一 fileName 定位新增记录
        record = find_row_by_field(ruoyi_client, f"{API_PREFIX}/parse/list", "fileName", add_data["fileName"])
        assert record.get("projectId") == add_data["projectId"], "projectId 不匹配"
        assert record.get("parseStatus") == add_data["parseStatus"], "parseStatus 不匹配"
        assert record.get("projectSummary") == add_data["projectSummary"], "projectSummary 不匹配"
        assert record.get("fileUrl") == add_data["fileUrl"], "fileUrl 不匹配"
        assert record.get("isValid") == add_data["isValid"], "isValid 不匹配"

        self.__class__._parse_id = str(record["id"])
        self.__class__._parse_project_id = project_id
        print("✓ 新增解析结果校验通过")

    def test_02_parse_query_detail(self, ruoyi_client):
        """查询解析结果详情，验证 ID 与关键字段。"""
        parse_id = self.__class__._parse_id
        if not parse_id:
            pytest.skip("无解析记录 ID")

        payload = api_get(ruoyi_client, f"{API_PREFIX}/parse/{parse_id}")
        assert_code_ok(payload, "查询解析详情")
        result = payload.get("data")
        assert result is not None, "详情数据为空"
        assert str(result.get("id")) == parse_id, "详情 ID 不匹配"
        assert result.get("fileName"), "fileName 不应为空"
        print("✓ 解析详情查询通过")

    def test_03_parse_update(self, ruoyi_client):
        """
        更新解析结果

        测试场景：PUT /parse 后通过详情接口回读并 assert 比对
        """
        parse_id = self.__class__._parse_id
        if not parse_id:
            pytest.skip("无解析记录 ID")

        suffix = self._get_suffix()
        update_data = {
            "id": int(parse_id),
            "projectSummary": f"更新后概况_{suffix}",
            "parseStatus": "parsed",
            "commercialTerms": json.dumps({"付款": "月付"}, ensure_ascii=False),
        }
        payload = api_put(ruoyi_client, f"{API_PREFIX}/parse", update_data)
        assert_code_ok(payload, "更新解析结果")

        detail = api_get(ruoyi_client, f"{API_PREFIX}/parse/{parse_id}").get("data")
        assert detail.get("projectSummary") == update_data["projectSummary"], "projectSummary 未更新"
        assert detail.get("parseStatus") == update_data["parseStatus"], "parseStatus 未更新"
        assert detail.get("commercialTerms") == update_data["commercialTerms"], "commercialTerms 未更新"
        print("✓ 解析更新校验通过")

    def test_04_parse_update_status(self, ruoyi_client):
        """更新解析状态为 failed 并回读确认。"""
        parse_id = self.__class__._parse_id
        if not parse_id:
            pytest.skip("无解析记录 ID")

        payload = api_put(
            ruoyi_client,
            f"{API_PREFIX}/parse/{parse_id}/status",
            body=None,
            params={"parseStatus": "failed"},
        )
        assert_code_ok(payload, "更新解析状态")

        detail = api_get(ruoyi_client, f"{API_PREFIX}/parse/{parse_id}").get("data")
        assert detail.get("parseStatus") == "failed", "parseStatus 状态未变更"
        print("✓ 解析状态更新通过")

    def test_05_parse_list(self, ruoyi_client):
        """查询解析列表，确认 total 与 rows 非空。"""
        payload = api_get(ruoyi_client, f"{API_PREFIX}/parse/list", params={"pageNum": 1, "pageSize": 10})
        assert_code_ok(payload, "解析列表查询")
        assert payload.get("total", 0) >= 1, "total 应 >= 1"
        assert len(payload.get("rows", [])) >= 1, "rows 不应为空"
        print("✓ 解析列表查询通过")

    def test_06_parse_delete(self, ruoyi_client):
        """逻辑删除解析记录并确认不可查询。"""
        parse_id = self.__class__._parse_id
        if not parse_id:
            pytest.skip("无解析记录 ID")

        payload = api_delete(ruoyi_client, f"{API_PREFIX}/parse/{parse_id}")
        assert_code_ok(payload, "删除解析结果")

        detail_payload = api_get(ruoyi_client, f"{API_PREFIX}/parse/{parse_id}")
        result = detail_payload.get("data")
        assert result is None or detail_payload.get("code") != 200, "删除后仍能查到数据"
        self.__class__._parse_id = None
        print("✓ 解析删除通过")

    # ============================================================
    # 二、投标文件生成模块
    # ============================================================

    def test_07_generate_add(self, ruoyi_client):
        """新增生成任务并逐字段比对。"""
        suffix = self._get_suffix()
        project_id = 200000 + int(suffix)
        add_data = {
            "projectId": project_id,
            "docType": "technical",
            "templateId": 1,
            "generateStatus": "draft",
            "generatedContent": f"生成内容_{suffix}",
            "reviewStatus": "pending",
            "isValid": 1,
        }
        payload = api_post(ruoyi_client, f"{API_PREFIX}/generate", add_data)
        assert_code_ok(payload, "新增生成任务")

        record = find_row_by_field(
            ruoyi_client,
            f"{API_PREFIX}/generate/list",
            "generatedContent",
            add_data["generatedContent"],
        )
        assert record.get("projectId") == add_data["projectId"], "projectId 不匹配"
        assert record.get("docType") == add_data["docType"], "docType 不匹配"
        assert record.get("generateStatus") == add_data["generateStatus"], "generateStatus 不匹配"
        assert record.get("reviewStatus") == add_data["reviewStatus"], "reviewStatus 不匹配"

        self.__class__._generate_id = str(record["id"])
        print("✓ 新增生成任务校验通过")

    def test_08_generate_query_detail(self, ruoyi_client):
        """查询生成任务详情。"""
        generate_id = self.__class__._generate_id
        if not generate_id:
            pytest.skip("无生成任务 ID")

        payload = api_get(ruoyi_client, f"{API_PREFIX}/generate/{generate_id}")
        assert_code_ok(payload, "查询生成详情")
        assert str(payload["data"]["id"]) == generate_id
        print("✓ 生成详情查询通过")

    def test_09_generate_update(self, ruoyi_client):
        """更新生成任务并回读比对。"""
        generate_id = self.__class__._generate_id
        if not generate_id:
            pytest.skip("无生成任务 ID")

        suffix = self._get_suffix()
        update_data = {
            "id": int(generate_id),
            "docType": "business",
            "generatedContent": f"更新内容_{suffix}",
            "generateStatus": "completed",
        }
        assert_code_ok(api_put(ruoyi_client, f"{API_PREFIX}/generate", update_data), "更新生成任务")

        detail = api_get(ruoyi_client, f"{API_PREFIX}/generate/{generate_id}").get("data")
        assert detail.get("docType") == update_data["docType"]
        assert detail.get("generatedContent") == update_data["generatedContent"]
        assert detail.get("generateStatus") == update_data["generateStatus"]
        print("✓ 生成任务更新通过")

    def test_10_generate_update_status(self, ruoyi_client):
        """更新生成状态为 generating。"""
        generate_id = self.__class__._generate_id
        if not generate_id:
            pytest.skip("无生成任务 ID")

        assert_code_ok(
            api_put(
                ruoyi_client,
                f"{API_PREFIX}/generate/{generate_id}/status",
                body=None,
                params={"generateStatus": "generating"},
            ),
            "更新生成状态",
        )
        detail = api_get(ruoyi_client, f"{API_PREFIX}/generate/{generate_id}").get("data")
        assert detail.get("generateStatus") == "generating"
        print("✓ 生成状态更新通过")

    def test_11_generate_review(self, ruoyi_client):
        """审核生成任务为 approved。"""
        generate_id = self.__class__._generate_id
        if not generate_id:
            pytest.skip("无生成任务 ID")

        # 先置为 completed 再审核
        api_put(
            ruoyi_client,
            f"{API_PREFIX}/generate/{generate_id}/status",
            body=None,
            params={"generateStatus": "completed"},
        )
        assert_code_ok(
            api_put(
                ruoyi_client,
                f"{API_PREFIX}/generate/{generate_id}/review",
                body=None,
                params={"reviewStatus": "approved", "reviewComment": "测试审核通过"},
            ),
            "审核生成任务",
        )
        detail = api_get(ruoyi_client, f"{API_PREFIX}/generate/{generate_id}").get("data")
        assert detail.get("reviewStatus") == "approved"
        print("✓ 生成审核通过")

    def test_12_generate_list(self, ruoyi_client):
        """查询生成任务列表。"""
        payload = api_get(ruoyi_client, f"{API_PREFIX}/generate/list", params={"pageNum": 1, "pageSize": 10})
        assert_code_ok(payload, "生成列表查询")
        assert payload.get("total", 0) >= 1
        print("✓ 生成列表查询通过")

    def test_13_generate_delete(self, ruoyi_client):
        """删除生成任务。"""
        generate_id = self.__class__._generate_id
        if not generate_id:
            pytest.skip("无生成任务 ID")

        assert_code_ok(api_delete(ruoyi_client, f"{API_PREFIX}/generate/{generate_id}"), "删除生成任务")
        detail_payload = api_get(ruoyi_client, f"{API_PREFIX}/generate/{generate_id}")
        assert detail_payload.get("data") is None or detail_payload.get("code") != 200
        self.__class__._generate_id = None
        print("✓ 生成删除通过")

    # ============================================================
    # 三、文件智能检查模块
    # ============================================================

    def test_14_check_add(self, ruoyi_client):
        """新增检查报告并逐字段比对。"""
        suffix = self._get_suffix()
        project_id = 300000 + int(suffix)
        add_data = {
            "projectId": project_id,
            "parseResultId": 1,
            "bidFileUrl": f"/files/bid/check_{suffix}.docx",
            "checkStatus": "checking",
            "totalItems": 50,
            "compliantItems": 40,
            "nonCompliantItems": 5,
            "partialItems": 5,
            "totalScore": 82,
            "highIssueCount": 3,
            "mediumIssueCount": 5,
            "lowIssueCount": 2,
            "checkDetail": json.dumps({"完整性": "通过"}, ensure_ascii=False),
            "suggestions": f"整改建议_{suffix}",
            "isValid": 1,
        }
        assert_code_ok(api_post(ruoyi_client, f"{API_PREFIX}/check", add_data), "新增检查报告")

        record = find_row_by_field(ruoyi_client, f"{API_PREFIX}/check/list", "suggestions", add_data["suggestions"])
        assert record.get("projectId") == add_data["projectId"]
        assert record.get("checkStatus") == add_data["checkStatus"]
        assert record.get("totalItems") == add_data["totalItems"]
        assert record.get("totalScore") == add_data["totalScore"]
        assert record.get("highIssueCount") == add_data["highIssueCount"]

        self.__class__._check_id = str(record["id"])
        print("✓ 新增检查报告校验通过")

    def test_15_check_query_detail(self, ruoyi_client):
        """查询检查报告详情。"""
        check_id = self.__class__._check_id
        if not check_id:
            pytest.skip("无检查报告 ID")

        payload = api_get(ruoyi_client, f"{API_PREFIX}/check/{check_id}")
        assert_code_ok(payload, "查询检查详情")
        assert str(payload["data"]["id"]) == check_id
        print("✓ 检查详情查询通过")

    def test_16_check_update(self, ruoyi_client):
        """更新检查报告并回读比对。"""
        check_id = self.__class__._check_id
        if not check_id:
            pytest.skip("无检查报告 ID")

        suffix = self._get_suffix()
        update_data = {
            "id": int(check_id),
            "checkStatus": "compliant",
            "totalItems": 55,
            "compliantItems": 50,
            "nonCompliantItems": 2,
            "partialItems": 3,
            "totalScore": 90,
            "suggestions": f"更新建议_{suffix}",
        }
        assert_code_ok(api_put(ruoyi_client, f"{API_PREFIX}/check", update_data), "更新检查报告")

        detail = api_get(ruoyi_client, f"{API_PREFIX}/check/{check_id}").get("data")
        assert detail.get("checkStatus") == update_data["checkStatus"]
        assert detail.get("totalItems") == update_data["totalItems"]
        assert detail.get("totalScore") == update_data["totalScore"]
        assert detail.get("suggestions") == update_data["suggestions"]
        print("✓ 检查报告更新通过")

    def test_17_check_update_status(self, ruoyi_client):
        """更新检查状态为 non_compliant。"""
        check_id = self.__class__._check_id
        if not check_id:
            pytest.skip("无检查报告 ID")

        assert_code_ok(
            api_put(
                ruoyi_client,
                f"{API_PREFIX}/check/{check_id}/status",
                body=None,
                params={"checkStatus": "non_compliant"},
            ),
            "更新检查状态",
        )
        detail = api_get(ruoyi_client, f"{API_PREFIX}/check/{check_id}").get("data")
        assert detail.get("checkStatus") == "non_compliant"
        print("✓ 检查状态更新通过")

    def test_18_check_list(self, ruoyi_client):
        """查询检查报告列表。"""
        payload = api_get(ruoyi_client, f"{API_PREFIX}/check/list", params={"pageNum": 1, "pageSize": 10})
        assert_code_ok(payload, "检查列表查询")
        assert payload.get("total", 0) >= 1
        print("✓ 检查列表查询通过")

    def test_19_check_delete(self, ruoyi_client):
        """删除检查报告。"""
        check_id = self.__class__._check_id
        if not check_id:
            pytest.skip("无检查报告 ID")

        assert_code_ok(api_delete(ruoyi_client, f"{API_PREFIX}/check/{check_id}"), "删除检查报告")
        self.__class__._check_id = None
        print("✓ 检查删除通过")

    # ============================================================
    # 四、偏离表模块
    # ============================================================

    def test_20_deviation_add(self, ruoyi_client):
        """新增偏离项并逐字段比对。"""
        suffix = self._get_suffix()
        project_id = 400000 + int(suffix)
        add_data = {
            "projectId": project_id,
            "parseResultId": 1,
            "requirement": f"招标要求_{suffix}",
            "response": f"投标响应_{suffix}",
            "deviationType": "完全响应",
            "sourceChapter": "第三章",
            "remark": "测试备注",
            "isValid": 1,
        }
        assert_code_ok(api_post(ruoyi_client, f"{API_PREFIX}/deviation", add_data), "新增偏离项")

        record = find_row_by_field(ruoyi_client, f"{API_PREFIX}/deviation/list", "requirement", add_data["requirement"])
        assert record.get("response") == add_data["response"]
        assert record.get("deviationType") == add_data["deviationType"]
        assert record.get("sourceChapter") == add_data["sourceChapter"]

        self.__class__._deviation_id = str(record["id"])
        self.__class__._deviation_project_id = project_id
        print("✓ 新增偏离项校验通过")

    def test_21_deviation_batch_add(self, ruoyi_client):
        """批量新增偏离项。"""
        suffix = self._get_suffix()
        project_id = 400100 + int(suffix)
        batch_data = [
            {
                "projectId": project_id,
                "requirement": f"批量要求1_{suffix}",
                "response": f"批量响应1_{suffix}",
                "deviationType": "正偏离",
                "isValid": 1,
            },
            {
                "projectId": project_id,
                "requirement": f"批量要求2_{suffix}",
                "response": f"批量响应2_{suffix}",
                "deviationType": "负偏离",
                "isValid": 1,
            },
        ]
        assert_code_ok(api_post(ruoyi_client, f"{API_PREFIX}/deviation/batch", batch_data), "批量新增偏离项")

        payload = api_get(ruoyi_client, f"{API_PREFIX}/deviation/list", params={"pageNum": 1, "pageSize": 50})
        rows = [r for r in payload.get("rows", []) if r.get("projectId") == project_id]
        assert len(rows) >= 2, f"批量新增后记录不足: {len(rows)}"
        print("✓ 批量新增偏离项通过")

    def test_22_deviation_query_detail(self, ruoyi_client):
        """查询偏离项详情。"""
        deviation_id = self.__class__._deviation_id
        if not deviation_id:
            pytest.skip("无偏离项 ID")

        payload = api_get(ruoyi_client, f"{API_PREFIX}/deviation/{deviation_id}")
        assert_code_ok(payload, "查询偏离详情")
        assert str(payload["data"]["id"]) == deviation_id
        print("✓ 偏离详情查询通过")

    def test_23_deviation_update(self, ruoyi_client):
        """更新偏离项并回读比对。"""
        deviation_id = self.__class__._deviation_id
        if not deviation_id:
            pytest.skip("无偏离项 ID")

        suffix = self._get_suffix()
        update_data = {
            "id": int(deviation_id),
            "deviationType": "负偏离",
            "response": f"更新响应_{suffix}",
            "remark": "更新备注",
        }
        assert_code_ok(api_put(ruoyi_client, f"{API_PREFIX}/deviation", update_data), "更新偏离项")

        detail = api_get(ruoyi_client, f"{API_PREFIX}/deviation/{deviation_id}").get("data")
        assert detail.get("deviationType") == update_data["deviationType"]
        assert detail.get("response") == update_data["response"]
        assert detail.get("remark") == update_data["remark"]
        print("✓ 偏离项更新通过")

    def test_24_deviation_list(self, ruoyi_client):
        """查询偏离项列表。"""
        payload = api_get(ruoyi_client, f"{API_PREFIX}/deviation/list", params={"pageNum": 1, "pageSize": 10})
        assert_code_ok(payload, "偏离列表查询")
        assert payload.get("total", 0) >= 1
        print("✓ 偏离列表查询通过")

    def test_25_deviation_delete(self, ruoyi_client):
        """删除偏离项。"""
        deviation_id = self.__class__._deviation_id
        if not deviation_id:
            pytest.skip("无偏离项 ID")

        assert_code_ok(api_delete(ruoyi_client, f"{API_PREFIX}/deviation/{deviation_id}"), "删除偏离项")
        self.__class__._deviation_id = None
        print("✓ 偏离删除通过")

    # ============================================================
    # 五、合规审查模块
    # ============================================================

    def test_26_compliance_add(self, ruoyi_client):
        """新增合规审查项并逐字段比对。"""
        suffix = self._get_suffix()
        project_id = 500000 + int(suffix)
        add_data = {
            "projectId": project_id,
            "category": "资质合规",
            "itemName": f"审查项_{suffix}",
            "status": "pass",
            "detail": f"审查详情_{suffix}",
            "suggestion": f"建议_{suffix}",
            "isValid": 1,
        }
        assert_code_ok(api_post(ruoyi_client, f"{API_PREFIX}/compliance", add_data), "新增合规项")

        record = find_row_by_field(ruoyi_client, f"{API_PREFIX}/compliance/list", "itemName", add_data["itemName"])
        assert record.get("category") == add_data["category"]
        assert record.get("status") == add_data["status"]
        assert record.get("detail") == add_data["detail"]

        self.__class__._compliance_id = str(record["id"])
        print("✓ 新增合规项校验通过")

    def test_27_compliance_batch_add(self, ruoyi_client):
        """批量新增合规审查项。"""
        suffix = self._get_suffix()
        project_id = 500100 + int(suffix)
        batch_data = [
            {
                "projectId": project_id,
                "category": "文件规范",
                "itemName": f"批量合规1_{suffix}",
                "status": "fail",
                "detail": f"详情1_{suffix}",
                "isValid": 1,
            },
            {
                "projectId": project_id,
                "category": "工期合规",
                "itemName": f"批量合规2_{suffix}",
                "status": "warn",
                "detail": f"详情2_{suffix}",
                "isValid": 1,
            },
        ]
        assert_code_ok(api_post(ruoyi_client, f"{API_PREFIX}/compliance/batch", batch_data), "批量新增合规项")

        payload = api_get(ruoyi_client, f"{API_PREFIX}/compliance/list", params={"pageNum": 1, "pageSize": 50})
        rows = [r for r in payload.get("rows", []) if r.get("projectId") == project_id]
        assert len(rows) >= 2
        print("✓ 批量新增合规项通过")

    def test_28_compliance_query_detail(self, ruoyi_client):
        """查询合规审查项详情。"""
        compliance_id = self.__class__._compliance_id
        if not compliance_id:
            pytest.skip("无合规项 ID")

        payload = api_get(ruoyi_client, f"{API_PREFIX}/compliance/{compliance_id}")
        assert_code_ok(payload, "查询合规详情")
        assert str(payload["data"]["id"]) == compliance_id
        print("✓ 合规详情查询通过")

    def test_29_compliance_update(self, ruoyi_client):
        """更新合规审查项并回读比对。"""
        compliance_id = self.__class__._compliance_id
        if not compliance_id:
            pytest.skip("无合规项 ID")

        suffix = self._get_suffix()
        update_data = {
            "id": int(compliance_id),
            "category": "报价合规",
            "status": "fail",
            "detail": f"更新详情_{suffix}",
            "suggestion": f"更新建议_{suffix}",
        }
        assert_code_ok(api_put(ruoyi_client, f"{API_PREFIX}/compliance", update_data), "更新合规项")

        detail = api_get(ruoyi_client, f"{API_PREFIX}/compliance/{compliance_id}").get("data")
        assert detail.get("category") == update_data["category"]
        assert detail.get("status") == update_data["status"]
        assert detail.get("detail") == update_data["detail"]
        print("✓ 合规项更新通过")

    def test_30_compliance_list(self, ruoyi_client):
        """查询合规审查项列表。"""
        payload = api_get(ruoyi_client, f"{API_PREFIX}/compliance/list", params={"pageNum": 1, "pageSize": 10})
        assert_code_ok(payload, "合规列表查询")
        assert payload.get("total", 0) >= 1
        print("✓ 合规列表查询通过")

    def test_31_compliance_delete(self, ruoyi_client):
        """删除合规审查项。"""
        compliance_id = self.__class__._compliance_id
        if not compliance_id:
            pytest.skip("无合规项 ID")

        assert_code_ok(api_delete(ruoyi_client, f"{API_PREFIX}/compliance/{compliance_id}"), "删除合规项")
        self.__class__._compliance_id = None
        print("✓ 合规删除通过")

    # ============================================================
    # 六、风险预警模块
    # ============================================================

    def test_32_risk_add(self, ruoyi_client):
        """新增风险预警并逐字段比对。"""
        suffix = self._get_suffix()
        project_id = 600000 + int(suffix)
        add_data = {
            "projectId": project_id,
            "riskType": "qualification",
            "riskLevel": "high",
            "riskTitle": f"风险标题_{suffix}",
            "riskDescription": f"风险描述_{suffix}",
            "suggestion": f"应对建议_{suffix}",
            "status": "pending",
            "isValid": 1,
        }
        assert_code_ok(api_post(ruoyi_client, f"{API_PREFIX}/risk", add_data), "新增风险预警")

        record = find_row_by_field(ruoyi_client, f"{API_PREFIX}/risk/list", "riskTitle", add_data["riskTitle"])
        assert record.get("riskType") == add_data["riskType"]
        assert record.get("riskLevel") == add_data["riskLevel"]
        assert record.get("riskDescription") == add_data["riskDescription"]
        assert record.get("status") == add_data["status"]

        self.__class__._risk_id = str(record["id"])
        print("✓ 新增风险预警校验通过")

    def test_33_risk_query_detail(self, ruoyi_client):
        """查询风险预警详情。"""
        risk_id = self.__class__._risk_id
        if not risk_id:
            pytest.skip("无风险 ID")

        payload = api_get(ruoyi_client, f"{API_PREFIX}/risk/{risk_id}")
        assert_code_ok(payload, "查询风险详情")
        assert str(payload["data"]["id"]) == risk_id
        print("✓ 风险详情查询通过")

    def test_34_risk_update(self, ruoyi_client):
        """更新风险预警并回读比对。"""
        risk_id = self.__class__._risk_id
        if not risk_id:
            pytest.skip("无风险 ID")

        suffix = self._get_suffix()
        update_data = {
            "id": int(risk_id),
            "riskType": "price",
            "riskLevel": "medium",
            "riskTitle": f"更新标题_{suffix}",
            "riskDescription": f"更新描述_{suffix}",
            "suggestion": f"更新建议_{suffix}",
        }
        assert_code_ok(api_put(ruoyi_client, f"{API_PREFIX}/risk", update_data), "更新风险预警")

        detail = api_get(ruoyi_client, f"{API_PREFIX}/risk/{risk_id}").get("data")
        assert detail.get("riskType") == update_data["riskType"]
        assert detail.get("riskLevel") == update_data["riskLevel"]
        assert detail.get("riskTitle") == update_data["riskTitle"]
        print("✓ 风险预警更新通过")

    def test_35_risk_handle(self, ruoyi_client):
        """处理风险预警，状态变更为 resolved。"""
        risk_id = self.__class__._risk_id
        if not risk_id:
            pytest.skip("无风险 ID")

        assert_code_ok(
            api_put(
                ruoyi_client,
                f"{API_PREFIX}/risk/{risk_id}/handle",
                body=None,
                params={"status": "resolved"},
            ),
            "处理风险预警",
        )
        detail = api_get(ruoyi_client, f"{API_PREFIX}/risk/{risk_id}").get("data")
        assert detail.get("status") == "resolved"
        print("✓ 风险处理通过")

    def test_36_risk_list(self, ruoyi_client):
        """查询风险预警列表。"""
        payload = api_get(ruoyi_client, f"{API_PREFIX}/risk/list", params={"pageNum": 1, "pageSize": 10})
        assert_code_ok(payload, "风险列表查询")
        assert payload.get("total", 0) >= 1
        print("✓ 风险列表查询通过")

    def test_37_risk_query_with_filter(self, ruoyi_client):
        """按条件查询风险预警列表。"""
        payload = api_get(
            ruoyi_client,
            f"{API_PREFIX}/risk/query",
            params={"riskType": "price", "riskLevel": "medium", "status": "resolved"},
        )
        assert_code_ok(payload, "条件查询风险")
        for row in payload.get("rows", []):
            assert row.get("riskType") == "price"
            assert row.get("riskLevel") == "medium"
            assert row.get("status") == "resolved"
        print("✓ 风险条件查询通过")

    def test_38_risk_delete(self, ruoyi_client):
        """删除风险预警。"""
        risk_id = self.__class__._risk_id
        if not risk_id:
            pytest.skip("无风险 ID")

        assert_code_ok(api_delete(ruoyi_client, f"{API_PREFIX}/risk/{risk_id}"), "删除风险预警")
        self.__class__._risk_id = None
        print("✓ 风险删除通过")
