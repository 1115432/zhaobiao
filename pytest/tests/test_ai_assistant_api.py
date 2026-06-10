"""AI 智能助手模块接口冒烟测试。"""

import time

import pytest

from client import RuoYiClient


@pytest.mark.api
class TestAiAssistantApi:
    """验证 /ai-assistant 业务接口可正常调用。"""

    @pytest.fixture(scope="class")
    def unique_suffix(self) -> str:
        return str(int(time.time() * 1000))[-6:]

    def test_parse_list(self, ruoyi_client: RuoYiClient):
        """GET /ai-assistant/parse/list 应返回分页结构。"""
        response = ruoyi_client.get("/ai-assistant/parse/list", params={"pageNum": 1, "pageSize": 10})
        assert response.status_code == 200

        payload = response.json()
        assert payload.get("code") == 200, payload.get("msg")
        assert "rows" in payload
        assert "total" in payload

    def test_parse_crud(self, ruoyi_client: RuoYiClient, unique_suffix: str):
        """解析结果增删改查链路应可用。"""
        project_id = 9000 + int(unique_suffix)
        create_body = {
            "projectId": project_id,
            "fileUrl": f"/files/bid/smoke_{unique_suffix}.pdf",
            "fileName": f"冒烟测试文件_{unique_suffix}.pdf",
            "parseStatus": "parsing",
            "projectSummary": f"冒烟测试概况_{unique_suffix}",
            "isValid": 1,
        }

        create_resp = ruoyi_client.post("/ai-assistant/parse", json=create_body)
        assert create_resp.status_code == 200
        assert create_resp.json().get("code") == 200

        # 通过全量列表 + 唯一 fileName 定位记录（规避 projectId 过滤后端异常）
        list_resp = ruoyi_client.get("/ai-assistant/parse/list", params={"pageNum": 1, "pageSize": 200})
        rows = list_resp.json().get("rows", [])
        matched = [r for r in rows if r.get("fileName") == create_body["fileName"]]
        assert matched, "新增后列表为空"
        record_id = matched[-1]["id"]

        detail_resp = ruoyi_client.get(f"/ai-assistant/parse/{record_id}")
        assert detail_resp.json().get("data", {}).get("fileName") == create_body["fileName"]

        update_resp = ruoyi_client.put(
            "/ai-assistant/parse",
            json={"id": record_id, "parseStatus": "parsed", "projectSummary": "更新后概况"},
        )
        assert update_resp.json().get("code") == 200

        delete_resp = ruoyi_client.delete(f"/ai-assistant/parse/{record_id}")
        assert delete_resp.json().get("code") == 200
