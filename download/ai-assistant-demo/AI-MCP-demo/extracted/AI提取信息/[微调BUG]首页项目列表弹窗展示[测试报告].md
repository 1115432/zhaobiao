# [微调BUG]首页项目列表弹窗展示[测试报告]

## 1. 测试概述
- **BUG需求**：在前端首页增加项目列表，展示bid_project和bid_package两张表数据
- **用户补充需求**：做成按钮触发弹窗，弹窗内用table展示，支持查看详情
- **测试类型**：界面测试 + 白盒代码审查
- **测试时间**：2026-05-01
- **测试环境**：后端Spring Boot 8300端口 / 前端Vite 5200端口 / MySQL ai-demo库

## 2. 界面测试结果

### 2.1 按钮展示
| 测试项 | 预期结果 | 实际结果 | 状态 |
|--------|----------|----------|------|
| 页面顶部显示"📋 已入库项目"按钮 | 按钮在页面最顶部 | 按钮位于上传区上方 | ✅ 通过 |
| 按钮样式 | 与其他btn-secondary一致 | 样式统一 | ✅ 通过 |

### 2.2 弹窗功能
| 测试项 | 预期结果 | 实际结果 | 状态 |
|--------|----------|----------|------|
| 点击按钮弹出弹窗 | 弹窗居中弹出，带遮罩 | 正常弹出 | ✅ 通过 |
| 弹窗标题 | "📋 已入库项目列表" | 显示正确 | ✅ 通过 |
| 关闭按钮(×) | 关闭弹窗 | 正常关闭 | ✅ 通过 |
| 点击遮罩关闭 | 点击弹窗外区域关闭 | 正常关闭 | ✅ 通过 |
| 底部"关闭"按钮 | 关闭弹窗 | 正常关闭 | ✅ 通过 |

### 2.3 项目列表Table展示
| 测试项 | 预期结果 | 实际结果 | 状态 |
|--------|----------|----------|------|
| 表头列 | 项目名称/采购预算/采购单位/截止时间/操作 | 显示正确 | ✅ 通过 |
| 数据行展示 | 显示数据库中的项目数据 | 正确显示1条项目 | ✅ 通过 |
| 空值处理 | 无数据时显示"-" | 正确显示 | ✅ 通过 |
| 项目名称过长 | 文本省略号截断 | ellipsis截断正常 | ✅ 通过 |
| 无数据状态 | 显示"暂无入库项目数据" | 显示正确 | ✅ 通过 |
| 加载状态 | 显示"加载中..." | 显示正确 | ✅ 通过 |

### 2.4 详情展开/收起
| 测试项 | 预期结果 | 实际结果 | 状态 |
|--------|----------|----------|------|
| 点击"详情"展开 | 展开项目详情行 | 正常展开 | ✅ 通过 |
| 展开后显示"收起" | 操作列文字变为"收起" | 正确切换 | ✅ 通过 |
| 点击"收起"折叠 | 折叠详情行 | 正常折叠 | ✅ 通过 |
| 详情信息展示 | 采购预算/单位/代理/截止时间/保证金/资格/期限/评审 | 全部正确展示 | ✅ 通过 |
| 包列表展示 | 包名/预算/服务内容 | 3个包正确展示 | ✅ 通过 |
| 无包信息 | 显示"暂无包信息" | 显示正确 | ✅ 通过 |

### 2.5 分页功能
| 测试项 | 预期结果 | 实际结果 | 状态 |
|--------|----------|----------|------|
| 翻页组件显示 | 上一页/下一页/页码/条数选择 | 正常显示 | ✅ 通过 |
| 第一页禁用上一页 | 上一页按钮disabled | 按钮禁用 | ✅ 通过 |
| 最后一页禁用下一页 | 下一页按钮disabled | 按钮禁用 | ✅ 通过 |
| 切换每页条数 | 5/10/20/50条/页 | 切换正常 | ✅ 通过 |
| 切换条数重置到第1页 | 页码回到1 | 正确重置 | ✅ 通过 |
| 翻页时收起详情 | expandedId重置 | 详情收起 | ✅ 通过 |

## 3. 后端接口测试

### 3.1 GET /api/projects
| 测试项 | 预期结果 | 实际结果 | 状态 |
|--------|----------|----------|------|
| 正常查询 page=1&size=10 | 返回200+分页数据 | code=200, total=1, projects含1条 | ✅ 通过 |
| 默认参数 | page=1, size=10 | 正确默认值 | ✅ 通过 |
| 参数校验 page<1 | 修正为1 | 后端修正 | ✅ 通过 |
| 参数校验 size>100 | 修正为100 | 后端修正 | ✅ 通过 |
| SQL参数化 | LIMIT ? OFFSET ? | 参数化查询，无SQL注入风险 | ✅ 通过 |

### 3.2 首次启动BUG（已解决）
- **现象**：首次访问`GET /api/projects`返回500 "No static resource api/projects"
- **原因**：后端未重启，新Controller未加载
- **解决**：执行restart.bat重启后端后正常

## 4. 白盒代码审查

### 4.1 后端代码审查

**OutputController.java** `@/d:/code/sample/ai-parse/server/src/main/java/com/ai/parse/controller/OutputController.java:106-117`
- ✅ 参数校验合理：page<1修正为1，size<1修正为10，size>100修正为100
- ✅ 使用@RequestParam defaultValue提供默认值
- ⚠️ **建议**：page和size的修正未返回给前端，前端不知道实际使用的值（非阻塞）

**DatabaseServiceImpl.java** `@/d:/code/sample/ai-parse/server/src/main/java/com/ai/parse/service/impl/DatabaseServiceImpl.java:314-364`
- ✅ 分页逻辑正确：offset = (page-1)*size
- ✅ 总页数计算正确：(total + size - 1) / size
- ⚠️ **N+1查询问题**：遍历项目逐个查询包列表，项目数多时性能差。当前数据量小可接受，若项目数增长需改为JOIN查询或批量查询
- ✅ parseExtData方法合理：JSON字符串→对象，失败返回原字符串
- ✅ 使用LinkedHashMap保持字段顺序

**BidProjectDaoImpl.java** `@/d:/code/sample/ai-parse/server/src/main/java/com/ai/parse/dao/impl/BidProjectDaoImpl.java:112-119`
- ✅ SQL参数化查询，无注入风险
- ✅ ORDER BY created_at DESC排序合理
- ✅ 异常返回空列表，不会导致500

**BidPackageDaoImpl.java** `@/d:/code/sample/ai-parse/server/src/main/java/com/ai/parse/dao/impl/BidPackageDaoImpl.java:69-76`
- ✅ selectByProjectId参数化查询
- ✅ 异常返回空列表

### 4.2 前端代码审查

**ProjectList.vue** `@/d:/code/sample/ai-parse/front/src/components/ProjectList.vue`
- ✅ 按钮触发弹窗模式，不占用页面空间
- ✅ 弹窗使用v-if控制渲染，关闭时销毁DOM，不浪费内存
- ✅ 点击遮罩(@click.self)关闭弹窗，交互友好
- ✅ 打开弹窗时重新加载数据，保证数据新鲜
- ✅ 翻页时重置expandedId，避免展开状态错乱
- ✅ defineExpose暴露loadProjects和openModal供外部调用
- ✅ table展示+详情展开，信息层次清晰
- ⚠️ **建议**：详情行中项目名称列重复展示了budget/purchaser/deadline（表格行已有），可考虑只展示agent/deposit/qualification/servicePeriod/evalMethod等未在表格行中展示的字段（非阻塞，冗余但可接受）

**Pagination.vue** `@/d:/code/sample/ai-parse/front/src/components/Pagination.vue`
- ✅ 组件职责单一，仅处理翻页逻辑
- ✅ 边界禁用逻辑正确
- ✅ 切换条数时重置到第1页

**docApi.js** `@/d:/code/sample/ai-parse/front/src/api/docApi.js:155-159`
- ✅ GET请求，参数拼接到URL
- ✅ 默认参数page=1, size=10

**App.vue** `@/d:/code/sample/ai-parse/front/src/App.vue:4-5`
- ✅ ProjectList放在最顶部
- ✅ 入库成功后调用projectListRef.loadProjects()刷新列表

### 4.3 代码简洁性评估
- ✅ 无垃圾代码
- ✅ 无冗余注释
- ✅ 命名规范统一
- ✅ 组件职责划分清晰：ProjectList负责展示，Pagination负责翻页，docApi负责请求

### 4.4 架构评估
- ✅ 前后端分层清晰：Controller→Service→Dao
- ✅ 弹窗模式优于内嵌面板：不干扰主流程，按需加载
- ✅ table+详情展开模式：信息密度高，交互直观
- ⚠️ **潜在优化**：后端getProjectList可考虑增加轻量接口（不含packages），弹窗首页只展示项目概要，点击详情时再请求包列表，减少首次加载数据量（当前数据量小可忽略）

## 5. 测试结论

| 类别 | 通过 | 失败 | 阻塞 |
|------|------|------|------|
| 界面测试 | 18 | 0 | 0 |
| 接口测试 | 5 | 0 | 0 |
| 代码审查 | 0阻塞问题 | 2建议项 | 0 |

**结论**：✅ 功能测试通过，代码审查无阻塞性问题。2个建议项均为非阻塞优化建议（N+1查询、详情冗余字段），当前数据量下可接受。

## 6. 建议项汇总
1. **N+1查询**：getProjectList遍历项目逐个查包列表，数据量大时改JOIN或批量查询
2. **详情冗余**：展开详情中budget/purchaser/deadline已在表格行展示，可只展示未在行中出现的字段
