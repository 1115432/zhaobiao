# 协同编辑 Demo — Quill + Yjs + Hocuspocus

## 技术栈

| 组件 | 版本 | 作用 |
|------|------|------|
| Quill | 1.3.7 | 富文本编辑器 |
| Yjs | 13.x | CRDT 协同引擎 |
| y-quill | 0.1.x | Quill ↔ Yjs 绑定 |
| y-websocket | 2.x | WebSocket 传输层 |
| Hocuspocus Server | 2.x | 协同后端（Node.js） |

## 目录结构

```
src/demo/
├── collab-server/          # Hocuspocus 协同服务器
│   ├── package.json
│   └── server.js           # 服务入口（端口 1234）
├── collab-client/          # 前端协同编辑页面
│   ├── package.json
│   └── index.html          # 单页 Demo（端口 8090）
└── README.md
```

## 启动步骤

### 1. 启动 Hocuspocus 协同服务器

```bash
cd src/demo/collab-server
npm install
npm start
```

看到 `[启动] Hocuspocus协同服务器运行在端口 1234` 即成功。

### 2. 启动前端页面

```bash
cd src/demo/collab-client
npm install
npm start
```

浏览器自动打开 `http://localhost:8090`。

### 3. 多人协同测试

1. 打开第一个浏览器标签页，用户名填"张伟"
2. 再开一个标签页（或无痕模式），用户名填"李娜"
3. 两个标签页同时编辑，观察实时同步效果：
   - 文字内容实时同步
   - 在线头像栏显示多人
   - 在线成员面板显示用户列表
   - 连接状态显示"已连接"

## 功能清单

- [x] 多人实时协同编辑（CRDT 无冲突）
- [x] 在线状态感知（Awareness）
- [x] 协同光标（QuillBinding 内置）
- [x] 评论批注面板
- [x] 在线成员面板
- [x] 连接状态指示
- [x] 文档切换
- [ ] 批注锚定到文档位置（需自定义 Blot）
- [ ] 版本管理（需 Yjs 快照 + diff）
- [ ] 审批流程联动（需对接 Spring Boot）
- [ ] MySQL 持久化（需 Hocuspocus Database Extension）

## 注意事项

1. **Quill 版本**：必须使用 1.3.7，y-quill 不兼容 Quill 2.0
2. **CDN 加载**：Demo 用 jsdelivr CDN 加载 Yjs 系列包，生产环境建议 npm 安装打包
3. **鉴权**：Demo 阶段用用户名作为 token，生产环境需对接 Spring Boot JWT
4. **持久化**：Demo 用内存存储，重启后文档丢失，生产环境需接入数据库
