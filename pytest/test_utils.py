"""AI 智能助手接口测试公共工具。"""

from __future__ import annotations

import json
import random
import time
from typing import Any

from client import RuoYiClient


def unique_suffix() -> str:
    """生成唯一后缀，避免重复运行导致数据冲突。"""
    return f"{int(time.time() * 1000)}{random.randint(100, 999)}"[-9:]


def log_request(method: str, path: str, payload: Any = None) -> None:
    """打印请求信息（规范：→ 表示输入）。"""
    print(f"→ 请求URL: {path}")
    print(f"→ 请求方法: {method}")
    if payload is not None:
        print(f"→ 请求参数: {json.dumps(payload, ensure_ascii=False, indent=2)}")


def log_response(response) -> dict:
    """打印响应并返回 JSON 载荷（规范：← 表示输出）。"""
    print(f"← 响应状态码: {response.status_code}")
    try:
        payload = response.json()
        print(f"← 响应数据: {json.dumps(payload, ensure_ascii=False, indent=2)}")
        return payload
    except Exception:
        print(f"← 响应文本: {response.text}")
        return {}


def api_get(client: RuoYiClient, path: str, **kwargs) -> dict:
    """发送 GET 并打印日志。"""
    log_request("GET", path, kwargs.get("params"))
    payload = log_response(client.get(path, **kwargs))
    return payload


def api_post(client: RuoYiClient, path: str, body: dict) -> dict:
    """发送 POST 并打印日志。"""
    log_request("POST", path, body)
    payload = log_response(client.post(path, json=body))
    return payload


def api_put(client: RuoYiClient, path: str, body: dict | None = None, **kwargs) -> dict:
    """发送 PUT 并打印日志。"""
    log_request("PUT", path, body or kwargs.get("params"))
    payload = log_response(client.put(path, json=body, **kwargs))
    return payload


def api_delete(client: RuoYiClient, path: str, **kwargs) -> dict:
    """发送 DELETE 并打印日志。"""
    log_request("DELETE", path, kwargs.get("params"))
    payload = log_response(client.delete(path, **kwargs))
    return payload


def assert_code_ok(payload: dict, action: str = "操作") -> None:
    """断言业务 code=200。"""
    assert payload.get("code") == 200, f"{action}失败: {payload.get('msg')}"


def api_upload(client: RuoYiClient, path: str, kb_id: str, file_path: str) -> dict:
    """multipart 上传知识库文件并打印日志。"""
    import os

    file_name = os.path.basename(file_path)
    log_request("POST", path, {"kbId": kb_id, "file": file_name})
    with open(file_path, "rb") as file_obj:
        # kbId 为 @RequestParam，file 为 multipart 字段，二者需同时传递
        response = client.upload(
            path,
            params={"kbId": str(kb_id)},
            files={"file": (file_name, file_obj, "application/octet-stream")},
        )
    return log_response(response)


def find_kb_by_name(client: RuoYiClient, name: str, attr: str | None = None) -> dict:
    """从知识库列表中按名称查找记录。"""
    params = {"attr": attr} if attr else None
    payload = api_get(client, "/rag/knowledge-base", params=params)
    assert_code_ok(payload, "知识库列表查询")
    for kb in payload.get("data") or []:
        if kb.get("name") == name:
            return kb
    raise AssertionError(f"知识库列表中未找到 name={name} 的记录")


def find_file_by_name(client: RuoYiClient, kb_id: str, file_name: str) -> dict:
    """从知识库文件列表中按文件名查找记录。"""
    payload = api_get(client, "/rag/files", params={"kbId": kb_id})
    assert_code_ok(payload, "文件列表查询")
    for row in payload.get("data") or []:
        if row.get("fileName") == file_name:
            return row
    raise AssertionError(f"文件列表中未找到 fileName={file_name} 的记录")


def parse_sse_events(response, max_events: int = 200) -> list[dict]:
    """
    解析 SSE 响应流，提取 data: 行中的 JSON 事件。

    业务说明：/ai-assistant/chat/send 返回 text/event-stream，
    每行格式为 data: {json}，type 可能为 start/chunk/done/error。
    """
    events: list[dict] = []
    for raw_line in response.iter_lines(decode_unicode=True):
        if not raw_line or not raw_line.startswith("data:"):
            continue
        payload_text = raw_line[5:].strip()
        if not payload_text:
            continue
        event = json.loads(payload_text)
        events.append(event)
        event_type = event.get("type")
        if event_type in ("done", "error") or len(events) >= max_events:
            break
    return events


def api_sse_post(
    client: RuoYiClient,
    path: str,
    body: dict,
    timeout: int = 120,
    on_start=None,
) -> list[dict]:
    """
    发送 SSE POST 请求并解析事件列表。

    on_start: 可选回调，收到 type=start 事件时传入 taskId，用于并发调用 stop 接口。
    """
    log_request("POST", path, body)
    print("→ 请求头 Accept: text/event-stream")
    client.ensure_login()
    response = client.session.post(
        f"{client.base_url}{path}",
        json=body,
        headers={"Accept": "text/event-stream"},
        stream=True,
        timeout=timeout,
    )
    print(f"← 响应状态码: {response.status_code}")
    assert response.status_code == 200, f"SSE 请求失败: HTTP {response.status_code}"

    events: list[dict] = []
    for raw_line in response.iter_lines(decode_unicode=True):
        if not raw_line or not raw_line.startswith("data:"):
            continue
        payload_text = raw_line[5:].strip()
        if not payload_text:
            continue
        event = json.loads(payload_text)
        events.append(event)
        print(f"← SSE 事件: {json.dumps(event, ensure_ascii=False)}")
        if event.get("type") == "start" and on_start:
            on_start(str(event.get("taskId")))
        if event.get("type") in ("done", "error"):
            break
    return events


def find_session_by_title(client: RuoYiClient, project_id: int | str, title: str) -> dict:
    """从会话列表中按标题查找记录。"""
    payload = api_get(client, "/ai-assistant/chat/sessions", params={"projectId": project_id})
    assert_code_ok(payload, "会话列表查询")
    for row in payload.get("data") or []:
        if row.get("title") == title:
            return row
    raise AssertionError(f"会话列表中未找到 title={title} 的记录")


def find_row_by_field(client: RuoYiClient, list_path: str, field: str, value: Any) -> dict:
    """
    从列表接口查找匹配记录。

    说明：当 projectId 过滤触发后端异常时，改为拉取分页列表后在客户端过滤。
    """
    payload = api_get(client, list_path, params={"pageNum": 1, "pageSize": 200})
    assert_code_ok(payload, "列表查询")
    rows = payload.get("rows") or []
    for row in rows:
        if row.get(field) == value:
            return row
    raise AssertionError(f"列表中未找到 {field}={value} 的记录")
