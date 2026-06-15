# [微调BUG][设计文档]协同编辑在线人数显示修复

## BUG来源

BUG ID: 323749272452812800

## BUG现象（4项）

1. 已连接-实时协同中，底部状态栏显示「0人在线协同」
2. 工具栏文件选择右侧显示「在线：0人」
3. 需确认 0 是否为写死静态值
4. 需按真实在线逻辑动态更新人数

## 根因分析

| 检查项 | 结论 |
|--------|------|
| 是否写死 0 | **否**。UI 绑定 `onlineMembers.length`，数组为空时显示 0 |
| 数据来源 | `edit/index.vue` 通过 `listOnlineMembers(docName)` 拉取 |
| 后端实现 | `CollabEditServiceImpl.listOnlineMembers()` **固定返回空列表**（TODO 占位） |
| 前端协同层 | `CollabEditor` 已建立 WebSocket，但**未设置 Yjs Awareness 用户信息**，也未监听 awareness 变化 |
| 设计规范 | 详细设计 6.4 规定在线成员应通过 **Awareness 状态同步**，非数据库/HTTP 接口 |

**结论**：WebSocket 已连通，在线人数数据源选错（用了空实现的后端接口），且 CollabEditor 缺少 Demo 中已有的 awareness 逻辑。

## 修改方案

### 一、数据库

**无需修改**。在线状态为 WebSocket 会话级 ephemeral 数据，不落库。

### 二、后端

**无需修改**。不新增 Controller/Service/DAO 方法。

`listOnlineMembers` 保持现状或仅补充注释说明「在线成员由前端 Yjs Awareness 维护，本接口暂不使用」。

### 三、前端修改（核心）

#### 1. CollabEditor 组件 — 接入 Awareness

**文件**: `src/front/src/components/CollabEditor/index.vue`

**改动要点**：

1. WebSocket 连接成功后，调用：
   ```javascript
   provider.awareness.setLocalStateField('user', {
     name: this.$store.getters.nickName || this.$store.getters.name || '当前用户',
     color: getUserColor(name)  // 复用现有颜色算法
   })
   ```
2. 监听 `provider.awareness.on('change', this.emitOnlineMembers)`
3. 新增 `emitOnlineMembers()`：遍历 `provider.awareness.getStates()`，收集 `state.user.name`，去重后 `$emit('members-change', names)`
4. 在 `destroyCollab()` 中移除 awareness 监听

#### 2. 协同编辑页 — 改用 Awareness 数据

**文件**: `src/front/src/views/collaboration/edit/index.vue`

**改动要点**：

1. `<collab-editor>` 增加 `@members-change="onMembersChange"`
2. 新增方法：`onMembersChange(names) { this.onlineMembers = names }`
3. **删除**以下对 `listOnlineMembers` 的调用（避免空数组覆盖 awareness 数据）：
   - `loadCollabData()` 中 Promise.all 的一项
   - `loadCollabDataOnly()` 中 Promise.all 的一项
   - `onConnectionChange()` 中连接成功后的调用
4. 底部状态栏、CollabToolbar、在线成员面板继续绑定 `onlineMembers`，无需改模板

#### 3. API 层（可选）

**文件**: `src/front/src/api/collaboration/index.js`

保留 `listOnlineMembers` 定义，暂不删除；协同页不再调用即可。

### 四、WebSocket 服务

**无需修改**。`collab-ws-server/server.js` 已通过 y-websocket 内置 awareness 协议转发状态。

## 数据流变化

```
修复前：
  CollabEditor 连接 WS → status=connected
  edit/index.vue → GET /collaboration/member/online/{docName}
  后端 listOnlineMembers → return []
  onlineMembers=[] → 工具栏「0人」+ 底部「0人在线协同」

修复后：
  CollabEditor 连接 WS → setLocalStateField('user', {name, color})
  同 room 其他客户端 awareness 同步 → awareness.on('change')
  emitOnlineMembers → members-change(['张三','李四'])
  edit/index.vue.onMembersChange → onlineMembers=['张三','李四']
  工具栏「2人」+ 底部「2人在线协同」+ 在线成员面板实时更新
```

## 验证要点

1. 单用户打开协同编辑 → 显示「1人在线协同」，头像为当前登录用户
2. 两浏览器/两账号打开同一 docName → 双方均显示 2 人，成员列表含对方昵称
3. 关闭其中一个标签页 → 对方人数降为 1（awareness 超时移除）
4. WebSocket 断开 → 人数清空或显示 0，与连接状态一致
