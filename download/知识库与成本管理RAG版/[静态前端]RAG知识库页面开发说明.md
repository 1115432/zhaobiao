# [静态前端] RAG知识库页面开发说明

## 一、开发范围

本次仅实现 **RAG知识库** 模块（售前原型 `售前原型-RAG知识库.html`），不包含项目知识挂载、成本分析等其他页面。后端 RAG 接口尚未开发，全部使用 Mock 数据驱动。

## 二、新增/修改文件清单

| 类型 | 路径 | 说明 |
|------|------|------|
| 新增 | `src/front/src/mock/rag.js` | RAG Mock 数据（5 条知识库 + 5 条文件 + 检索样例） |
| 新增 | `src/front/src/views/knowledge/rag/index.vue` | RAG 主页面（双 Tab 容器） |
| 新增 | `src/front/src/views/knowledge/rag/components/KbManageTab.vue` | 知识库管理 Tab |
| 新增 | `src/front/src/views/knowledge/rag/components/KbFileTab.vue` | 知识文件管理 Tab |
| 新增 | `src/front/src/views/knowledge/rag/components/CapacityBar.vue` | 存储容量条 |
| 新增 | `src/front/src/views/knowledge/rag/components/KbAttrTag.vue` | 属性标签组件 |
| 新增 | `src/front/src/views/knowledge/rag/components/CreateKbDialog.vue` | 创建知识库弹窗 |
| 新增 | `src/front/src/views/knowledge/rag/components/RagSearchDrawer.vue` | 语义检索结果抽屉 |
| 修改 | `src/front/src/router/index.js` | 新增 `/knowledge/rag` 路由，默认重定向至 RAG |
| 修改 | `src/front/src/views/knowledge/index.vue` | 侧栏新增 RAG 菜单，原「知识库」更名为「知识子库」 |
| 修改 | `src/front/src/views/knowledge/knowledge/index.vue` | 页面标题改为「知识子库」 |

## 三、开发逻辑

1. **结构对齐原型**：双 Tab（知识库管理 / 知识文件管理），主题色 `#8a5fc8`，复用 `PageContainer` 与 Element UI 表格/弹窗/抽屉。
2. **组件拆分**：容量条、属性标签、创建弹窗、检索抽屉独立抽取，主 Tab 负责业务编排。
3. **Mock 交互**：创建/删除知识库、上传/重解析/删除文件、语义检索均在本地数组操作，模拟异步解析完成。
4. **跨 Tab 联动**：知识库名称点击触发 `goto-file` 事件，自动切换至文件 Tab 并选中对应知识库。
5. **Merge 原则**：保留既有知识子库、模板库、成本分析功能，仅扩展菜单与路由，不改动原有 API 调用逻辑。

## 四、Mock 数据说明

- 知识库 5 条：招投标法规、智慧城市、个人笔记、行业标准、医疗行业
- 知识文件 5 条：含解析失败样例，支持「重新解析」演示
- 语义检索 5 条样例，关键词过滤后展示于右侧抽屉

## 五、访问路径

菜单：**知识库与成本管理 → RAG知识库**  
路由：`/knowledge/rag`

## 六、后续对接

接口就绪后，将 `KbManageTab` / `KbFileTab` 中本地数组操作替换为 RAG 知识库 API（创建 Milvus 集合、文件上传 MinIO、向量化状态轮询、`get_file_by_rag` 语义检索）。
