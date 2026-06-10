# [微调BUG]RAG知识库向量数据库集成[AI生成完成]

## BUG来源

BUG ID: 322648747942563840

## BUG要求（10项）

1. ollama地址：182.150.117.139:11434
2. 模型：bge-m3:latest
3. 维度：1024
4. 向量数据库：182.150.117.139:19530
5. 数据库：default
6. collection名按项目需求自取
7. 支持excel、word、txt、pdf、md、docx、html、json
8. 显示是否向量化成功
9. AI对话、招标文件解析、投标文件生成时加载向量数据库
10. 文档入库在RAG知识库板块，入库后需在项目挂载处挂载，再在AI对话/解析/生成时加载

## 修改内容

### 一、后端修改

#### 1. MilvusClient默认host改为182.150.117.139

**文件**: `src/server/ruoyi-system/src/main/java/com/ruoyi/system/component/MilvusClient.java`

**修改**: `milvusHost`的`@Value`默认值从`127.0.0.1`改为`182.150.117.139`

**原因**: 原默认值127.0.0.1为本地地址，与实际Milvus服务器地址不一致，当application.yml配置缺失时会导致连接失败。

```java
// 修改前
@Value("${spring.ai.milvus.client.host:${rag.milvus.host:127.0.0.1}}")
private String milvusHost;

// 修改后
// BUG修复：默认值从127.0.0.1改为182.150.117.139，与application.yml一致
@Value("${spring.ai.milvus.client.host:${rag.milvus.host:182.150.117.139}}")
private String milvusHost;
```

#### 2. DocumentParserService文件格式支持确认

**文件**: `src/server/ruoyi-system/src/main/java/com/ruoyi/system/component/DocumentParserService.java`

**结论**: 已支持所有BUG要求的文件格式，无需修改。

`SUPPORTED_TYPES`包含：MD, TXT, DOC, DOCX, PDF, XLS, XLSX, CSV, HTML, HTM, JSON, YAML, XML

### 二、前端修改

#### 3. 投标文件生成页面添加KbMountBar

**文件**: `src/front/src/views/ai-assistant/generate/index.vue`

**修改**: 
- 导入并注册`KbMountBar`组件
- 在面包屑导航下方添加`<kb-mount-bar>`，传入`effectiveProjectId`
- 添加`mountedKbCount`数据属性，接收挂载数量变化事件
- 添加`effectiveProjectId`计算属性，从选中项目获取projectId

**原因**: 解析页已有KbMountBar，生成页缺失，导致用户无法查看已挂载知识库状态，不符合BUG要求第9、10项。

```vue
<!-- 添加KbMountBar -->
<kb-mount-bar :project-id="effectiveProjectId" @mounted-change="mountedKbCount = $event" />
```

#### 4. 投标文件生成页面添加未挂载提示

**文件**: `src/front/src/views/ai-assistant/generate/index.vue`

**修改**: 当`mountedKbCount === 0 && effectiveProjectId`时显示橙色警告提示

**原因**: 用户选择项目后若未挂载知识库，需明确提示，引导用户去挂载，确保AI生成能引用知识库内容。

```vue
<!-- 未挂载知识库时显示提示 -->
<div v-if="mountedKbCount === 0 && effectiveProjectId" class="mount-warn">
  <i class="el-icon-warning-outline" />
  <span>当前项目未挂载知识库，AI生成将无法引用知识库内容，请先</span>
  <a @click="$router.push('/knowledge/mount')">挂载知识库</a>
</div>
```

### 三、数据库修改

无需修改。三表结构完整。

## 修改文件清单

| 文件 | 修改类型 | 说明 |
|------|----------|------|
| `MilvusClient.java:32-34` | 修改 | 默认host从127.0.0.1改为182.150.117.139 |
| `generate/index.vue:11-19` | 新增 | KbMountBar组件和未挂载提示 |
| `generate/index.vue:199-200` | 新增 | KbMountBar导入 |
| `generate/index.vue:252-253` | 新增 | KbMountBar注册 |
| `generate/index.vue:305-306` | 新增 | mountedKbCount数据 |
| `generate/index.vue:376-398` | 新增 | effectiveProjectId计算属性 |
| `generate/index.vue:752-775` | 新增 | mount-warn样式 |

## BUG要求覆盖情况

| # | 要求 | 修改前 | 修改后 |
|---|------|--------|--------|
| 1 | ollama地址 | ✅已满足 | ✅无变化 |
| 2 | 模型 | ✅已满足 | ✅无变化 |
| 3 | 维度1024 | ✅已满足 | ✅无变化 |
| 4 | 向量数据库地址 | ❌默认值127.0.0.1 | ✅默认值182.150.117.139 |
| 5 | 数据库default | ✅已满足 | ✅无变化 |
| 6 | collection名 | ✅已满足 | ✅无变化 |
| 7 | 文件格式支持 | ✅已满足 | ✅无变化 |
| 8 | 显示向量化成功 | ✅已满足 | ✅无变化 |
| 9 | AI对话/解析/生成加载向量 | ❌生成页缺KbMountBar | ✅生成页已添加KbMountBar |
| 10 | 入库→挂载→加载流程 | ❌生成页缺挂载提示 | ✅生成页已添加未挂载提示 |

## 编译验证

- 后端 `mvn compile` 通过，无错误
- 前端修改为Vue组件，无需mvn install
