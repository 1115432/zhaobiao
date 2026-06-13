# [微调BUG]首页增加项目列表展示[AI生成完成]

## 1. 需求描述
在前端首页增加项目列表，展示bid_project和bid_package两张表的数据，让用户可查看已入库的投标项目及其包信息。

## 2. 修改内容

### 2.1 后端修改

**BidProjectDao.java** — 新增2个方法：
- `selectPage(int offset, int size)`：分页查询项目列表（按created_at DESC排序）
- `countAll()`：查询项目总数

**BidProjectDaoImpl.java** — 实现2个新方法：
- selectPage使用`LIMIT ? OFFSET ?`参数化查询
- countAll使用`SELECT COUNT(*)`

**DatabaseService.java** — 新增接口方法：
- `Map<String, Object> getProjectList(int page, int size)`

**DatabaseServiceImpl.java** — 实现getProjectList：
- 查询总条数→计算总页数→分页查询项目→遍历查询包列表→组装返回
- 新增parseExtData辅助方法，将ext_data JSON字符串解析为对象

**OutputController.java** — 新增接口：
- `GET /api/projects?page={n}&size={n}`：分页查询项目及其包列表
- 参数校验：page≥1, 1≤size≤100

### 2.2 前端修改

**docApi.js** — 新增方法：
- `getProjects(page, size)`：GET /api/projects

**Pagination.vue** — 新增通用翻页组件：
- 上一页/下一页按钮 + 当前页/总页数 + 每页条数选择（5/10/20/50）
- 边界禁用：第一页禁用上一页，最后一页禁用下一页
- emit('change', {page, size})事件

**ProjectList.vue** — 新增项目列表组件：
- 顶部标题"📋 已入库项目列表"
- 每个项目一张卡片：项目名称、采购预算、采购单位、截止时间
- 手风琴展开/收起：点击卡片展开详情（项目信息表格+包列表表格）
- 空状态提示
- 集成Pagination翻页组件
- 暴露loadProjects方法供外部刷新

**App.vue** — 集成ProjectList：
- 在上传区上方放置ProjectList组件
- 入库成功后自动调用projectListRef.loadProjects()刷新列表

## 3. 接口定义

| 方法 | 路径 | 功能 |
|------|------|------|
| GET | /api/projects?page=1&size=10 | 分页查询项目及其包列表 |

**响应示例：**
```json
{
  "code": 200,
  "data": {
    "total": 25, "page": 1, "size": 10, "totalPages": 3,
    "projects": [
      {
        "id": 1, "projectName": "智慧园区", "budget": "500万",
        "purchaser": "XX局", "agent": "XX代理", "deadline": "2025-06-01",
        "deposit": "10万", "qualification": "...", "servicePeriod": "1年",
        "evalMethod": "综合评分法", "extData": {...}, "createdAt": "2025-05-01T10:00:00",
        "packages": [
          {"id":1, "packageName":"包一", "packageBudget":"200万", "serviceContent":"...", "extData":{...}}
        ]
      }
    ]
  }
}
```

## 4. 数据流
```
页面加载 → GET /api/projects?page=1&size=10 → 渲染项目卡片列表+翻页
翻页操作 → GET /api/projects?page=n&size=10 → 重新渲染列表
点击卡片 → 展开/收起packages子列表（前端状态控制，无需额外请求）
入库成功 → projectListRef.loadProjects() → 刷新列表
```

## 5. 编译验证
- mvn install 编译通过，无错误
- 安全检查：SQL参数化查询、XSS自动转义、分页参数校验，无安全漏洞
