"""
AI智能助手模块接口测试类

测试覆盖范围：
1. 招标文件解析模块 - 增删改查 + 状态变更
2. 投标文件生成模块 - 增删改查 + 状态变更 + 审核
3. 文件智能检查模块 - 增删改查 + 状态变更
4. 偏离表模块 - 增删改查 + 批量新增
5. 合规审查模块 - 增删改查 + 批量新增
6. 风险预警模块 - 增删改查 + 条件查询 + 处理状态变更

路由前缀：/ai-assistant
"""

import pytest
import json
import sys
import os
import time
import random
import requests

# 添加测试基类路径
sys.path.append(os.path.join(os.path.dirname(__file__), '..', '..'))
from base_test import BaseAPITest


class TestAiAssistant(BaseAPITest):
    """
    AI智能助手接口测试类

    路由前缀：/ai-assistant
    测试模块：
    1. 招标文件解析 (parse)
    2. 投标文件生成 (generate)
    3. 文件智能检查 (check)
    4. 偏离表 (deviation)
    5. 合规审查 (compliance)
    6. 风险预警 (risk)
    """

    # 接口基础路径
    API_BASE_URL = "http://localhost:8081/ai-assistant"

    # 使用时间戳生成唯一标识，避免重复运行时数据冲突
    _unique_suffix = None

    @classmethod
    def get_unique_suffix(cls):
        """获取唯一后缀，确保每次运行数据不重复"""
        if cls._unique_suffix is None:
            cls._unique_suffix = str(int(time.time() * 1000))[-6:]
        return cls._unique_suffix

    # ============================================================
    # 招标文件解析模块测试
    # ============================================================

    def test_01_parse_add(self, auth_headers):
        """
        新增解析结果

        验证点：
        1. 接口返回code=200表示新增成功
        2. 通过详情接口读取新增数据，逐字段assert比对
        """
        suffix = self.get_unique_suffix()
        # 构造新增数据，使用唯一后缀避免重复
        add_data = {
            "projectId": 1000 + int(suffix),
            "fileUrl": f"/files/bid/test_parse_{suffix}.pdf",
            "fileName": f"测试招标文件_{suffix}.pdf",
            "parseStatus": "parsing",
            "projectSummary": f"测试项目概况_{suffix}",
            "qualificationReq": json.dumps({"资质等级": "一级"}, ensure_ascii=False),
            "scoringCriteria": json.dumps({"技术分": 40, "商务分": 60}, ensure_ascii=False),
            "technicalParams": json.dumps({"参数1": "值1"}, ensure_ascii=False),
            "commercialTerms": json.dumps({"付款方式": "月付"}, ensure_ascii=False),
            "scheduleReq": json.dumps({"工期": "180天"}, ensure_ascii=False),
            "isValid": 1
        }
        # 发送新增请求
        url = f"{self.API_BASE_URL}/parse"
        resp = self.post(url, json=add_data, headers=auth_headers)
        data = resp.json()
        assert data.get("code") == 200, f"新增解析结果失败: {data.get('msg')}"

        # 获取新增记录ID
        record_id = data.get("data") or data.get("msg")
        # RuoYi toAjax返回影响行数，需要通过列表接口获取新增记录
        list_url = f"{self.API_BASE_URL}/parse/list"
        list_resp = self.get(list_url, params={"projectId": add_data["projectId"]}, headers=auth_headers)
        list_data = list_resp.json()
        rows = list_data.get("rows", [])
        assert len(rows) > 0, "新增后查询列表为空"

        # 取最新一条记录进行字段比对
        record = rows[-1]
        assert record.get("projectId") == add_data["projectId"], f"projectId不匹配: 期望{add_data['projectId']}, 实际{record.get('projectId')}"
        assert record.get("fileName") == add_data["fileName"], f"fileName不匹配: 期望{add_data['fileName']}, 实际{record.get('fileName')}"
        assert record.get("parseStatus") == add_data["parseStatus"], f"parseStatus不匹配: 期望{add_data['parseStatus']}, 实际{record.get('parseStatus')}"
        assert record.get("projectSummary") == add_data["projectSummary"], f"projectSummary不匹配"
        assert record.get("isValid") == add_data["isValid"], f"isValid不匹配"

        # 保存ID供后续测试使用
        self.__class__._parse_id = record.get("id")

    def test_02_parse_query_detail(self, auth_headers):
        """
        查询解析结果详情

        验证点：
        1. 详情接口返回code=200
        2. 返回数据包含完整字段
        """
        parse_id = getattr(self.__class__, '_parse_id', None)
        if not parse_id:
            pytest.skip("无解析结果ID，跳过详情查询测试")

        # 查询详情
        url = f"{self.API_BASE_URL}/parse/{parse_id}"
        resp = self.get(url, headers=auth_headers)
        data = resp.json()
        assert data.get("code") == 200, f"查询解析详情失败: {data.get('msg')}"
        # 验证返回数据不为空
        result = data.get("data")
        assert result is not None, "详情数据为空"
        assert result.get("id") == parse_id, f"详情ID不匹配"

    def test_03_parse_update(self, auth_headers):
        """
        更新解析结果

        验证点：
        1. 接口返回code=200表示更新成功
        2. 通过详情接口读取更新后数据，逐字段assert比对
        """
        parse_id = getattr(self.__class__, '_parse_id', None)
        if not parse_id:
            pytest.skip("无解析结果ID，跳过更新测试")

        suffix = self.get_unique_suffix()
        # 构造更新数据
        update_data = {
            "id": parse_id,
            "projectSummary": f"更新后项目概况_{suffix}",
            "parseStatus": "parsed",
            "qualificationReq": json.dumps({"资质等级": "特级"}, ensure_ascii=False),
            "commercialTerms": json.dumps({"付款方式": "季付"}, ensure_ascii=False)
        }
        # 发送更新请求
        url = f"{self.API_BASE_URL}/parse"
        resp = self.put(url, json=update_data, headers=auth_headers)
        data = resp.json()
        assert data.get("code") == 200, f"更新解析结果失败: {data.get('msg')}"

        # 通过详情接口读取更新后数据进行比对
        detail_url = f"{self.API_BASE_URL}/parse/{parse_id}"
        detail_resp = self.get(detail_url, headers=auth_headers)
        detail_data = detail_resp.json()
        result = detail_data.get("data")
        assert result is not None, "更新后详情数据为空"
        assert result.get("projectSummary") == update_data["projectSummary"], \
            f"更新后projectSummary不匹配: 期望{update_data['projectSummary']}, 实际{result.get('projectSummary')}"
        assert result.get("parseStatus") == update_data["parseStatus"], \
            f"更新后parseStatus不匹配: 期望{update_data['parseStatus']}, 实际{result.get('parseStatus')}"
        assert result.get("qualificationReq") == update_data["qualificationReq"], \
            "更新后qualificationReq不匹配"
        assert result.get("commercialTerms") == update_data["commercialTerms"], \
            "更新后commercialTerms不匹配"

    def test_04_parse_update_status(self, auth_headers):
        """
        更新解析状态

        验证点：
        1. 接口返回code=200表示状态更新成功
        2. 通过详情接口确认状态已变更
        """
        parse_id = getattr(self.__class__, '_parse_id', None)
        if not parse_id:
            pytest.skip("无解析结果ID，跳过状态更新测试")

        # 更新解析状态为failed
        url = f"{self.API_BASE_URL}/parse/{parse_id}/status"
        resp = self.put(url, json=None, headers=auth_headers,
                        data=None)
        # 状态更新接口使用params传参
        resp = requests.put(url, params={"parseStatus": "failed"}, headers=auth_headers)
        data = resp.json()
        assert data.get("code") == 200, f"更新解析状态失败: {data.get('msg')}"

        # 验证状态已变更
        detail_url = f"{self.API_BASE_URL}/parse/{parse_id}"
        detail_resp = self.get(detail_url, headers=auth_headers)
        detail_data = detail_resp.json()
        result = detail_data.get("data")
        assert result.get("parseStatus") == "failed", \
            f"状态未变更: 期望failed, 实际{result.get('parseStatus')}"

    def test_05_parse_list(self, auth_headers):
        """
        按项目查询解析结果列表

        验证点：
        1. 接口返回code=200
        2. 返回rows列表非空
        3. 包含total总数
        """
        parse_id = getattr(self.__class__, '_parse_id', None)
        if not parse_id:
            pytest.skip("无解析结果ID，跳过列表查询测试")

        # 获取projectId用于列表查询
        detail_url = f"{self.API_BASE_URL}/parse/{parse_id}"
        detail_resp = self.get(detail_url, headers=auth_headers)
        detail_data = detail_resp.json()
        project_id = detail_data.get("data", {}).get("projectId")

        # 查询列表
        url = f"{self.API_BASE_URL}/parse/list"
        resp = self.get(url, params={"projectId": project_id}, headers=auth_headers)
        data = resp.json()
        assert data.get("total", 0) >= 1, "列表查询结果为空"
        assert len(data.get("rows", [])) >= 1, "rows列表为空"

    def test_06_parse_delete(self, auth_headers):
        """
        删除解析结果

        验证点：
        1. 接口返回code=200表示删除成功
        2. 删除后详情查询返回空数据或错误
        """
        parse_id = getattr(self.__class__, '_parse_id', None)
        if not parse_id:
            pytest.skip("无解析结果ID，跳过删除测试")

        # 执行删除
        url = f"{self.API_BASE_URL}/parse/{parse_id}"
        resp = self.delete(url, headers=auth_headers)
        data = resp.json()
        assert data.get("code") == 200, f"删除解析结果失败: {data.get('msg')}"

        # 验证删除后查询不到
        detail_url = f"{self.API_BASE_URL}/parse/{parse_id}"
        detail_resp = self.get(detail_url, headers=auth_headers)
        detail_data = detail_resp.json()
        # 逻辑删除后详情应返回空或code非200
        result = detail_data.get("data")
        assert result is None or detail_data.get("code") != 200, "删除后仍能查询到数据"

    # ============================================================
    # 投标文件生成模块测试
    # ============================================================

    def test_07_generate_add(self, auth_headers):
        """
        新增生成任务

        验证点：
        1. 接口返回code=200表示新增成功
        2. 通过列表接口读取新增数据，逐字段assert比对
        """
        suffix = self.get_unique_suffix()
        add_data = {
            "projectId": 2000 + int(suffix),
            "docType": "technical",
            "templateId": 1,
            "generateStatus": "draft",
            "generatedContent": f"测试生成内容_{suffix}",
            "reviewStatus": "pending",
            "isValid": 1
        }
        # 发送新增请求
        url = f"{self.API_BASE_URL}/generate"
        resp = self.post(url, json=add_data, headers=auth_headers)
        data = resp.json()
        assert data.get("code") == 200, f"新增生成任务失败: {data.get('msg')}"

        # 通过列表接口获取新增记录
        list_url = f"{self.API_BASE_URL}/generate/list"
        list_resp = self.get(list_url, params={"projectId": add_data["projectId"]}, headers=auth_headers)
        list_data = list_resp.json()
        rows = list_data.get("rows", [])
        assert len(rows) > 0, "新增后查询列表为空"

        # 逐字段比对
        record = rows[-1]
        assert record.get("projectId") == add_data["projectId"], "projectId不匹配"
        assert record.get("docType") == add_data["docType"], "docType不匹配"
        assert record.get("generateStatus") == add_data["generateStatus"], "generateStatus不匹配"
        assert record.get("reviewStatus") == add_data["reviewStatus"], "reviewStatus不匹配"
        assert record.get("isValid") == add_data["isValid"], "isValid不匹配"

        # 保存ID
        self.__class__._generate_id = record.get("id")

    def test_08_generate_query_detail(self, auth_headers):
        """查询生成任务详情"""
        generate_id = getattr(self.__class__, '_generate_id', None)
        if not generate_id:
            pytest.skip("无生成任务ID，跳过详情查询测试")

        url = f"{self.API_BASE_URL}/generate/{generate_id}"
        resp = self.get(url, headers=auth_headers)
        data = resp.json()
        assert data.get("code") == 200, f"查询生成任务详情失败: {data.get('msg')}"
        result = data.get("data")
        assert result is not None, "详情数据为空"
        assert result.get("id") == generate_id, "详情ID不匹配"

    def test_09_generate_update(self, auth_headers):
        """
        更新生成任务

        验证点：
        1. 接口返回code=200表示更新成功
        2. 通过详情接口读取更新后数据，逐字段assert比对
        """
        generate_id = getattr(self.__class__, '_generate_id', None)
        if not generate_id:
            pytest.skip("无生成任务ID，跳过更新测试")

        suffix = self.get_unique_suffix()
        update_data = {
            "id": generate_id,
            "docType": "business",
            "generatedContent": f"更新后生成内容_{suffix}",
            "generateStatus": "completed"
        }
        url = f"{self.API_BASE_URL}/generate"
        resp = self.put(url, json=update_data, headers=auth_headers)
        data = resp.json()
        assert data.get("code") == 200, f"更新生成任务失败: {data.get('msg')}"

        # 通过详情接口比对更新后数据
        detail_url = f"{self.API_BASE_URL}/generate/{generate_id}"
        detail_resp = self.get(detail_url, headers=auth_headers)
        detail_data = detail_resp.json()
        result = detail_data.get("data")
        assert result is not None, "更新后详情数据为空"
        assert result.get("docType") == update_data["docType"], \
            f"更新后docType不匹配: 期望{update_data['docType']}, 实际{result.get('docType')}"
        assert result.get("generateStatus") == update_data["generateStatus"], \
            f"更新后generateStatus不匹配: 期望{update_data['generateStatus']}, 实际{result.get('generateStatus')}"
        assert result.get("generatedContent") == update_data["generatedContent"], \
            "更新后generatedContent不匹配"

    def test_10_generate_update_status(self, auth_headers):
        """更新生成状态"""
        generate_id = getattr(self.__class__, '_generate_id', None)
        if not generate_id:
            pytest.skip("无生成任务ID，跳过状态更新测试")

        # 更新生成状态
        url = f"{self.API_BASE_URL}/generate/{generate_id}/status"
        resp = requests.put(url, params={"generateStatus": "generating"}, headers=auth_headers)
        data = resp.json()
        assert data.get("code") == 200, f"更新生成状态失败: {data.get('msg')}"

        # 验证状态已变更
        detail_url = f"{self.API_BASE_URL}/generate/{generate_id}"
        detail_resp = self.get(detail_url, headers=auth_headers)
        detail_data = detail_resp.json()
        result = detail_data.get("data")
        assert result.get("generateStatus") == "generating", \
            f"状态未变更: 期望generating, 实际{result.get('generateStatus')}"

    def test_11_generate_review(self, auth_headers):
        """
        审核生成任务

        验证点：
        1. 接口返回code=200表示审核成功
        2. 通过详情接口确认审核状态已变更
        """
        generate_id = getattr(self.__class__, '_generate_id', None)
        if not generate_id:
            pytest.skip("无生成任务ID，跳过审核测试")

        # 先将生成状态改为completed，才能审核
        status_url = f"{self.API_BASE_URL}/generate/{generate_id}/status"
        requests.put(status_url, params={"generateStatus": "completed"}, headers=auth_headers)

        # 执行审核通过
        url = f"{self.API_BASE_URL}/generate/{generate_id}/review"
        resp = requests.put(url, params={
            "reviewStatus": "approved",
            "reviewComment": "测试审核通过"
        }, headers=auth_headers)
        data = resp.json()
        assert data.get("code") == 200, f"审核生成任务失败: {data.get('msg')}"

        # 验证审核状态已变更
        detail_url = f"{self.API_BASE_URL}/generate/{generate_id}"
        detail_resp = self.get(detail_url, headers=auth_headers)
        detail_data = detail_resp.json()
        result = detail_data.get("data")
        assert result.get("reviewStatus") == "approved", \
            f"审核状态未变更: 期望approved, 实际{result.get('reviewStatus')}"

    def test_12_generate_list(self, auth_headers):
        """按项目查询生成任务列表"""
        generate_id = getattr(self.__class__, '_generate_id', None)
        if not generate_id:
            pytest.skip("无生成任务ID，跳过列表查询测试")

        # 获取projectId
        detail_url = f"{self.API_BASE_URL}/generate/{generate_id}"
        detail_resp = self.get(detail_url, headers=auth_headers)
        detail_data = detail_resp.json()
        project_id = detail_data.get("data", {}).get("projectId")

        url = f"{self.API_BASE_URL}/generate/list"
        resp = self.get(url, params={"projectId": project_id}, headers=auth_headers)
        data = resp.json()
        assert data.get("total", 0) >= 1, "列表查询结果为空"
        assert len(data.get("rows", [])) >= 1, "rows列表为空"

    def test_13_generate_delete(self, auth_headers):
        """删除生成任务"""
        generate_id = getattr(self.__class__, '_generate_id', None)
        if not generate_id:
            pytest.skip("无生成任务ID，跳过删除测试")

        url = f"{self.API_BASE_URL}/generate/{generate_id}"
        resp = self.delete(url, headers=auth_headers)
        data = resp.json()
        assert data.get("code") == 200, f"删除生成任务失败: {data.get('msg')}"

        # 验证删除后查询不到
        detail_url = f"{self.API_BASE_URL}/generate/{generate_id}"
        detail_resp = self.get(detail_url, headers=auth_headers)
        detail_data = detail_resp.json()
        result = detail_data.get("data")
        assert result is None or detail_data.get("code") != 200, "删除后仍能查询到数据"

    # ============================================================
    # 文件智能检查模块测试
    # ============================================================

    def test_14_check_add(self, auth_headers):
        """
        新增检查报告

        验证点：
        1. 接口返回code=200表示新增成功
        2. 通过列表接口读取新增数据，逐字段assert比对
        """
        suffix = self.get_unique_suffix()
        add_data = {
            "projectId": 3000 + int(suffix),
            "parseResultId": 999,
            "bidFileUrl": f"/files/bid/test_check_{suffix}.docx",
            "checkStatus": "checking",
            "totalItems": 50,
            "compliantItems": 40,
            "nonCompliantItems": 5,
            "partialItems": 5,
            "checkDetail": json.dumps({"完整性": "通过", "一致性": "不通过"}, ensure_ascii=False),
            "suggestions": f"测试整改建议_{suffix}",
            "isValid": 1
        }
        url = f"{self.API_BASE_URL}/check"
        resp = self.post(url, json=add_data, headers=auth_headers)
        data = resp.json()
        assert data.get("code") == 200, f"新增检查报告失败: {data.get('msg')}"

        # 通过列表接口获取新增记录
        list_url = f"{self.API_BASE_URL}/check/list"
        list_resp = self.get(list_url, params={"projectId": add_data["projectId"]}, headers=auth_headers)
        list_data = list_resp.json()
        rows = list_data.get("rows", [])
        assert len(rows) > 0, "新增后查询列表为空"

        # 逐字段比对
        record = rows[-1]
        assert record.get("projectId") == add_data["projectId"], "projectId不匹配"
        assert record.get("checkStatus") == add_data["checkStatus"], "checkStatus不匹配"
        assert record.get("totalItems") == add_data["totalItems"], "totalItems不匹配"
        assert record.get("compliantItems") == add_data["compliantItems"], "compliantItems不匹配"
        assert record.get("nonCompliantItems") == add_data["nonCompliantItems"], "nonCompliantItems不匹配"
        assert record.get("suggestions") == add_data["suggestions"], "suggestions不匹配"
        assert record.get("isValid") == add_data["isValid"], "isValid不匹配"

        self.__class__._check_id = record.get("id")

    def test_15_check_query_detail(self, auth_headers):
        """查询检查报告详情"""
        check_id = getattr(self.__class__, '_check_id', None)
        if not check_id:
            pytest.skip("无检查报告ID，跳过详情查询测试")

        url = f"{self.API_BASE_URL}/check/{check_id}"
        resp = self.get(url, headers=auth_headers)
        data = resp.json()
        assert data.get("code") == 200, f"查询检查报告详情失败: {data.get('msg')}"
        result = data.get("data")
        assert result is not None, "详情数据为空"
        assert result.get("id") == check_id, "详情ID不匹配"

    def test_16_check_update(self, auth_headers):
        """
        更新检查报告

        验证点：
        1. 接口返回code=200表示更新成功
        2. 通过详情接口读取更新后数据，逐字段assert比对
        """
        check_id = getattr(self.__class__, '_check_id', None)
        if not check_id:
            pytest.skip("无检查报告ID，跳过更新测试")

        suffix = self.get_unique_suffix()
        update_data = {
            "id": check_id,
            "checkStatus": "compliant",
            "totalItems": 55,
            "compliantItems": 50,
            "nonCompliantItems": 2,
            "partialItems": 3,
            "suggestions": f"更新后整改建议_{suffix}"
        }
        url = f"{self.API_BASE_URL}/check"
        resp = self.put(url, json=update_data, headers=auth_headers)
        data = resp.json()
        assert data.get("code") == 200, f"更新检查报告失败: {data.get('msg')}"

        # 通过详情接口比对更新后数据
        detail_url = f"{self.API_BASE_URL}/check/{check_id}"
        detail_resp = self.get(detail_url, headers=auth_headers)
        detail_data = detail_resp.json()
        result = detail_data.get("data")
        assert result is not None, "更新后详情数据为空"
        assert result.get("checkStatus") == update_data["checkStatus"], \
            f"更新后checkStatus不匹配: 期望{update_data['checkStatus']}, 实际{result.get('checkStatus')}"
        assert result.get("totalItems") == update_data["totalItems"], \
            f"更新后totalItems不匹配: 期望{update_data['totalItems']}, 实际{result.get('totalItems')}"
        assert result.get("compliantItems") == update_data["compliantItems"], \
            f"更新后compliantItems不匹配"
        assert result.get("nonCompliantItems") == update_data["nonCompliantItems"], \
            "更新后nonCompliantItems不匹配"
        assert result.get("partialItems") == update_data["partialItems"], \
            "更新后partialItems不匹配"
        assert result.get("suggestions") == update_data["suggestions"], \
            "更新后suggestions不匹配"

    def test_17_check_update_status(self, auth_headers):
        """更新检查状态"""
        check_id = getattr(self.__class__, '_check_id', None)
        if not check_id:
            pytest.skip("无检查报告ID，跳过状态更新测试")

        url = f"{self.API_BASE_URL}/check/{check_id}/status"
        resp = requests.put(url, params={"checkStatus": "non_compliant"}, headers=auth_headers)
        data = resp.json()
        assert data.get("code") == 200, f"更新检查状态失败: {data.get('msg')}"

        # 验证状态已变更
        detail_url = f"{self.API_BASE_URL}/check/{check_id}"
        detail_resp = self.get(detail_url, headers=auth_headers)
        detail_data = detail_resp.json()
        result = detail_data.get("data")
        assert result.get("checkStatus") == "non_compliant", \
            f"状态未变更: 期望non_compliant, 实际{result.get('checkStatus')}"

    def test_18_check_list(self, auth_headers):
        """按项目查询检查报告列表"""
        check_id = getattr(self.__class__, '_check_id', None)
        if not check_id:
            pytest.skip("无检查报告ID，跳过列表查询测试")

        # 获取projectId
        detail_url = f"{self.API_BASE_URL}/check/{check_id}"
        detail_resp = self.get(detail_url, headers=auth_headers)
        detail_data = detail_resp.json()
        project_id = detail_data.get("data", {}).get("projectId")

        url = f"{self.API_BASE_URL}/check/list"
        resp = self.get(url, params={"projectId": project_id}, headers=auth_headers)
        data = resp.json()
        assert data.get("total", 0) >= 1, "列表查询结果为空"
        assert len(data.get("rows", [])) >= 1, "rows列表为空"

    def test_19_check_delete(self, auth_headers):
        """删除检查报告"""
        check_id = getattr(self.__class__, '_check_id', None)
        if not check_id:
            pytest.skip("无检查报告ID，跳过删除测试")

        url = f"{self.API_BASE_URL}/check/{check_id}"
        resp = self.delete(url, headers=auth_headers)
        data = resp.json()
        assert data.get("code") == 200, f"删除检查报告失败: {data.get('msg')}"

        # 验证删除后查询不到
        detail_url = f"{self.API_BASE_URL}/check/{check_id}"
        detail_resp = self.get(detail_url, headers=auth_headers)
        detail_data = detail_resp.json()
        result = detail_data.get("data")
        assert result is None or detail_data.get("code") != 200, "删除后仍能查询到数据"

    # ============================================================
    # 偏离表模块测试
    # ============================================================

    def test_20_deviation_add(self, auth_headers):
        """
        新增偏离项

        验证点：
        1. 接口返回code=200表示新增成功
        2. 通过列表接口读取新增数据，逐字段assert比对
        """
        suffix = self.get_unique_suffix()
        add_data = {
            "projectId": 4000 + int(suffix),
            "parseResultId": 888,
            "requirement": f"测试招标要求条款_{suffix}",
            "response": f"测试投标响应内容_{suffix}",
            "deviationType": "完全响应",
            "sourceChapter": "第三章技术规范",
            "remark": "测试备注",
            "isValid": 1
        }
        url = f"{self.API_BASE_URL}/deviation"
        resp = self.post(url, json=add_data, headers=auth_headers)
        data = resp.json()
        assert data.get("code") == 200, f"新增偏离项失败: {data.get('msg')}"

        # 通过列表接口获取新增记录
        list_url = f"{self.API_BASE_URL}/deviation/list"
        list_resp = self.get(list_url, params={"projectId": add_data["projectId"]}, headers=auth_headers)
        list_data = list_resp.json()
        rows = list_data.get("rows", [])
        assert len(rows) > 0, "新增后查询列表为空"

        # 逐字段比对
        record = rows[-1]
        assert record.get("projectId") == add_data["projectId"], "projectId不匹配"
        assert record.get("requirement") == add_data["requirement"], "requirement不匹配"
        assert record.get("response") == add_data["response"], "response不匹配"
        assert record.get("deviationType") == add_data["deviationType"], "deviationType不匹配"
        assert record.get("sourceChapter") == add_data["sourceChapter"], "sourceChapter不匹配"
        assert record.get("isValid") == add_data["isValid"], "isValid不匹配"

        self.__class__._deviation_id = record.get("id")
        self.__class__._deviation_project_id = add_data["projectId"]

    def test_21_deviation_batch_add(self, auth_headers):
        """
        批量新增偏离项

        验证点：
        1. 接口返回code=200表示批量新增成功
        2. 通过列表接口确认批量新增的记录存在
        """
        suffix = self.get_unique_suffix()
        project_id = 4000 + int(suffix) + 1
        # 构造批量新增数据（2条）
        batch_data = [
            {
                "projectId": project_id,
                "parseResultId": 888,
                "requirement": f"批量招标要求1_{suffix}",
                "response": f"批量投标响应1_{suffix}",
                "deviationType": "正偏离",
                "sourceChapter": "第四章商务条款",
                "isValid": 1
            },
            {
                "projectId": project_id,
                "parseResultId": 888,
                "requirement": f"批量招标要求2_{suffix}",
                "response": f"批量投标响应2_{suffix}",
                "deviationType": "负偏离",
                "sourceChapter": "第五章合同条款",
                "isValid": 1
            }
        ]
        url = f"{self.API_BASE_URL}/deviation/batch"
        resp = self.post(url, json=batch_data, headers=auth_headers)
        data = resp.json()
        assert data.get("code") == 200, f"批量新增偏离项失败: {data.get('msg')}"

        # 通过列表接口确认批量新增记录存在
        list_url = f"{self.API_BASE_URL}/deviation/list"
        list_resp = self.get(list_url, params={"projectId": project_id}, headers=auth_headers)
        list_data = list_resp.json()
        rows = list_data.get("rows", [])
        assert len(rows) >= 2, f"批量新增后列表记录数不足: 期望>=2, 实际{len(rows)}"

    def test_22_deviation_query_detail(self, auth_headers):
        """查询偏离项详情"""
        deviation_id = getattr(self.__class__, '_deviation_id', None)
        if not deviation_id:
            pytest.skip("无偏离项ID，跳过详情查询测试")

        url = f"{self.API_BASE_URL}/deviation/{deviation_id}"
        resp = self.get(url, headers=auth_headers)
        data = resp.json()
        assert data.get("code") == 200, f"查询偏离项详情失败: {data.get('msg')}"
        result = data.get("data")
        assert result is not None, "详情数据为空"
        assert result.get("id") == deviation_id, "详情ID不匹配"

    def test_23_deviation_update(self, auth_headers):
        """
        更新偏离项

        验证点：
        1. 接口返回code=200表示更新成功
        2. 通过详情接口读取更新后数据，逐字段assert比对
        """
        deviation_id = getattr(self.__class__, '_deviation_id', None)
        if not deviation_id:
            pytest.skip("无偏离项ID，跳过更新测试")

        suffix = self.get_unique_suffix()
        update_data = {
            "id": deviation_id,
            "deviationType": "负偏离",
            "response": f"更新后投标响应_{suffix}",
            "remark": "更新后备注"
        }
        url = f"{self.API_BASE_URL}/deviation"
        resp = self.put(url, json=update_data, headers=auth_headers)
        data = resp.json()
        assert data.get("code") == 200, f"更新偏离项失败: {data.get('msg')}"

        # 通过详情接口比对更新后数据
        detail_url = f"{self.API_BASE_URL}/deviation/{deviation_id}"
        detail_resp = self.get(detail_url, headers=auth_headers)
        detail_data = detail_resp.json()
        result = detail_data.get("data")
        assert result is not None, "更新后详情数据为空"
        assert result.get("deviationType") == update_data["deviationType"], \
            f"更新后deviationType不匹配: 期望{update_data['deviationType']}, 实际{result.get('deviationType')}"
        assert result.get("response") == update_data["response"], \
            "更新后response不匹配"
        assert result.get("remark") == update_data["remark"], \
            "更新后remark不匹配"

    def test_24_deviation_list(self, auth_headers):
        """按项目查询偏离项列表"""
        project_id = getattr(self.__class__, '_deviation_project_id', None)
        if not project_id:
            pytest.skip("无偏离项目ID，跳过列表查询测试")

        url = f"{self.API_BASE_URL}/deviation/list"
        resp = self.get(url, params={"projectId": project_id}, headers=auth_headers)
        data = resp.json()
        assert data.get("total", 0) >= 1, "列表查询结果为空"
        assert len(data.get("rows", [])) >= 1, "rows列表为空"

    def test_25_deviation_list_with_type(self, auth_headers):
        """
        按偏离类型过滤查询偏离项列表

        验证点：
        1. 传入deviationType参数后列表正确过滤
        """
        project_id = getattr(self.__class__, '_deviation_project_id', None)
        if not project_id:
            pytest.skip("无偏离项目ID，跳过类型过滤测试")

        url = f"{self.API_BASE_URL}/deviation/list"
        resp = self.get(url, params={"projectId": project_id, "deviationType": "负偏离"}, headers=auth_headers)
        data = resp.json()
        rows = data.get("rows", [])
        # 验证返回记录的偏离类型均为"负偏离"
        for row in rows:
            assert row.get("deviationType") == "负偏离", \
                f"过滤结果包含非负偏离记录: {row.get('deviationType')}"

    def test_26_deviation_delete(self, auth_headers):
        """删除偏离项"""
        deviation_id = getattr(self.__class__, '_deviation_id', None)
        if not deviation_id:
            pytest.skip("无偏离项ID，跳过删除测试")

        url = f"{self.API_BASE_URL}/deviation/{deviation_id}"
        resp = self.delete(url, headers=auth_headers)
        data = resp.json()
        assert data.get("code") == 200, f"删除偏离项失败: {data.get('msg')}"

        # 验证删除后查询不到
        detail_url = f"{self.API_BASE_URL}/deviation/{deviation_id}"
        detail_resp = self.get(detail_url, headers=auth_headers)
        detail_data = detail_resp.json()
        result = detail_data.get("data")
        assert result is None or detail_data.get("code") != 200, "删除后仍能查询到数据"

    # ============================================================
    # 合规审查模块测试
    # ============================================================

    def test_27_compliance_add(self, auth_headers):
        """
        新增合规审查项

        验证点：
        1. 接口返回code=200表示新增成功
        2. 通过列表接口读取新增数据，逐字段assert比对
        """
        suffix = self.get_unique_suffix()
        add_data = {
            "projectId": 5000 + int(suffix),
            "checkReportId": 777,
            "category": "资质合规",
            "itemName": f"测试审查项_{suffix}",
            "status": "pass",
            "detail": f"测试审查详情_{suffix}",
            "suggestion": f"测试整改建议_{suffix}",
            "isValid": 1
        }
        url = f"{self.API_BASE_URL}/compliance"
        resp = self.post(url, json=add_data, headers=auth_headers)
        data = resp.json()
        assert data.get("code") == 200, f"新增合规审查项失败: {data.get('msg')}"

        # 通过列表接口获取新增记录
        list_url = f"{self.API_BASE_URL}/compliance/list"
        list_resp = self.get(list_url, params={"projectId": add_data["projectId"]}, headers=auth_headers)
        list_data = list_resp.json()
        rows = list_data.get("rows", [])
        assert len(rows) > 0, "新增后查询列表为空"

        # 逐字段比对
        record = rows[-1]
        assert record.get("projectId") == add_data["projectId"], "projectId不匹配"
        assert record.get("category") == add_data["category"], "category不匹配"
        assert record.get("itemName") == add_data["itemName"], "itemName不匹配"
        assert record.get("status") == add_data["status"], "status不匹配"
        assert record.get("detail") == add_data["detail"], "detail不匹配"
        assert record.get("suggestion") == add_data["suggestion"], "suggestion不匹配"
        assert record.get("isValid") == add_data["isValid"], "isValid不匹配"

        self.__class__._compliance_id = record.get("id")
        self.__class__._compliance_project_id = add_data["projectId"]

    def test_28_compliance_batch_add(self, auth_headers):
        """
        批量新增合规审查项

        验证点：
        1. 接口返回code=200表示批量新增成功
        2. 通过列表接口确认批量新增的记录存在
        """
        suffix = self.get_unique_suffix()
        project_id = 5000 + int(suffix) + 1
        # 构造批量新增数据（2条）
        batch_data = [
            {
                "projectId": project_id,
                "checkReportId": 777,
                "category": "文件规范",
                "itemName": f"批量审查项1_{suffix}",
                "status": "fail",
                "detail": f"批量审查详情1_{suffix}",
                "isValid": 1
            },
            {
                "projectId": project_id,
                "checkReportId": 777,
                "category": "工期合规",
                "itemName": f"批量审查项2_{suffix}",
                "status": "warn",
                "detail": f"批量审查详情2_{suffix}",
                "isValid": 1
            }
        ]
        url = f"{self.API_BASE_URL}/compliance/batch"
        resp = self.post(url, json=batch_data, headers=auth_headers)
        data = resp.json()
        assert data.get("code") == 200, f"批量新增合规审查项失败: {data.get('msg')}"

        # 通过列表接口确认批量新增记录存在
        list_url = f"{self.API_BASE_URL}/compliance/list"
        list_resp = self.get(list_url, params={"projectId": project_id}, headers=auth_headers)
        list_data = list_resp.json()
        rows = list_data.get("rows", [])
        assert len(rows) >= 2, f"批量新增后列表记录数不足: 期望>=2, 实际{len(rows)}"

    def test_29_compliance_query_detail(self, auth_headers):
        """查询合规审查项详情"""
        compliance_id = getattr(self.__class__, '_compliance_id', None)
        if not compliance_id:
            pytest.skip("无合规审查项ID，跳过详情查询测试")

        url = f"{self.API_BASE_URL}/compliance/{compliance_id}"
        resp = self.get(url, headers=auth_headers)
        data = resp.json()
        assert data.get("code") == 200, f"查询合规审查项详情失败: {data.get('msg')}"
        result = data.get("data")
        assert result is not None, "详情数据为空"
        assert result.get("id") == compliance_id, "详情ID不匹配"

    def test_30_compliance_update(self, auth_headers):
        """
        更新合规审查项

        验证点：
        1. 接口返回code=200表示更新成功
        2. 通过详情接口读取更新后数据，逐字段assert比对
        """
        compliance_id = getattr(self.__class__, '_compliance_id', None)
        if not compliance_id:
            pytest.skip("无合规审查项ID，跳过更新测试")

        suffix = self.get_unique_suffix()
        update_data = {
            "id": compliance_id,
            "category": "报价合规",
            "status": "fail",
            "detail": f"更新后审查详情_{suffix}",
            "suggestion": f"更新后整改建议_{suffix}"
        }
        url = f"{self.API_BASE_URL}/compliance"
        resp = self.put(url, json=update_data, headers=auth_headers)
        data = resp.json()
        assert data.get("code") == 200, f"更新合规审查项失败: {data.get('msg')}"

        # 通过详情接口比对更新后数据
        detail_url = f"{self.API_BASE_URL}/compliance/{compliance_id}"
        detail_resp = self.get(detail_url, headers=auth_headers)
        detail_data = detail_resp.json()
        result = detail_data.get("data")
        assert result is not None, "更新后详情数据为空"
        assert result.get("category") == update_data["category"], \
            f"更新后category不匹配: 期望{update_data['category']}, 实际{result.get('category')}"
        assert result.get("status") == update_data["status"], \
            f"更新后status不匹配: 期望{update_data['status']}, 实际{result.get('status')}"
        assert result.get("detail") == update_data["detail"], \
            "更新后detail不匹配"
        assert result.get("suggestion") == update_data["suggestion"], \
            "更新后suggestion不匹配"

    def test_31_compliance_list(self, auth_headers):
        """按项目查询合规审查项列表"""
        project_id = getattr(self.__class__, '_compliance_project_id', None)
        if not project_id:
            pytest.skip("无合规审查项目ID，跳过列表查询测试")

        url = f"{self.API_BASE_URL}/compliance/list"
        resp = self.get(url, params={"projectId": project_id}, headers=auth_headers)
        data = resp.json()
        assert data.get("total", 0) >= 1, "列表查询结果为空"
        assert len(data.get("rows", [])) >= 1, "rows列表为空"

    def test_32_compliance_list_with_filter(self, auth_headers):
        """
        按类别和状态过滤查询合规审查项列表

        验证点：
        1. 传入category和status参数后列表正确过滤
        """
        project_id = getattr(self.__class__, '_compliance_project_id', None)
        if not project_id:
            pytest.skip("无合规审查项目ID，跳过过滤查询测试")

        url = f"{self.API_BASE_URL}/compliance/list"
        resp = self.get(url, params={
            "projectId": project_id,
            "category": "报价合规",
            "status": "fail"
        }, headers=auth_headers)
        data = resp.json()
        rows = data.get("rows", [])
        # 验证返回记录的类别和状态匹配
        for row in rows:
            assert row.get("category") == "报价合规", \
                f"过滤结果包含非报价合规记录: {row.get('category')}"
            assert row.get("status") == "fail", \
                f"过滤结果包含非fail状态记录: {row.get('status')}"

    def test_33_compliance_delete(self, auth_headers):
        """删除合规审查项"""
        compliance_id = getattr(self.__class__, '_compliance_id', None)
        if not compliance_id:
            pytest.skip("无合规审查项ID，跳过删除测试")

        url = f"{self.API_BASE_URL}/compliance/{compliance_id}"
        resp = self.delete(url, headers=auth_headers)
        data = resp.json()
        assert data.get("code") == 200, f"删除合规审查项失败: {data.get('msg')}"

        # 验证删除后查询不到
        detail_url = f"{self.API_BASE_URL}/compliance/{compliance_id}"
        detail_resp = self.get(detail_url, headers=auth_headers)
        detail_data = detail_resp.json()
        result = detail_data.get("data")
        assert result is None or detail_data.get("code") != 200, "删除后仍能查询到数据"

    # ============================================================
    # 风险预警模块测试
    # ============================================================

    def test_34_risk_add(self, auth_headers):
        """
        新增风险预警

        验证点：
        1. 接口返回code=200表示新增成功
        2. 通过列表接口读取新增数据，逐字段assert比对
        """
        suffix = self.get_unique_suffix()
        add_data = {
            "projectId": 6000 + int(suffix),
            "riskType": "qualification",
            "riskLevel": "high",
            "riskTitle": f"测试风险标题_{suffix}",
            "riskDescription": f"测试风险描述_{suffix}",
            "suggestion": f"测试应对建议_{suffix}",
            "status": "pending",
            "isValid": 1
        }
        url = f"{self.API_BASE_URL}/risk"
        resp = self.post(url, json=add_data, headers=auth_headers)
        data = resp.json()
        assert data.get("code") == 200, f"新增风险预警失败: {data.get('msg')}"

        # 通过列表接口获取新增记录
        list_url = f"{self.API_BASE_URL}/risk/list"
        list_resp = self.get(list_url, params={"projectId": add_data["projectId"]}, headers=auth_headers)
        list_data = list_resp.json()
        rows = list_data.get("rows", [])
        assert len(rows) > 0, "新增后查询列表为空"

        # 逐字段比对
        record = rows[-1]
        assert record.get("projectId") == add_data["projectId"], "projectId不匹配"
        assert record.get("riskType") == add_data["riskType"], "riskType不匹配"
        assert record.get("riskLevel") == add_data["riskLevel"], "riskLevel不匹配"
        assert record.get("riskTitle") == add_data["riskTitle"], "riskTitle不匹配"
        assert record.get("riskDescription") == add_data["riskDescription"], "riskDescription不匹配"
        assert record.get("suggestion") == add_data["suggestion"], "suggestion不匹配"
        assert record.get("status") == add_data["status"], "status不匹配"
        assert record.get("isValid") == add_data["isValid"], "isValid不匹配"

        self.__class__._risk_id = record.get("id")
        self.__class__._risk_project_id = add_data["projectId"]

    def test_35_risk_query_detail(self, auth_headers):
        """查询风险预警详情"""
        risk_id = getattr(self.__class__, '_risk_id', None)
        if not risk_id:
            pytest.skip("无风险预警ID，跳过详情查询测试")

        url = f"{self.API_BASE_URL}/risk/{risk_id}"
        resp = self.get(url, headers=auth_headers)
        data = resp.json()
        assert data.get("code") == 200, f"查询风险预警详情失败: {data.get('msg')}"
        result = data.get("data")
        assert result is not None, "详情数据为空"
        assert result.get("id") == risk_id, "详情ID不匹配"

    def test_36_risk_update(self, auth_headers):
        """
        更新风险预警

        验证点：
        1. 接口返回code=200表示更新成功
        2. 通过详情接口读取更新后数据，逐字段assert比对
        """
        risk_id = getattr(self.__class__, '_risk_id', None)
        if not risk_id:
            pytest.skip("无风险预警ID，跳过更新测试")

        suffix = self.get_unique_suffix()
        update_data = {
            "id": risk_id,
            "riskType": "price",
            "riskLevel": "medium",
            "riskTitle": f"更新后风险标题_{suffix}",
            "riskDescription": f"更新后风险描述_{suffix}",
            "suggestion": f"更新后应对建议_{suffix}"
        }
        url = f"{self.API_BASE_URL}/risk"
        resp = self.put(url, json=update_data, headers=auth_headers)
        data = resp.json()
        assert data.get("code") == 200, f"更新风险预警失败: {data.get('msg')}"

        # 通过详情接口比对更新后数据
        detail_url = f"{self.API_BASE_URL}/risk/{risk_id}"
        detail_resp = self.get(detail_url, headers=auth_headers)
        detail_data = detail_resp.json()
        result = detail_data.get("data")
        assert result is not None, "更新后详情数据为空"
        assert result.get("riskType") == update_data["riskType"], \
            f"更新后riskType不匹配: 期望{update_data['riskType']}, 实际{result.get('riskType')}"
        assert result.get("riskLevel") == update_data["riskLevel"], \
            f"更新后riskLevel不匹配: 期望{update_data['riskLevel']}, 实际{result.get('riskLevel')}"
        assert result.get("riskTitle") == update_data["riskTitle"], \
            "更新后riskTitle不匹配"
        assert result.get("riskDescription") == update_data["riskDescription"], \
            "更新后riskDescription不匹配"
        assert result.get("suggestion") == update_data["suggestion"], \
            "更新后suggestion不匹配"

    def test_37_risk_handle(self, auth_headers):
        """
        处理风险预警（更新处理状态）

        验证点：
        1. 接口返回code=200表示处理成功
        2. 通过详情接口确认处理状态已变更
        """
        risk_id = getattr(self.__class__, '_risk_id', None)
        if not risk_id:
            pytest.skip("无风险预警ID，跳过处理测试")

        # 更新处理状态为resolved
        url = f"{self.API_BASE_URL}/risk/{risk_id}/handle"
        resp = requests.put(url, params={"status": "resolved"}, headers=auth_headers)
        data = resp.json()
        assert data.get("code") == 200, f"处理风险预警失败: {data.get('msg')}"

        # 验证处理状态已变更
        detail_url = f"{self.API_BASE_URL}/risk/{risk_id}"
        detail_resp = self.get(detail_url, headers=auth_headers)
        detail_data = detail_resp.json()
        result = detail_data.get("data")
        assert result.get("status") == "resolved", \
            f"处理状态未变更: 期望resolved, 实际{result.get('status')}"

    def test_38_risk_list(self, auth_headers):
        """按项目查询风险预警列表"""
        project_id = getattr(self.__class__, '_risk_project_id', None)
        if not project_id:
            pytest.skip("无风险预警项目ID，跳过列表查询测试")

        url = f"{self.API_BASE_URL}/risk/list"
        resp = self.get(url, params={"projectId": project_id}, headers=auth_headers)
        data = resp.json()
        assert data.get("total", 0) >= 1, "列表查询结果为空"
        assert len(data.get("rows", [])) >= 1, "rows列表为空"

    def test_39_risk_query_with_filter(self, auth_headers):
        """
        按条件查询风险预警列表

        验证点：
        1. 传入riskType、riskLevel、status参数后列表正确过滤
        """
        url = f"{self.API_BASE_URL}/risk/query"
        resp = self.get(url, params={
            "riskType": "price",
            "riskLevel": "medium",
            "status": "resolved"
        }, headers=auth_headers)
        data = resp.json()
        rows = data.get("rows", [])
        # 验证返回记录的过滤条件匹配
        for row in rows:
            assert row.get("riskType") == "price", \
                f"过滤结果包含非price类型记录: {row.get('riskType')}"
            assert row.get("riskLevel") == "medium", \
                f"过滤结果包含非medium等级记录: {row.get('riskLevel')}"
            assert row.get("status") == "resolved", \
                f"过滤结果包含非resolved状态记录: {row.get('status')}"

    def test_40_risk_delete(self, auth_headers):
        """删除风险预警"""
        risk_id = getattr(self.__class__, '_risk_id', None)
        if not risk_id:
            pytest.skip("无风险预警ID，跳过删除测试")

        url = f"{self.API_BASE_URL}/risk/{risk_id}"
        resp = self.delete(url, headers=auth_headers)
        data = resp.json()
        assert data.get("code") == 200, f"删除风险预警失败: {data.get('msg')}"

        # 验证删除后查询不到
        detail_url = f"{self.API_BASE_URL}/risk/{risk_id}"
        detail_resp = self.get(detail_url, headers=auth_headers)
        detail_data = detail_resp.json()
        result = detail_data.get("data")
        assert result is None or detail_data.get("code") != 200, "删除后仍能查询到数据"
