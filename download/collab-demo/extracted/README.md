# 协同编辑 Demo — 代码抽取说明文档

## 一、抽取概述

| 项目 | 说明 |
|------|------|
| 功能名称 | 协同编辑（Quill + Yjs + y-websocket） |
| 抽取来源 | `src/demo/` 目录 |
| 抽取范围 | 前端（collab-client）、后端（collab-server）、数据库DDL |
| 抽取时间 | 2026-06-04 |

## 二、目录结构

```
协同编辑Demo/
├── collab-server/                 # 后端：y-websocket 协同服务器
│   ├── package.json               # 依赖声明
│   └── server.js                  # 服务入口（端口 1234）
├── collab-client/                 # 前端：协同编辑页面
│   ├── package.json               # 依赖声明
│   ├── vite.config.js             # Vite 配置（端口 8090）
│   ├── index.html                 # 入口 HTML
│   └── src/
│       ├── main.js                # 启动入口
│       ├── app.js                 # 核心逻辑（Yjs/Quill/WebSocket）
│       └── style.css              # 样式
├── database/
│   └── collab-ddl.sql             # MySQL 持久化 DDL
└── README.md                      # 本说明文档
```

## 三、技术栈与版本

| 组件 | 版本 | 作用 |
|------|------|------|
| Quill | 1.3.7 | 富文本编辑器（**必须此版本，不兼容 2.0**） |
| Yjs | ^13.6.18 | CRDT 协同引擎 |
| y-quill | ^0.1.5 | Quill ↔ Yjs 双向绑定 |
| y-websocket | ^2.0.4 | WebSocket 传输层 |
| ws | ^8.18.0 | Node.js WebSocket 服务端 |
| lib0 | ^0.2.94 | Yjs 工具库 |
| Vite | ^5.4.0 | 前端构建工具 |

## 四、使用说明

### 4.1 环境要求

- Node.js >= 16
- npm >= 8
- （生产环境）MySQL >= 5.7

### 4.2 启动后端

```bash
cd collab-server
npm install
npm start
```

看到 `[启动] y-websocket 协同服务器运行在 ws://localhost:1234` 即成功。

可通过环境变量 `COLLAB_PORT` 自定义端口：
```bash
COLLAB_PORT=5678 npm start
```

### 4.3 启动前端

```bash
cd collab-client
npm install
npm run dev
```

浏览器访问 `http://localhost:8090`。

### 4.4 配置 WebSocket 地址

前端 WebSocket 地址通过环境变量配置，在项目根目录创建 `.env` 文件：

```
VITE_WS_URL=ws://your-server-host:1234
```

不配置时默认连接 `ws://localhost:1234`。

### 4.5 多人协同测试

1. 打开第一个浏览器标签页，用户名填"张伟"
2. 再开一个标签页（或无痕模式），用户名填"李娜"
3. 两个标签页同时编辑，观察实时同步效果

## 五、DDL 说明

文件：`database/collab-ddl.sql`

| 表名 | 用途 |
|------|------|
| `collab_document` | 协同文档元数据 |
| `collab_document_snapshot` | Yjs 文档快照（二进制，全量） |
| `collab_document_update` | Yjs 增量更新日志（断线重连增量同步） |
| `collab_comment` | 协同批注/评论 |
| `collab_online_member` | 在线成员记录（心跳维护） |

> **注意**：Demo 阶段使用内存存储，重启后文档丢失。DDL 为生产环境 MySQL 持久化方案，需配合 Hocuspocus Database Extension 或自定义持久化逻辑使用。

## 六、功能清单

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

## 七、注意事项

1. **Quill 版本**：必须使用 1.3.7，y-quill 不兼容 Quill 2.0
2. **CDN 加载**：Demo 用 npm 安装，生产环境建议打包优化
3. **鉴权**：Demo 阶段用用户名作为 token，生产环境需对接 Spring Boot JWT
4. **持久化**：Demo 用内存存储，重启后文档丢失，生产环境需接入数据库
5. **敏感信息**：已移除原始代码中的内网 IP 地址，改为环境变量配置
6. **端口配置**：后端端口通过 `COLLAB_PORT` 环境变量配置，前端通过 `VITE_WS_URL` 配置

## 八、代码格式

- **前端**：ES Module（import/export），Vite 构建，CSS 独立文件
- **后端**：CommonJS（require），Node.js 原生运行
- **数据库**：MySQL DDL，utf8mb4 字符集，InnoDB 引擎

## 九、抽取来源及范围

| 来源路径 | 抽取内容 | 变更说明 |
|----------|----------|----------|
| `src/demo/collab-server/server.js` | 后端服务 | 端口改为环境变量 `COLLAB_PORT` |
| `src/demo/collab-server/package.json` | 后端依赖 | 无变更 |
| `src/demo/collab-client/` | 前端全部代码 | WebSocket 地址改为环境变量 `VITE_WS_URL` |
| `src/demo/README.md` | 原始说明 | 内容整合到本文档 |
| — | `database/collab-ddl.sql` | 新增：MySQL 持久化 DDL |
