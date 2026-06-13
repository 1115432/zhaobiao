# [TASK-004] 招标文件解析优化升级 - 前后端对接报告

## 一、对接概述

本次对接将前端静态 Mock 数据切换为后端真实 API 数据，涉及4张解析结果表（招标基础信息、实质性条款、商务资质要求、商务评分细则）的数据来源替换。

- **对接时间**：2026-05-07
- **对接范围**：front 前端工程
- **核心接口**：`GET /api/project-detail/{id}`

---

## 二、修改文件清单

| 文件 | 修改内容 |
|------|----------|
| `front/src/api/docApi.js` | 新增 `getProjectDetail(projectId)` 方法 |
| `front/src/components/ProjectList.vue` | 移除 Mock 数据导入；展开项目时调用 `getProjectDetail`；更新 tabs 条数统计；移除 4 个 Mock 数据获取函数 |
| `front/src/components/BasicInfoTab.vue` | 来源字段从 `info.sources.xxx` 改为 `info.sourceXxx`（对齐 API 字段） |
| `front/src/components/ClauseTab.vue` | 字段名全部对齐 API（`clauseNo/clauseType/clauseContent/requireContent/sourceChapter/sourcePage/originText`）；移除 `typeLabel` 函数（API 直接返回中文）；更新 `CLAUSE_TYPE_TAG_MAP` 导入 |
| `front/src/components/BizReqTab.vue` | 字段名全部对齐 API（`reqNo/reqCategory/reqContent/levelDesc/relScoreNo/sourceChapter/sourcePage/originText`）；移除 `catLabel` 函数；更新 `BIZ_CAT_TAG_MAP` 导入 |
| `front/src/components/ScoreTab.vue` | 字段名全部对齐 API（`scoreNo/scoreFactor/scoreContent/scoreValue/relBizNo/relPersonNo/relPerfNo/sourceChapter/sourcePage/originText`）；关联字段 null 判断从 `!== '—'` 改为 truthy 判断 |
| `front/src/data/bidMockData.js` | 删除4个 Mock 数据数组；`CLAUSE_TYPE_TAG_MAP` key 从英文 code 改为中文（对齐 API 枚举值）；`BIZ_CAT_TAG_MAP` key 同步更新；删除 `CLAUSE_TYPE_MAP`/`BIZ_CAT_MAP` |

---

## 三、接口对接详情

### 3.1 新增接口：GET /api/project-detail/{id}

- **URL**：`/api/project-detail/{id}`
- **方法**：GET
- **路径参数**：`id`（项目ID，Long 类型）
- **触发时机**：用户点击项目行展开详情时调用
- **返回结构**：

```json
{
  "code": 200,
  "message": "success",
  "data": {
    "basicInfo": {
      "projectName": "...",
      "purchaser": "...",
      "agent": "...",
      "signupTime": "...",
      "openTime": "...",
      "budget": "...",
      "period": "...",
      "payMethod": "...",
      "projectScope": "...",
      "sourceProjectName": "...",
      "sourceBudget": "...",
      "sourcePayMethod": "..."
    },
    "clauses": [
      {
        "clauseNo": "C001",
        "clauseType": "否决性",
        "clauseContent": "...",
        "requireContent": "...",
        "sourceChapter": "第三章",
        "sourcePage": "P10",
        "originText": "..."
      }
    ],
    "bizRequirements": [
      {
        "reqNo": "B001",
        "reqCategory": "企业资质",
        "reqContent": "...",
        "levelDesc": "...",
        "relScoreNo": "S003",
        "sourceChapter": "第三章",
        "sourcePage": "P10",
        "originText": "..."
      }
    ],
    "scoreRules": [
      {
        "scoreNo": "S001",
        "scoreFactor": "价格评审",
        "scoreContent": "...",
        "scoreValue": 40,
        "relBizNo": null,
        "relPersonNo": null,
        "relPerfNo": null,
        "sourceChapter": "第二章",
        "sourcePage": "P9",
        "originText": "..."
      }
    ]
  }
}
```

### 3.2 已有接口（保持不变）

| 接口 | 方法 | 用途 | 状态 |
|------|------|------|------|
| `/api/projects` | GET | 分页查询项目列表（含包信息） | ✅ 正常 |
| `/api/extract-business` | POST | 业务信息提取入库 | ✅ 正常 |
| `/api/upload` | POST | 文件上传 | ✅ 正常 |
| `/api/analyze` | POST | AI文档分析 | ✅ 正常 |
| `/api/chat` | POST | 多轮对话 | ✅ 正常 |
| `/api/output-db` | POST | 分析结果入库 | ✅ 正常 |
| `/api/save-chat` | POST | 对话记录保存 | ✅ 正常 |

---

## 四、字段对齐说明

### 4.1 BasicInfo 来源字段

接口文档仅返回3个来源字段，其余字段不包含来源标注（前端 `v-if` 自动隐藏）：

| API 字段 | 前端来源标注展示 |
|----------|-----------------|
| `sourceProjectName` | 项目名称来源 ✅ |
| `sourceBudget` | 预算金额来源 ✅ |
| `sourcePayMethod` | 付款方式来源 ✅ |
| 其他字段（采购人/代理机构等） | 无来源字段，不显示来源标注 |

### 4.2 条款类型枚举对齐

| API 返回值（`clauseType`） | CSS 类名 | 展示颜色 |
|--------------------------|----------|----------|
| `否决性` | `tag-deny` | 红色 |
| `硬性约束` | `tag-hard` | 橙色 |
| `实质性响应` | `tag-must` | 蓝色 |

### 4.3 要求类别枚举对齐

| API 返回值（`reqCategory`） | CSS 类名 | 展示颜色 |
|---------------------------|----------|----------|
| `企业资质` | `tag-ent` | 紫色 |
| `人员资质` | `tag-per` | 绿色 |
| `业绩` | `tag-perf` | 橙色 |
| `财务` | `tag-fin` | 深绿 |
| `商务限制` | `tag-biz` | 灰色 |

---

## 五、缺少接口 / 多余接口说明

### 5.1 前端缺少接口

**无**。本次任务涉及的3个新接口均已全部对接。

### 5.2 后端多余接口

后端不存在多余接口。`/api/upload`、`/api/analyze`、`/api/chat`、`/api/output-db`、`/api/save-chat` 均为原有功能接口，由 `App.vue` 主流程使用，不属于本次任务范围。

---

## 六、代码质量检查结果（find-bugs）

| 类型 | 文件 | 描述 | 处理状态 |
|------|------|------|----------|
| 并发竞争（Medium） | `ProjectList.vue` | 快速切换项目时旧请求响应可能覆盖新数据 | ✅ 已修复：请求返回时校验 `expandedId` 是否仍为发起时的项目ID |
| XSS | 所有模板 | Vue 模板插值自动转义，无风险 | ✅ 安全 |
| 数据绑定 | 子组件 | 可选链 `?.` 保护 null 数据，无运行时错误 | ✅ 安全 |

---

## 七、编译验证结果

```
✓ 46 modules transformed.
dist/index.html                  0.44 kB
dist/assets/index-DeV8ew24.css  20.15 kB
dist/assets/index-BlszvHH8.js   92.75 kB
✓ built in 194ms
```

**编译结果：零错误，零警告。**
