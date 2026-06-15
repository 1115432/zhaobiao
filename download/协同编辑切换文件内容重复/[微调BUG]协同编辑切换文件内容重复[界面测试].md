# [微调BUG]协同编辑切换文件内容重复[界面测试]

## 测试环境

| 项 | 值 |
|---|---|
| BUG ID | 323765710139904000 |
| 前端地址 | http://localhost:80（或项目实际前端端口） |
| 后端地址 | http://localhost:8080 |
| WebSocket | ws://localhost:1234 |
| 测试页面 | 协同编辑 `/collaboration/edit` |
| 数据库 | MySQL，文档版本表 `bid_doc_version`，协同文档表 `bid_collab_document` |

## 前置条件

1. 启动 MySQL、后端 Java 服务、前端 dev 服务、`collab-ws-server`（端口 1234）
2. 使用账号 admin 登录
3. 数据库中存在项目 **成都市智慧交通系统升级项目**，且有关联文档 **成都市智慧交通-技术方案**（记 docName = `D_TRAFFIC_TECH`）
4. 确认 `bid_doc_version` 中该 docName 有有效内容，记录切换前长度：

```sql
SELECT doc_name, version_no, LENGTH(content_text) AS content_len, LEFT(content_text, 80) AS preview
FROM bid_doc_version
WHERE doc_name = 'D_TRAFFIC_TECH'
ORDER BY version_no DESC
LIMIT 1;
```

5. 另备同一项目下第二个文档 **成都市智慧交通-商务方案**（记 docName = `D_TRAFFIC_BIZ`）

---

## 用例 TC-01：首次打开文档内容正常

### 目的
验证进入协同编辑后，编辑器内容与数据库最新版本一致。

### 操作步骤

1. 登录系统，点击左侧菜单 **协同管理 → 协同编辑**
2. 项目下拉框选择 **成都市智慧交通系统升级项目**
3. 文件下拉框选择 **成都市智慧交通-技术方案**
4. 等待编辑器右上角显示 **「已连接 - 实时协同中」**
5. 观察编辑器正文内容与 TC 前置 SQL 中 `preview` 字段一致
6. 在浏览器控制台执行（或通过编辑器 API）记录当前 HTML 长度 `len1`

### 验证目标

| 位置 | 预期 |
|---|---|
| 编辑器正文 | 与 DB `content_text` 语义一致，无空白/乱码 |
| 内容长度 | `len1` ≈ SQL 中 `content_len`（HTML 标签会有小幅差异，但不应成倍增大） |
| 未保存提示 | 无「有未保存修改」提示 |

### 数据库验证

```sql
SELECT COUNT(*) AS version_cnt, MAX(version_no) AS max_ver
FROM bid_doc_version WHERE doc_name = 'D_TRAFFIC_TECH';
```

**预期**：仅打开页面不保存，`version_cnt` 与 `max_ver` 不变。

---

## 用例 TC-02：切换文件再切回，内容不倍增（核心 BUG）

### 目的
复现 BUG 场景：切换文件后再次切回，文档不应自动增多。

### 操作步骤

1. 延续 TC-01，当前文档为 **成都市智慧交通-技术方案**，记录内容长度 `len1`
2. 文件下拉框切换到 **成都市智慧交通-商务方案**
3. 等待新文档加载完成（编辑器显示商务方案内容）
4. 文件下拉框再次切换回 **成都市智慧交通-技术方案**
5. 等待 **「已连接 - 实时协同中」** 及 `ready` 提示
6. 记录切回后 HTML 长度 `len2`
7. **重复步骤 2–6 共 3 次**，每次记录长度 `len3`、`len4`

### 验证目标

| 检查项 | 预期 |
|---|---|
| `len2` | 与 `len1` 相同或差异在 HTML 格式化范围内（**不得接近 2×len1**） |
| `len3`、`len4` | 与 `len1` 保持稳定，不随切换次数递增 |
| 正文肉眼观察 | 无整段重复段落、无内容翻倍 |
| 未保存提示 | 未编辑时不出现未保存标记 |

### 数据库验证

```sql
-- 切换文件未点保存，版本表不应新增行
SELECT doc_name, version_no, LENGTH(content_text) AS content_len
FROM bid_doc_version
WHERE doc_name = 'D_TRAFFIC_TECH'
ORDER BY version_no DESC;
```

**预期**：`version_no` 最高值与 TC-01 一致；`content_len` 未被切换操作污染。

---

## 用例 TC-03：编辑保存后切换，回显最新内容且无重复

### 目的
验证保存后切换再切回，显示最新保存内容且仍无倍增。

### 操作步骤

1. 打开 **成都市智慧交通-技术方案**
2. 在编辑器末尾追加一行测试文字：`【TC03测试标记】`
3. 点击工具栏 **保存** 按钮
4. 等待提示 **「文档已保存」**
5. 切换到 **成都市智慧交通-商务方案**
6. 再切回 **成都市智慧交通-技术方案**
7. 确认编辑器末尾仍含 `【TC03测试标记】`，且全文无重复段落

### 验证目标

| 位置 | 预期 |
|---|---|
| 编辑器 | 含且仅含一处 `【TC03测试标记】` |
| 未保存提示 | 切回后无未保存标记 |
| 内容长度 | 较 TC-01 的 `len1` 仅增加测试标记长度，非倍增 |

### 数据库验证

```sql
SELECT version_no, LENGTH(content_text) AS content_len,
       content_text LIKE '%【TC03测试标记】%' AS has_marker
FROM bid_doc_version
WHERE doc_name = 'D_TRAFFIC_TECH'
ORDER BY version_no DESC
LIMIT 1;
```

**预期**：`has_marker = 1`；`version_no` 比 TC-01 增加 1（保存产生新版本）；`content_len` 合理增长。

---

## 用例 TC-04：未保存切换（不保存）不污染数据库

### 目的
验证切换时选择「不保存」，数据库不被错误写入倍增内容。

### 操作步骤

1. 打开 **成都市智慧交通-技术方案**，记录 DB 最新 `version_no = V0`
2. 在编辑器中输入一段明显新内容（不保存）：`【TC04未保存内容】`
3. 切换到 **成都市智慧交通-商务方案**，弹窗选 **不保存**
4. 再切回 **成都市智慧交通-技术方案**，弹窗选 **不保存**（若有）
5. 观察编辑器：**不应**出现 TC04 输入内容（因未保存）
6. 内容长度应与 TC-01 一致，无倍增

### 验证目标

| 检查项 | 预期 |
|---|---|
| 编辑器 | 不含 `【TC04未保存内容】` |
| 内容长度 | 与 TC-01 一致 |

### 数据库验证

```sql
SELECT MAX(version_no) AS max_ver FROM bid_doc_version WHERE doc_name = 'D_TRAFFIC_TECH';
```

**预期**：`max_ver = V0`，未保存切换不产生新版本。

---

## 用例 TC-05：双用户协同不受修复影响

### 目的
验证整量覆盖修复后，同 room 双用户实时协同仍正常。

### 操作步骤

1. **账号A** 打开 **成都市智慧交通-技术方案**
2. **账号B**（无痕窗口）打开同一项目同一文件
3. 账号A 输入 `【A协同测试】` 并等待 2 秒
4. 账号B 观察是否实时出现该文字
5. 账号B 输入 `【B协同测试】`，账号A 观察是否实时出现
6. 双方各自切换到 **商务方案** 再切回 **技术方案**
7. 确认双方编辑器内容一致，且含 A、B 测试文字各一处，无倍增

### 验证目标

| 观察方 | 预期 |
|---|---|
| 实时同步 | 一方输入后 2 秒内另一方可见 |
| 切换后 | 双方内容一致，无重复段落 |
| 在线人数 | 双方均显示 2 人在线（Awareness 功能不受影响） |

### 数据库验证

仅当任一方点击保存后验证：

```sql
SELECT content_text LIKE '%【A协同测试】%' AND content_text LIKE '%【B协同测试】%' AS both_present
FROM bid_doc_version
WHERE doc_name = 'D_TRAFFIC_TECH'
ORDER BY version_no DESC LIMIT 1;
```

**预期**：保存后 `both_present = 1`；各标记在库中仅出现一次。

---

## 用例 TC-06：离线模式兜底（WebSocket 不可用）

### 目的
验证 WS 连接失败时，5 秒离线降级仍能用 DB 内容覆盖，不出现空文档或倍增。

### 操作步骤

1. 停止 `collab-ws-server` 服务
2. 刷新协同编辑页，选择 **成都市智慧交通-技术方案**
3. 等待 5 秒，观察状态变为 **「离线编辑模式」**
4. 确认编辑器仍显示 DB 中正确内容（与 TC-01 一致）
5. 切换到 **商务方案** 再切回 **技术方案**
6. 确认内容仍正常，无倍增
7. 恢复 `collab-ws-server`

### 验证目标

| 检查项 | 预期 |
|---|---|
| 离线状态 | 5 秒后显示「离线编辑模式」 |
| 内容 | 与 DB 一致，非空、非倍增 |
| 切换 | 离线模式下切换仍可用 DB 内容覆盖 |

### 数据库验证

同 TC-02，切换不产生新版本。

---

## 测试数据清理（可选）

TC-03/TC-05 若写入测试标记且需还原，可通过版本管理页面回滚至测试前版本，或：

```sql
-- 仅在测试环境执行，生产禁止
-- 回滚至指定 version_no 的内容需通过系统版本管理功能操作
```
