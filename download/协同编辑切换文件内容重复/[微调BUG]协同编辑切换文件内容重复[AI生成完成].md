# [微调BUG]协同编辑切换文件内容重复[AI生成完成]

## BUG 信息

| 项 | 内容 |
|---|---|
| BUG ID | 323765710139904000 |
| 现象 | 进入协同编辑，选中「成都市智慧交通-技术方案」后切换其他文件再切回，文档内容自动增多/重复，每次切换均复现 |
| 根因 | WS 连接前本地注入 DB 内容 + 服务端 Yjs room 残留状态 CRDT 合并 + onEditorReady 200ms/1000ms 重复 forceSetContent 三重叠加 |

## 修改文件

| 文件 | 改动说明 |
|---|---|
| `src/front/src/components/CollabEditor/index.vue` | 删除 WS 连接前 initialContent 注入；监听 `provider.sync` 后 `applyContentOverlay` 整量覆盖；`setContent` 改为覆盖语义；离线超时兜底写入 |
| `src/front/src/views/collaboration/edit/index.vue` | 删除 `onEditorReady` 中 200ms/1000ms `forceSetContent` 定时逻辑 |

## 技术方案

```
修复前：getDocumentContent → 本地 applyDelta → WS 拉 room 残留 → CRDT merge → forceSetContent 再次写入 → 内容倍增
修复后：getDocumentContent → initialContent → WS sync → ytext 清空 → setContents(DB) → 显示与 DB 一致
```

## 数据库 / 后端

无需修改。若用户已在污染状态下保存，需通过版本管理回滚 `bid_doc_version` 或人工修正 `content_text`。

## 编译情况

仅修改前端 Vue 组件，未执行 `mvn install`。

## find-bugs 审查结论

**已审查文件**：CollabEditor/index.vue、edit/index.vue

| 检查项 | 结论 |
|---|---|
| XSS | 内容来自后端 getDocumentContent，Quill 渲染，无新增 XSS 风险 |
| 认证授权 | 无变更 |
| 内存泄漏 | `destroyCollab` 已解绑 sync / awareness 监听 |
| 业务逻辑 | `_contentApplied` 防重复覆盖；离线 5s 超时兜底写入 DB 内容 |
| 竞态 | sync 与离线超时均调 `finishInitialization`，`_contentApplied` 保证只执行一次 |

**无 Critical/High 级别问题。**

## 技术经理检查

- 方案与设计文档 `[微调BUG][设计文档]协同编辑切换文件内容重复` 一致
- 未改后端接口与数据库表
- 保留 Yjs 协同能力，仅调整初始化时序与覆盖语义

## 产品经理检查

- 修复 BUG 描述：切换文件后内容不再自动增多
- 保存后切回仍显示最新保存内容
- 双用户协同编辑不受影响（同 room 实时同步仍走 Yjs）

## 测试文档

界面测试用例：`[微调BUG]协同编辑切换文件内容重复[界面测试].md`

## 验证要点

1. 打开 docA → 内容与 DB 最新版本一致
2. 切到 docB 再切回 docA → 内容长度不变，无倍增
3. 重复切换多次 → 内容稳定
4. docA 编辑保存 → 切走再切回 → 显示最新保存内容
5. 双浏览器同 room → 一方修改另一方实时同步
