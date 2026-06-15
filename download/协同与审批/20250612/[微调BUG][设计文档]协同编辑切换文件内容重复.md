# [微调BUG][设计文档]协同编辑切换文件内容重复

## BUG来源

BUG ID: 323765710139904000

## BUG现象

1. 进入协同编辑界面，选中「成都市智慧交通系统升级项目」
2. 选中「成都市智慧交通-技术方案」文件
3. 切换到其他文件，再切回「成都市智慧交通-技术方案」
4. 文档内容自动增多/重复，每次切换均复现，属严重数据污染问题

## 根因分析

| 检查项 | 结论 |
|--------|------|
| 数据库 | `getLatestContent` 从 `bid_doc_version.content_text` 取最新版本，数据源正常 |
| 后端保存 | `saveDocument` 仅手动保存时写入，不会自动触发 |
| y-websocket | `setupWSConnection` 按 `docName` 房间持久化 Yjs 文档于服务端内存，切换离开不会清空 |
| 前端初始化顺序 | `CollabEditor.initCollab` 在 WS 同步**之前**将 `initialContent` 写入 Quill 并 `applyDelta` 到本地 Yjs |
| 二次注入 | `edit/index.vue` 的 `onEditorReady` 在 200ms/1000ms 再次 `setContent`，每次重连均执行 |
| CRDT 合并 | 切回同一 docName 时，服务端旧 Yjs 状态与本地新注入的数据库内容**合并**而非覆盖，导致内容倍增 |

**结论**：切换文件后重连同一 room 时，存在「服务端 Yjs 残留状态 + 本地数据库内容重复注入 + ready 回调强制写内容」三重叠加，Yjs CRDT 合并产生内容膨胀。

## 修改方案

### 一、数据库

**无需改表结构**。

若用户已在污染状态下点击保存，需对受影响文档执行数据修复（非代码改动）：

```sql
-- 查最新版本内容长度异常偏大的文档（示例，按实际 doc_name 调整）
SELECT doc_name, version_no, LENGTH(content_text) AS len
FROM bid_doc_version
WHERE doc_name = '{目标docName}'
ORDER BY version_no DESC;
```

可通过版本管理回滚至切换污染前的版本，或人工修正 `bid_doc_version.content_text` 后重新打开协同页。

### 二、后端

**无需修改**。不新增 Controller/Service/DAO 方法。

`getLatestContent`、`saveDocument` 逻辑保持不变。

### 三、前端修改（核心）

#### 1. CollabEditor — 调整初始化时序，避免 CRDT 合并重复

**文件**: `src/front/src/components/CollabEditor/index.vue`

**改动要点**：

1. **删除** WS 连接前对 `initialContent` 的 `dangerouslyPasteHTML` + `applyDelta`（当前约 169–190 行）
2. 创建顺序改为：`Y.Doc` → `Quill` → `WebsocketProvider` → `QuillBinding` → **监听 `provider.once('synced')`**
3. `synced` 回调中按 `initialContent` **整量替换**（非合并）：
   ```javascript
   // 伪代码：先清空 Yjs 文本再写入，避免与服务端残留状态合并
   ytext.delete(0, ytext.length)
   quill.setContents(delta, 'silent')  // 或 applyDelta 一次性写入
   ```
4. 替换完成后设 `_initializing = false`，再允许 `content-change` 上报
5. `setContent` 方法同步改为：写 Quill 前先 `ytext.delete(0, ytext.length)`，保证覆盖语义

#### 2. 协同编辑页 — 移除重复 forceSetContent

**文件**: `src/front/src/views/collaboration/edit/index.vue`

**改动要点**：

1. **删除** `onEditorReady` 中 200ms/1000ms 的 `forceSetContent` 定时逻辑（当前约 504–521 行）
2. `ready` 事件仅保留连接成功提示；内容回显完全由 CollabEditor 在 `synced` 后一次性完成
3. `doSwitchFile` / `loadFiles` 保持「先 `getDocumentContent` 再改 `currentDocName`」顺序不变

#### 3. WebSocket 服务（可选，非必须）

**文件**: `src/server/collab-ws-server/server.js`

若前端修复后仍有个别 room 残留历史脏数据，可在**最后一个客户端断开**时销毁对应 Y.Doc（需评估 y-websocket 内置 API）。**优先仅改前端**，此项作为兜底，本次可不实施。

### 四、API 层

**无需修改**。

## 数据流变化

```
修复前（切回 docA）：
  getDocumentContent(docA) → docContent（DB 正确内容）
  initCollab → 本地 applyDelta 写入 Yjs
  WS 连接 room=docA → 拉取服务端残留 Yjs 状态
  Yjs CRDT merge(本地内容, 服务端内容) → Quill 显示倍增内容
  onEditorReady 200ms/1000ms → setContent 再次写入 → 内容继续膨胀

修复后（切回 docA）：
  getDocumentContent(docA) → initialContent
  initCollab → QuillBinding 建立 → provider.synced
  synced 回调 → ytext 清空 → 一次性写入 initialContent
  Quill 显示与 DB 一致内容，不再与服务端残留状态合并
  onEditorReady 不再 forceSetContent
```

## 验证要点

1. 打开 docA → 内容正常，与 DB 最新版本一致
2. 切换到 docB → docA 内容不变（未保存时不写库）
3. 切回 docA → 内容与步骤 1 完全一致，**无自动增多**
4. 重复步骤 2–3 多次 → 内容长度稳定不变
5. docA 编辑后保存 → 切走再切回 → 显示最新保存内容，仍无重复
6. 双浏览器同 room 协同编辑 → 一方修改后另一方实时同步，切换文件不影响其他 room
