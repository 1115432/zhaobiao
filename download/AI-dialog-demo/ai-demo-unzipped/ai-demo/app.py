"""
AI Demo - Python 版本
- FastAPI 后端
- chrome-devtools MCP（stdio JSON-RPC）
- DeepSeek API 调用
"""
import asyncio
import json
import os
import sys
from pathlib import Path
from typing import Any

import httpx
import uvicorn
from fastapi import FastAPI, HTTPException
from fastapi.responses import HTMLResponse
from fastapi.staticfiles import StaticFiles
from pydantic import BaseModel

app = FastAPI(title="AI Demo")

# ─── MCP 进程管理 ────────────────────────────────────────────────

CHROME_PATH = r"C:\Program Files\Google\Chrome\Application\chrome.exe"
MCP_CMD = [
    "npx", "-y", "chrome-devtools-mcp@latest",
    "--isolated",
    "--executablePath", CHROME_PATH,
]


class McpClient:
    def __init__(self):
        self.proc: asyncio.subprocess.Process | None = None
        self._id = 0
        self.tools: list[dict] = []
        self._lock = asyncio.Lock()
        self._started = False

    def _next_id(self) -> int:
        self._id += 1
        return self._id

    async def start(self):
        if self._started:
            return
        self._started = True
        # Windows 下 npx 是 .cmd 文件，需通过 cmd /c 执行
        cmd = (["cmd", "/c"] + MCP_CMD) if sys.platform == "win32" else MCP_CMD
        self.proc = await asyncio.create_subprocess_exec(
            *cmd,
            stdin=asyncio.subprocess.PIPE,
            stdout=asyncio.subprocess.PIPE,
            stderr=asyncio.subprocess.PIPE,
        )
        # initialize 握手
        await self._send({
            "jsonrpc": "2.0", "id": self._next_id(), "method": "initialize",
            "params": {
                "protocolVersion": "2024-11-05",
                "capabilities": {},
                "clientInfo": {"name": "ai-demo-python", "version": "1.0"},
            },
        })
        await self._recv()  # 读取 initialize 响应
        # notifications/initialized
        await self._send({"jsonrpc": "2.0", "method": "notifications/initialized", "params": {}})
        # 获取工具列表
        resp = await self._call("tools/list", {})
        self.tools = resp.get("tools", [])
        print(f"[MCP] 已启动，获取到 {len(self.tools)} 个工具", flush=True)

    async def _send(self, obj: dict):
        data = (json.dumps(obj) + "\n").encode()
        self.proc.stdin.write(data)
        await self.proc.stdin.drain()

    async def _recv(self) -> dict:
        while True:
            line = await asyncio.wait_for(self.proc.stdout.readline(), timeout=30)
            if not line:
                raise RuntimeError("MCP 进程已关闭")
            text = line.decode().strip()
            if text:
                return json.loads(text)

    async def _call(self, method: str, params: dict) -> dict:
        async with self._lock:
            req_id = self._next_id()
            await self._send({"jsonrpc": "2.0", "id": req_id, "method": method, "params": params})
            resp = await self._recv()
        if "error" in resp:
            raise RuntimeError(f"MCP 错误: {resp['error']}")
        return resp.get("result", {})

    async def call_tool(self, name: str, arguments: dict) -> str:
        result = await self._call("tools/call", {"name": name, "arguments": arguments})
        content = result.get("content", [])
        parts = []
        for c in content:
            if isinstance(c, dict):
                t = c.get("type", "")
                if t == "text":
                    parts.append(c.get("text", ""))
                else:
                    parts.append(json.dumps(c))
            else:
                parts.append(str(c))
        return "\n".join(parts) if parts else json.dumps(result)

    def get_tool_defs(self) -> list[dict]:
        return [
            {
                "type": "function",
                "function": {
                    "name": t["name"],
                    "description": t.get("description", ""),
                    "parameters": t.get("inputSchema", {"type": "object", "properties": {}, "required": []}),
                },
            }
            for t in self.tools
        ]


mcp = McpClient()


@app.on_event("startup")
async def startup():
    try:
        await mcp.start()
    except Exception as e:
        print(f"[MCP] 启动失败: {e}", flush=True)


# ─── API 模型 ─────────────────────────────────────────────────────

class Message(BaseModel):
    role: str
    content: str


class ChatRequest(BaseModel):
    messages: list[dict]
    api_key: str
    base_url: str = "https://api.deepseek.com"
    model: str = "deepseek-chat"
    temperature: float = 0.7
    max_tokens: int = 4096


class ChatResponse(BaseModel):
    role: str
    content: str
    tool_calls: list[dict] = []


# ─── 路由 ─────────────────────────────────────────────────────────

@app.get("/", response_class=HTMLResponse)
async def index():
    html_path = Path(__file__).parent / "chat.html"
    return HTMLResponse(html_path.read_text(encoding="utf-8"))


@app.get("/api/tools")
async def get_tools():
    return {"tools": mcp.tools, "count": len(mcp.tools)}


@app.post("/api/chat")
async def chat(req: ChatRequest):
    """
    多轮对话入口。自动处理 tool_call 循环（最多 6 轮）。
    返回完整对话历史（含工具调用结果）。
    """
    if not req.api_key.strip():
        raise HTTPException(400, "请提供 API Key")

    headers = {
        "Content-Type": "application/json",
        "Authorization": f"Bearer {req.api_key.strip()}",
    }
    base = req.base_url.rstrip("/")
    tool_defs = mcp.get_tool_defs()
    messages = list(req.messages)
    api_delta: list[dict] = []     # API格式增量（含tool_call_id）
    display_delta: list[dict] = [] # 展示用增量

    async with httpx.AsyncClient(timeout=1200) as client:
        for _ in range(200):
            payload: dict[str, Any] = {
                "model": req.model,
                "messages": messages,
                "temperature": req.temperature,
                "max_tokens": req.max_tokens,
            }
            if tool_defs:
                payload["tools"] = tool_defs
                payload["tool_choice"] = "auto"

            resp = await client.post(f"{base}/chat/completions", headers=headers, json=payload)
            data = resp.json()
            if not resp.is_success:
                raise HTTPException(500, data.get("error", {}).get("message", f"HTTP {resp.status_code}"))

            msg = data["choices"][0]["message"]
            tool_calls = msg.get("tool_calls") or []

            if not tool_calls:
                # 最终文字回复
                api_delta.append({"role": "assistant", "content": msg.get("content", "")})
                display_delta.append({"role": "assistant", "content": msg.get("content", "")})
                return {"api_delta": api_delta, "display_messages": display_delta, "done": True}

            # 有工具调用 - 加入 API 历史
            assistant_api_msg = {
                "role": "assistant",
                "content": msg.get("content") or "",
                "tool_calls": tool_calls,
            }
            messages.append(assistant_api_msg)
            api_delta.append(assistant_api_msg)
            display_delta.append({
                "role": "assistant",
                "content": msg.get("content") or "正在调用工具...",
                "tool_calls": [{"name": c["function"]["name"]} for c in tool_calls],
            })

            # 执行每个工具
            for tc in tool_calls:
                name = tc["function"]["name"]
                try:
                    args = json.loads(tc["function"].get("arguments") or "{}")
                    result = await mcp.call_tool(name, args)
                except Exception as e:
                    result = f"工具执行失败: {e}"

                tool_api_msg = {"role": "tool", "tool_call_id": tc["id"], "content": result}
                messages.append(tool_api_msg)
                api_delta.append(tool_api_msg)
                display_delta.append({"role": "tool", "content": result, "tool_name": name})

    raise HTTPException(500, "工具调用轮次超限")


@app.get("/api/mcp/restart")
async def restart_mcp():
    global mcp
    if mcp.proc:
        try:
            mcp.proc.terminate()
        except Exception:
            pass
    mcp = McpClient()
    try:
        await mcp.start()
        return {"ok": True, "tools": len(mcp.tools)}
    except Exception as e:
        return {"ok": False, "error": str(e)}


if __name__ == "__main__":
    uvicorn.run("app:app", host="0.0.0.0", port=8300, reload=False)
