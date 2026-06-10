# [静态前端] AI智能助手 - AI对话面板与圆形样式修复

## 一、任务概述

在「HTML转为前端」任务中，通过 Chrome DevTools 打开原型并对照 MCP 完整版招标文件解析 HTML，发现 **AI 对话框头像圆形变形**、**投标文件生成页 AI 助手图标缺失圆形底**、**智能检查页评分环角度写死** 三类问题，已在 Vue 前端与本地 HTML 原型中修复。

**需求范围**：AI智能助手-子  
**关联路由**：`/ai-assistant/parse`、`/ai-assistant/generate`、`/ai-assistant/check`

---

## 二、问题与修复

| 位置 | 问题 | 修复方式 |
|------|------|----------|
| AI 对话面板 `.cmsg-av` | 26px 圆形容纳「AI」两字易被 flex 挤压成椭圆 | 改为 28px + `min-width/min-height` + `overflow:hidden` + 字号 9px |
| 投标文件生成 `.aip-icon` | 仅图标着色，缺少原型橙色圆形底 | 增加 22px 圆形背景容器包裹图标 |
| 文件智能检查 `.score-circle` | `conic-gradient` 固定 295deg，与分数不同步 | 抽取 `ScoreCircle` 组件，按 score×3.6° 动态计算 |

---

## 三、开发文件清单

| 文件路径 | 类型 | 说明 |
|---------|------|------|
| `src/front/src/mock/ai-assistant-chat.js` | Mock | 5 条对话消息、历史记录、模型列表、模拟回复 |
| `src/front/src/views/ai-assistant/components/AiChatPanel.vue` | 组件 | 右侧 AI 对话/历史面板，圆形头像已修复 |
| `src/front/src/views/ai-assistant/components/ScoreCircle.vue` | 组件 | 动态环形评分圆 |
| `src/front/src/views/ai-assistant/parse/index.vue` | 页面 | 集成 AiChatPanel + 折叠按钮 |
| `src/front/src/views/ai-assistant/generate/index.vue` | 页面 | 修复 aip-icon 圆形样式 |
| `src/front/src/views/ai-assistant/check/index.vue` | 页面 | 使用 ScoreCircle 替代硬编码环 |
| `AI智能助手PC端/售前原型-招标文件解析.html` | 原型 | 同步 MCP 完整版并修复 `.cmsg-av` 圆形 CSS |
| `AI智能助手PC端/售前原型-投标文件生成.html` | 原型 | 从 MCP 同步完整版 |

---

## 四、开发逻辑

1. **AiChatPanel**：对齐原型 `ai-chat-panel` 结构（模型选择、对话/历史 Tab、消息气泡、输入区）；Mock 驱动，后端未开发。
2. **parse 页布局**：`parse-main-wrap` = 左侧解析区 + 右侧可折叠 AI 面板；PageHeader 增加「AI 助手 ◀/▶」切换。
3. **圆形修复原则**：所有圆形元素统一加 `min-width/min-height`、`flex-shrink:0`、`box-sizing:border-box`，防止 flex 布局挤压。
4. **保留 merge**：不改动已有解析列表、上传、详情 Tab、生成步骤条等已实现能力。

---

## 五、编译验证

```bash
cd src/front
npm run build:prod
```

**结果**：编译成功（exit 0），无错误。

---

## 六、Mock 数据摘要

- 对话消息 5 条（废标分析、商务评分等场景）
- 历史对话 3 条
- 大模型选项 3 个（DeepSeek-V3 / GLM-4-Flash / Kimi-Latest）
