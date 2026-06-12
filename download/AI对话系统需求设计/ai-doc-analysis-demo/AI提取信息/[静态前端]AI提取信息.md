# [静态前端] AI提取信息 - 前端开发说明

## 一、开发概述

将AI文档分析系统的HTML原型转为Vue3前端项目，采用组件化架构，使用Vite构建工具。

## 二、开发文件清单

| 文件路径 | 说明 |
|---------|------|
| `front/index.html` | 入口HTML，设置中文lang和标题 |
| `front/vite.config.js` | Vite构建配置，含@路径别名 |
| `front/package.json` | 项目依赖：vue3、vite、@vitejs/plugin-vue |
| `front/src/main.js` | Vue应用入口，创建并挂载实例 |
| `front/src/App.vue` | 根组件，全局样式+状态管理+子组件协调 |
| `front/src/components/UploadSection.vue` | 文件上传组件，支持拖拽/点击上传.docx |
| `front/src/components/ChatSection.vue` | 对话区组件，含状态栏+消息列表+操作栏+输入框 |
| `front/src/components/MessageList.vue` | 消息列表组件，含欢迎提示和打字指示器 |
| `front/src/components/MessageItem.vue` | 单条消息组件，支持用户/助手/系统三种角色 |
| `front/src/components/Composer.vue` | 输入框组件，Enter发送/Shift+Enter换行 |
| `front/src/components/ActionBar.vue` | 操作栏组件，预览数据+输出到数据库 |
| `front/src/components/DbModal.vue` | 数据库预览弹窗组件 |
| `front/src/components/ToastContainer.vue` | Toast通知容器组件 |
| `front/src/composables/useToast.js` | Toast组合式函数，全局消息提示 |
| `front/src/data/mockData.js` | Mock数据，5条关键信息+5条追问回复 |
| `front/src/utils/helpers.js` | 工具函数，HTML转义/时间格式化/置信度标签 |

## 三、开发逻辑

### 3.1 组件化拆分
将HTML原型的单体结构拆分为7个Vue组件，遵循单一职责原则：
- **UploadSection**：独立管理文件上传状态（拖拽、校验、文件信息展示）
- **ChatSection**：对话区容器，协调MessageList、ActionBar、Composer
- **MessageList**：消息渲染+自动滚动+打字指示器
- **MessageItem**：单条消息渲染，用户消息转义防XSS，AI消息支持富文本
- **Composer**：输入框+发送逻辑
- **ActionBar**：分析完成后的操作按钮
- **DbModal**：数据库写入预览确认弹窗

### 3.2 状态管理
采用Vue3组合式API（Composition API），在App.vue中集中管理全局状态：
- `messages`：对话消息列表
- `analysisData`：AI分析结果数据
- `statusState/statusText`：AI状态显示
- `showActionBar/resultCount`：操作栏显示控制

### 3.3 Mock数据
提供5条关键信息提取结果和5条AI追问回复，模拟完整的分析→追问→入库流程。

### 3.4 样式方案
- 全局CSS变量定义在App.vue的`<style>`中（非scoped），保持与原型一致的配色
- 各组件使用`<style scoped>`隔离局部样式
- 保留原型的圆角、阴影、渐变背景等视觉效果

## 四、运行方式

```bash
cd front
npm install
npm run dev    # 开发模式，访问 http://localhost:5173
npm run build  # 生产构建，输出到 dist/
```

## 五、测试验证

- 编译构建通过（vite build成功）
- 开发服务器启动正常
- 页面渲染正常：上传区、对话区、欢迎提示、输入框均正确显示
- 对话功能正常：发送消息后AI正确返回mock回复
- 状态切换正常：就绪→思考中→分析完成
