# [微调BUG]首页增加项目列表展示[界面测试]

## 1. 测试范围
- 前端首页项目列表展示功能
- 后端GET /api/projects分页查询接口
- 数据库bid_project和bid_package表数据展示

## 2. 前置条件
- 系统已启动（后端8300端口、前端Vite开发服务器）
- 数据库ai-demo中bid_project和bid_package表已存在
- 至少有一条投标项目数据（通过"输出到数据库"功能入库）

## 3. 测试用例

### TC-01：首页项目列表加载

**操作步骤：**
1. 打开浏览器访问 http://localhost:5173
2. 观察页面顶部区域

**验证目标：**
- 页面上方显示"📋 已入库项目列表"标题
- 若数据库有数据，显示项目卡片列表
- 若数据库无数据，显示"暂无入库项目数据"空状态提示

**数据库验证：**
- 执行SQL：`SELECT COUNT(*) FROM bid_project`
- 页面显示的项目数量应与数据库记录数一致

---

### TC-02：项目卡片基本信息展示

**操作步骤：**
1. 确保数据库中有至少1条bid_project记录
2. 刷新首页
3. 观察项目卡片显示内容

**验证目标：**
- 每个项目卡片显示：项目名称、采购预算（💰前缀）、采购单位（🏢前缀）、截止时间（📅前缀）
- 项目名称为空时显示"未命名项目"
- 未填写的字段不显示对应行

**数据库验证：**
- 执行SQL：`SELECT id, project_name, budget, purchaser, deadline FROM bid_project ORDER BY created_at DESC LIMIT 10`
- 页面卡片顺序和内容与查询结果一致

---

### TC-03：手风琴展开/收起查看详情

**操作步骤：**
1. 点击某个项目卡片
2. 观察展开的详情区域
3. 再次点击同一卡片

**验证目标：**
- 第一次点击：卡片展开，显示项目详细信息表格（采购预算、采购单位、代理机构、截止时间、保证金、资格要求、服务期限、评审办法）+ 包列表
- 第二次点击：卡片收起，隐藏详情
- 点击其他卡片时，前一个卡片自动收起（手风琴效果）

**数据库验证：**
- 执行SQL：`SELECT * FROM bid_package WHERE project_id = {展开的项目ID}`
- 页面包列表的包名称、包预算金额、服务内容摘要与数据库一致

---

### TC-04：包列表表格展示

**操作步骤：**
1. 展开一个有包数据的项目卡片
2. 观察包列表表格

**验证目标：**
- 表头显示：包名称、包预算金额、服务内容摘要
- 每行对应一个包记录
- 包预算金额为空时显示"-"
- 服务内容摘要为空时显示"-"
- 无包数据时显示"暂无包信息"

**数据库验证：**
- 执行SQL：`SELECT package_name, package_budget, service_content FROM bid_package WHERE project_id = {项目ID}`
- 表格内容与查询结果一致

---

### TC-05：分页翻页功能

**操作步骤：**
1. 确保数据库中有超过10条bid_project记录
2. 观察列表底部翻页组件
3. 点击"下一页"按钮
4. 点击"上一页"按钮
5. 修改每页条数下拉框为5条/页

**验证目标：**
- 翻页组件显示：上一页按钮 + "当前页/总页数" + 下一页按钮 + 每页条数选择
- 第一页时"上一页"按钮禁用（灰色不可点击）
- 最后一页时"下一页"按钮禁用
- 点击下一页后，页码+1，列表更新为新页数据
- 点击上一页后，页码-1，列表恢复上一页数据
- 切换每页条数为5后，回到第1页，每页显示5条记录，总页数重新计算

**数据库验证：**
- 第1页对应SQL：`SELECT * FROM bid_project ORDER BY created_at DESC LIMIT 10 OFFSET 0`
- 第2页对应SQL：`SELECT * FROM bid_project ORDER BY created_at DESC LIMIT 10 OFFSET 10`
- 每页5条对应SQL：`SELECT * FROM bid_project ORDER BY created_at DESC LIMIT 5 OFFSET 0`

---

### TC-06：入库后自动刷新列表

**操作步骤：**
1. 上传一个Word文档
2. 进行AI分析
3. 点击"输出到数据库"按钮
4. 在弹窗中点击"确认提取入库"
5. 等待入库成功提示
6. 观察项目列表

**验证目标：**
- 入库成功后，项目列表自动刷新
- 新入库的项目出现在列表中（可能在第一页）
- 显示Toast提示包含项目ID和包数量

**数据库验证：**
- 执行SQL：`SELECT * FROM bid_project ORDER BY created_at DESC LIMIT 1`
- 新增记录的project_name与入库项目一致
- 执行SQL：`SELECT COUNT(*) FROM bid_package WHERE project_id = {新项目ID}`
- 包数量与Toast提示的packageCount一致

---

### TC-07：GET /api/projects接口验证

**操作步骤：**
1. 使用浏览器开发者工具或Postman
2. 发送GET请求 http://localhost:8300/api/projects?page=1&size=10

**验证目标：**
- 返回JSON格式：`{"code":200, "message":"success", "data":{"total":N, "page":1, "size":10, "totalPages":M, "projects":[...]}}`
- projects数组中每个对象包含：id, projectName, budget, purchaser, agent, deadline, deposit, qualification, servicePeriod, evalMethod, extData, createdAt, packages
- packages数组中每个对象包含：id, packageName, packageBudget, serviceContent, extData

**数据库验证：**
- 返回的total值应等于`SELECT COUNT(*) FROM bid_project`的结果
- 返回的projects长度应≤size参数值
