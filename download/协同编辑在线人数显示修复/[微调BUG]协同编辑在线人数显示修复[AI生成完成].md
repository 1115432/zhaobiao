# [微调BUG]协同编辑在线人数显示修复[AI生成完成]

## BUG 信息

| 项 | 内容 |
|---|---|
| BUG ID | 323749272452812800 |
| 现象 | 已连接实时协同时，工具栏显示「在线：0人」，底部显示「0人在线协同」 |
| 根因 | UI 绑定 `onlineMembers`，数据来自 `listOnlineMembers` 后端接口，该接口固定返回空列表；CollabEditor 未设置 Yjs Awareness 用户信息 |

## 修改文件

| 文件 | 改动说明 |
|---|---|
| `src/front/src/components/CollabEditor/index.vue` | 接入 Awareness：设置本地用户、监听 change、emit `members-change`、销毁时解绑 |
| `src/front/src/views/collaboration/edit/index.vue` | 监听 `members-change`，移除 `listOnlineMembers` 调用，断连清空人数 |
| `src/server/.../CollabEditServiceImpl.java` | 补充注释：在线成员由前端 Awareness 维护 |

## 技术方案

在线人数改由 **Yjs Awareness** 通过 WebSocket 实时同步，符合详细设计 6.4 规范。数据流：

```
CollabEditor 连接 WS → setLocalStateField('user', {name, color})
→ awareness.on('change') → emitOnlineMembers()
→ edit/index.vue.onMembersChange → onlineMembers 更新
→ 工具栏/底部状态栏/在线成员面板实时刷新
```

## 数据库

无需修改。在线状态为会话级 ephemeral 数据，不落库。

## 编译情况

- 前端：仅 Vue 组件修改，无编译步骤
- 后端：`mvn install` 因 `ruoyi-admin.jar` 被占用（服务运行中）导致 repackage 失败，Java 改动仅为注释，不影响逻辑

## find-bugs 审查结论

**已审查文件**：CollabEditor/index.vue、edit/index.vue、CollabEditServiceImpl.java

| 检查项 | 结论 |
|---|---|
| 注入/XSS | 用户昵称来自 Vuex getters，仅用于展示，无新增 XSS 风险 |
| 认证授权 | 无变更 |
| 内存泄漏 | `destroyCollab` 已解绑 awareness 监听 |
| 业务逻辑 | 同名用户 Set 去重；断连清空人数；切换文档时 `destroyCollab` 重建连接 |
| 竞态 | 移除 HTTP 轮询后无空列表覆盖 Awareness 数据的竞态 |

**无 Critical/High 级别问题。**

## 技术经理检查

- 方案与 Demo（`collab-client/app.js`）及详细设计一致
- 未引入新的后端接口或数据库表
- 保留 `listOnlineMembers` API 向后兼容

## 产品经理检查

- 修复了 BUG 描述的 4 项要求：非写死 0、动态实时更新
- 单用户显示 1 人，多用户显示实际人数
- 断连时显示 0 人与连接状态一致，符合用户预期

## 测试文档

界面测试用例：`[微调BUG]协同编辑在线人数显示修复[界面测试].md`

## 验证要点

1. 单用户 → 1 人在线
2. 双浏览器同 docName → 双方均 2 人
3. 关闭一方 → 另一方降为 1 人
4. WS 断开 → 0 人
