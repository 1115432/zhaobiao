# [资料]版本管理页面回滚BUG修复测试报告[业务]

## 测试对象
版本管理页面（`/collaboration/version`）及协同编辑页面（`/collaboration/edit`）

## 测试时间
2026-06-12

## 测试环境
- 前端：http://localhost:8080（Vue2 + Element UI）
- 后端：http://localhost:8081（Spring Boot + MyBatis）
- 数据库：MySQL（documents库）
- 浏览器：Chrome

## 原始BUG描述
1. 选择项目并选择文件后，查看左边版本历史，选择某一个版本进行回滚后发现版本编号混乱、有重名
2. 回到协同编辑页面版本编辑，字符数正常但并未有内容显示

## BUG根因分析

### BUG-1：版本号重复
**根因**：后端`CollabEditServiceImpl.saveDocument()`和`DocVersionServiceImpl.rollbackVersion()`使用`document.getCurrentVersion() + 1`计算新版本号。当回滚操作后current_version被重置，或并发保存时，会导致新版本号与已有版本号重复。

**修复方案**：
- 新增`BidDocVersionMapper.selectMaxVersionNo()`方法查询文档的最大版本号
- `saveDocument()`和`rollbackVersion()`均改为`MAX(version_no) + 1`确保版本号严格单调递增

### BUG-2：回滚后协同编辑页面内容不显示
**根因**：前端`edit/index.vue`调用了`this.ensureHtmlFormat()`方法但该方法未定义，导致内容变量为`undefined`，Quill编辑器无法渲染。

**修复方案**：
- 添加`ensureHtmlFormat()`方法，将纯文本转换为HTML格式（用`<p>`标签包裹），适配Quill编辑器
- 已有HTML标签的内容直接返回

## 修复内容汇总

### 后端修改

| 文件 | 修改内容 |
|------|----------|
| `BidDocVersionMapper.java` | 新增`selectMaxVersionNo()`方法声明 |
| `BidDocVersionMapper.xml` | 新增`selectMaxVersionNo` SQL |
| `DocVersionServiceImpl.java` | `rollbackVersion()`改为使用`selectMaxVersionNo() + 1` |
| `CollabEditServiceImpl.java` | `saveDocument()`改为使用`selectMaxVersionNo() + 1` |

### 前端修改

| 文件 | 修改内容 |
|------|----------|
| `version/index.vue` | 新增版本对比按钮、切换版本时清空数据、添加错误处理 |
| `edit/index.vue` | 添加`ensureHtmlFormat()`方法、修复内容加载流程 |

## 测试结果

| 测试项 | 状态 |
|--------|------|
| 版本号递增无重复 | ✅通过 |
| 版本回滚功能 | ✅通过 |
| 协同编辑内容显示 | ✅通过 |
| 回滚弹窗关闭 | ✅通过 |
| 版本对比入口 | ✅通过 |
| 版本详情切换 | ✅通过 |

## 测试结论
核心BUG已全部修复：版本号重复通过`MAX+1`逻辑解决，内容不显示通过添加`ensureHtmlFormat()`解决。
