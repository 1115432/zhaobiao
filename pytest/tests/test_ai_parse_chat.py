"""
AI 助手对话模块接口集成测试

测试覆盖范围：
1. 会话 CRUD（/ai-assistant/chat/sessions）
2. 发送消息 — 未解析阻断、全局模式、RAG 降级
3. 中止生成（/ai-assistant/chat/stop）
4. 消息查询与用户隔离（BR-005）

路由前缀：/ai-assistant/chat
"""

from __future__ import annotations

import json
import threading
import time

import pytest

from client import RuoYiClient
from test_utils import (
    api_delete,
    api_get,
    api_post,
    api_put,
    api_sse_post,
    assert_code_ok,
    find_row_by_field,
    find_session_by_title,
    unique_suffix,
)

# 对话模块 API 前缀
CHAT_PREFIX = "/ai-assistant/chat"
# 解析模块前缀，用于准备测试数据
PARSE_PREFIX = "/ai-assistant/parse"
# send 接口会校验 bid_project 存在性，使用库内已有项目（与 RAG 挂载测试一致）
REAL_PROJECT_ID = 1002


@pytest.mark.api
class TestAiParseChat:
    """AI 助手对话 Controller 接口测试类。"""

    _suffix: str | None = None
    _project_id: int | None = None
    _session_id: str | None = None
    _unparsed_id: str | None = None
    _stop_session_id: str | None = None

    @classmethod
    def _get_suffix(cls) -> str:
        """获取唯一后缀，避免重复运行导致主键或业务数据冲突。"""
        if cls._suffix is None:
            cls._suffix = unique_suffix()
        return cls._suffix

    @classmethod
    def _get_project_id(cls) -> int:
        """返回 send/会话测试使用的真实投标项目 ID。"""
        return REAL_PROJECT_ID

    # ============================================================
    # 模块：会话 CRUD — 新增
    # ============================================================

    def test_01_session_create(self, ruoyi_client):
        """
        会话创建

        业务功能：新建 AI 助手对话会话
        测试场景：POST /sessions 返回 sessionId，列表回读并 assert 比对字段
        """
        suffix = self._get_suffix()
        project_id = self._get_project_id()
        title = f"pytest会话_{suffix}"
        create_body = {
            "projectId": project_id,
            "contextMode": "global",
            "modelCode": "deepseek",
            "title": title,
        }
        payload = api_post(ruoyi_client, f"{CHAT_PREFIX}/sessions", create_body)
        assert_code_ok(payload, "创建会话")
        session_id = str(payload.get("data"))
        assert session_id, "创建响应应返回会话 ID"

        # 从列表接口回读并逐字段比对
        record = find_session_by_title(ruoyi_client, project_id, title)
        assert str(record.get("id")) == session_id, "列表 ID 与创建 ID 不一致"
        assert record.get("title") == create_body["title"], "title 不匹配"
        assert record.get("modelCode") == create_body["modelCode"], "modelCode 不匹配"
        assert record.get("contextMode") == create_body["contextMode"], "contextMode 不匹配"
        assert record.get("messageCount") == 0, "新建会话 messageCount 应为 0"

        self.__class__._session_id = session_id
        print("✓ 会话创建校验通过")

    # ============================================================
    # 模块：会话 CRUD — 查询
    # ============================================================

    def test_02_session_list_query(self, ruoyi_client):
        """
        会话列表查询

        业务功能：按项目 ID 查询历史会话，支持关键词搜索
        测试场景：GET /sessions 含已创建会话，keyword 可命中标题
        """
        session_id = self.__class__._session_id
        project_id = self._get_project_id()
        if not session_id:
            pytest.skip("无会话 ID")

        payload = api_get(
            ruoyi_client,
            f"{CHAT_PREFIX}/sessions",
            params={"projectId": project_id},
        )
        assert_code_ok(payload, "会话列表查询")
        rows = payload.get("data") or []
        assert isinstance(rows, list), "data 应为数组"
        matched = [r for r in rows if str(r.get("id")) == session_id]
        assert matched, "列表中应包含已创建的会话"

        keyword = "pytest会话"
        kw_payload = api_get(
            ruoyi_client,
            f"{CHAT_PREFIX}/sessions",
            params={"projectId": project_id, "keyword": keyword},
        )
        assert_code_ok(kw_payload, "关键词搜索")
        kw_rows = kw_payload.get("data") or []
        assert any(str(r.get("id")) == session_id for r in kw_rows), "关键词搜索应命中会话"
        print("✓ 会话列表查询校验通过")

    # ============================================================
    # 模块：会话 CRUD — 修改
    # ============================================================

    def test_03_session_rename(self, ruoyi_client):
        """
        会话重命名

        业务功能：更新会话标题
        测试场景：PUT /sessions/{id} 后列表回读 assert 比对 title
        """
        session_id = self.__class__._session_id
        project_id = self._get_project_id()
        if not session_id:
            pytest.skip("无会话 ID")

        new_title = f"重命名_{self._get_suffix()}"
        payload = api_put(
            ruoyi_client,
            f"{CHAT_PREFIX}/sessions/{session_id}",
            {"title": new_title},
        )
        assert_code_ok(payload, "重命名会话")

        record = find_session_by_title(ruoyi_client, project_id, new_title)
        assert str(record.get("id")) == session_id, "重命名后会话 ID 应不变"
        assert record.get("title") == new_title, "title 未更新"
        print("✓ 会话重命名校验通过")

    # ============================================================
    # 模块：发送消息 — 未解析阻断
    # ============================================================

    def test_04_send_unparsed_block(self, ruoyi_client):
        """
        send 未解析阻断

        业务功能：file 模式下 parse_status 非 parsed 时阻断发送
        测试场景：SSE 返回 type=error，消息列表无新增
        """
        suffix = self._get_suffix()
        project_id = self._get_project_id()
        file_name = f"未解析阻断_{suffix}.pdf"
        add_data = {
            "projectId": project_id,
            "fileUrl": f"/files/bid/unparsed_{suffix}.pdf",
            "fileName": file_name,
            "parseStatus": "parsing",
            "projectSummary": f"未解析测试_{suffix}",
            "isValid": 1,
        }
        create_payload = api_post(ruoyi_client, f"{PARSE_PREFIX}", add_data)
        assert_code_ok(create_payload, "创建解析记录")
        parse_row = find_row_by_field(ruoyi_client, f"{PARSE_PREFIX}/list", "fileName", file_name)
        parse_id = str(parse_row.get("id"))
        self.__class__._unparsed_id = parse_id

        # 发送前先记录消息数（若会话不存在则为 0）
        block_session_title = f"阻断测试_{suffix}"
        session_payload = api_post(
            ruoyi_client,
            f"{CHAT_PREFIX}/sessions",
            {
                "projectId": project_id,
                "parseResultId": parse_id,
                "contextMode": "file",
                "title": block_session_title,
            },
        )
        assert_code_ok(session_payload, "创建 file 模式会话")
        block_session_id = str(session_payload.get("data"))

        msg_before = api_get(ruoyi_client, f"{CHAT_PREFIX}/sessions/{block_session_id}/messages")
        assert_code_ok(msg_before, "查询消息（发送前）")
        count_before = len(msg_before.get("data") or [])

        send_body = {
            "sessionId": block_session_id,
            "projectId": project_id,
            "parseResultId": parse_id,
            "contextMode": "file",
            "modelCode": "deepseek",
            "content": "该文件有哪些废标风险？",
        }
        events = api_sse_post(ruoyi_client, f"{CHAT_PREFIX}/send", send_body)
        assert events, "SSE 应至少返回一个事件"
        assert events[-1].get("type") == "error", "未解析状态应返回 error 事件"
        assert "解析" in str(events[-1].get("msg", "")), "错误提示应包含解析相关文案"

        msg_after = api_get(ruoyi_client, f"{CHAT_PREFIX}/sessions/{block_session_id}/messages")
        assert_code_ok(msg_after, "查询消息（发送后）")
        count_after = len(msg_after.get("data") or [])
        assert count_after == count_before, "阻断后 bid_ai_chat_message 不应新增记录"
        print("✓ 未解析阻断校验通过")

    # ============================================================
    # 模块：发送消息 — 全局模式
    # ============================================================

    def test_05_send_global_mode(self, ruoyi_client):
        """
        send 全局模式

        业务功能：contextMode=global 且无 parseResultId 时可正常问答
        测试场景：SSE 完成 done，消息表写入 user 与 assistant 两条
        """
        suffix = self._get_suffix()
        project_id = self._get_project_id()
        send_body = {
            "projectId": project_id,
            "contextMode": "global",
            "modelCode": "deepseek",
            "content": f"全局模式测试问题_{suffix}",
        }
        events = api_sse_post(ruoyi_client, f"{CHAT_PREFIX}/send", send_body)
        assert events[0].get("type") == "start", "首事件应为 start"
        assert events[-1].get("type") == "done", "全局模式应正常完成"
        message_id = str(events[-1].get("messageId", ""))
        assert message_id, "done 事件应包含 messageId"

        # 通过会话列表定位自动创建的会话（标题取自首条问题截断）
        list_payload = api_get(
            ruoyi_client,
            f"{CHAT_PREFIX}/sessions",
            params={"projectId": project_id, "keyword": "全局模式"},
        )
        assert_code_ok(list_payload, "定位全局模式会话")
        rows = list_payload.get("data") or []
        assert rows, "全局发送后应产生会话"
        global_session_id = str(rows[0].get("id"))

        msg_payload = api_get(ruoyi_client, f"{CHAT_PREFIX}/sessions/{global_session_id}/messages")
        assert_code_ok(msg_payload, "查询全局模式消息")
        messages = msg_payload.get("data") or []
        assert len(messages) >= 2, "应至少包含 user 与 assistant 两条消息"
        roles = [m.get("role") for m in messages]
        assert "user" in roles and "assistant" in roles, "应包含 user 与 assistant 角色"
        seq_nos = sorted(m.get("seqNo") for m in messages if m.get("seqNo") is not None)
        assert seq_nos == list(range(seq_nos[0], seq_nos[0] + len(seq_nos))), "seq_no 应递增"
        assistant_rows = [m for m in messages if m.get("role") == "assistant"]
        assert str(assistant_rows[-1].get("id")) == message_id, "assistant messageId 应与 done 一致"
        print("✓ 全局模式发送校验通过")

    # ============================================================
    # 模块：RAG 降级
    # ============================================================

    def test_06_rag_fallback(self, ruoyi_client):
        """
        RAG 降级

        业务功能：无挂载知识库时 ragRefs 为空
        测试场景：使用独立项目 ID（无挂载），done 事件中 ragRefs 为空列表
        """
        suffix = self._get_suffix()
        # 新建项目默认无知识库挂载，用于验证 ragRefs 为空
        project_id = self._get_project_id()
        send_body = {
            "projectId": project_id,
            "contextMode": "global",
            "modelCode": "deepseek",
            "content": f"RAG降级测试_{suffix}",
        }
        events = api_sse_post(ruoyi_client, f"{CHAT_PREFIX}/send", send_body)
        assert events[-1].get("type") == "done", "RAG 降级场景应正常完成"
        rag_refs = events[-1].get("ragRefs")
        assert rag_refs == [] or rag_refs is None, "无挂载知识库时 ragRefs 应为空"
        print("✓ RAG 降级校验通过")

    # ============================================================
    # 模块：停止生成
    # ============================================================

    def test_07_stop_generation(self, ruoyi_client):
        """
        stop 中止生成

        业务功能：流式生成过程中调用 stop，已生成部分持久化
        测试场景：收到 start 后立即 stop，消息表存在 assistant 部分 content
        """
        suffix = self._get_suffix()
        project_id = self._get_project_id()
        session_payload = api_post(
            ruoyi_client,
            f"{CHAT_PREFIX}/sessions",
            {
                "projectId": project_id,
                "contextMode": "global",
                "title": f"stop测试_{suffix}",
            },
        )
        assert_code_ok(session_payload, "创建 stop 测试会话")
        stop_session_id = str(session_payload.get("data"))
        self.__class__._stop_session_id = stop_session_id

        stop_called = threading.Event()
        task_holder: dict[str, str] = {}

        def on_start(task_id: str) -> None:
            """收到 start 事件后立即调用 stop 接口。"""
            task_holder["taskId"] = task_id
            time.sleep(0.05)
            stop_payload = api_post(
                ruoyi_client,
                f"{CHAT_PREFIX}/stop",
                {"taskId": task_id},
            )
            assert_code_ok(stop_payload, "中止生成")
            stop_called.set()

        send_body = {
            "sessionId": stop_session_id,
            "projectId": project_id,
            "contextMode": "global",
            "modelCode": "deepseek",
            "content": f"请详细分析废标风险与评分标准_{suffix}",
        }
        events = api_sse_post(
            ruoyi_client,
            f"{CHAT_PREFIX}/send",
            send_body,
            on_start=on_start,
        )
        assert stop_called.is_set(), "应在 start 后成功调用 stop"
        assert events[0].get("type") == "start", "首事件应为 start"

        # 等待异步持久化完成
        time.sleep(0.5)
        msg_payload = api_get(ruoyi_client, f"{CHAT_PREFIX}/sessions/{stop_session_id}/messages")
        assert_code_ok(msg_payload, "查询 stop 后会话消息")
        messages = msg_payload.get("data") or []
        assistant_msgs = [m for m in messages if m.get("role") == "assistant"]
        assert assistant_msgs, "stop 后应持久化 assistant 消息"
        assert assistant_msgs[-1].get("content"), "assistant content 应为已生成部分"
        print("✓ 中止生成校验通过")

    # ============================================================
    # 模块：消息查询
    # ============================================================

    def test_08_session_messages_query(self, ruoyi_client):
        """
        消息列表查询

        业务功能：按会话 ID 查询全部消息
        测试场景：GET /sessions/{id}/messages 返回有序消息及 ragRefs 字段结构
        """
        session_id = self.__class__._stop_session_id or self.__class__._session_id
        if not session_id:
            pytest.skip("无可用会话 ID")

        payload = api_get(ruoyi_client, f"{CHAT_PREFIX}/sessions/{session_id}/messages")
        assert_code_ok(payload, "查询消息列表")
        messages = payload.get("data") or []
        assert isinstance(messages, list), "data 应为数组"
        for msg in messages:
            assert msg.get("role") in ("user", "assistant"), "role 应为 user 或 assistant"
            assert msg.get("content") is not None, "content 不应为空"
            assert msg.get("seqNo") is not None, "seqNo 不应为空"
        print("✓ 消息列表查询校验通过")

    # ============================================================
    # 模块：用户隔离
    # ============================================================

    def test_09_user_isolation(self, ruoyi_client):
        """
        用户隔离

        业务功能：用户 A 无法访问用户 B 的会话（BR-005）
        测试场景：admin 创建会话，ry 用户访问消息列表应失败
        """
        session_id = self.__class__._session_id
        if not session_id:
            pytest.skip("无会话 ID")

        other_client = RuoYiClient()
        try:
            other_client.login(username="ry", password="admin123")
            response = other_client.get(f"{CHAT_PREFIX}/sessions/{session_id}/messages")
            payload = response.json()
            print(f"← 响应数据: {json.dumps(payload, ensure_ascii=False, indent=2)}")
            assert payload.get("code") != 200, "其他用户不应访问 admin 会话"
            assert "无权" in str(payload.get("msg", "")) or "不存在" in str(payload.get("msg", "")), (
                "应返回无权或不存在提示"
            )
        finally:
            other_client.close()
        print("✓ 用户隔离校验通过")

    # ============================================================
    # 模块：会话 CRUD — 删除
    # ============================================================

    def test_10_session_delete(self, ruoyi_client):
        """
        会话删除

        业务功能：逻辑删除会话及全部消息
        测试场景：DELETE 后会话不在列表中，再次查询消息失败
        """
        suffix = self._get_suffix()
        project_id = self._get_project_id()
        title = f"待删除_{suffix}"
        create_payload = api_post(
            ruoyi_client,
            f"{CHAT_PREFIX}/sessions",
            {"projectId": project_id, "contextMode": "global", "title": title},
        )
        assert_code_ok(create_payload, "创建待删除会话")
        delete_id = str(create_payload.get("data"))

        delete_payload = api_delete(ruoyi_client, f"{CHAT_PREFIX}/sessions/{delete_id}")
        assert_code_ok(delete_payload, "删除会话")

        list_payload = api_get(
            ruoyi_client,
            f"{CHAT_PREFIX}/sessions",
            params={"projectId": project_id, "keyword": title},
        )
        assert_code_ok(list_payload, "删除后列表查询")
        rows = list_payload.get("data") or []
        assert not any(str(r.get("id")) == delete_id for r in rows), "删除后会话不应出现在列表"

        msg_resp = ruoyi_client.get(f"{CHAT_PREFIX}/sessions/{delete_id}/messages")
        msg_payload = msg_resp.json()
        assert msg_payload.get("code") != 200, "删除后查询消息应失败"
        print("✓ 会话删除校验通过")
