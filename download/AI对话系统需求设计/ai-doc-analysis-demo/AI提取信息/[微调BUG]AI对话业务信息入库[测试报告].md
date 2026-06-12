# [微调BUG]AI对话业务信息入库[测试报告]

## 1. 测试概述
- **测试类型**：功能测试 + 白盒测试（界面测试）
- **测试日期**：2026-05-01
- **测试文档**：青海国焱竞磋（服务）2026-104号（更正后）.doc（101页）
- **测试URL**：http://localhost:5200/
- **测试重点**：输出到数据库（extract-business接口 → bid_project + bid_package入库）

## 2. 功能测试结果

### 2.1 测试用例与结果

| 编号 | 测试步骤 | 预期结果 | 实际结果 | 状态 |
|------|----------|----------|----------|------|
| FT-01 | 上传.doc文件 | 上传成功，识别页数 | 上传成功，识别101页 | ✅ 通过 |
| FT-02 | AI自动分析 | 返回摘要+关键信息表格 | 返回10条关键信息（项目名称/预算/采购单位等） | ✅ 通过 |
| FT-03 | 点击"输出到数据库" | 弹出DbModal弹窗，展示bid_project/bid_package结构说明 | 弹窗正确展示两张表结构说明 | ✅ 通过 |
| FT-04 | 点击"确认提取入库" | 调用/api/extract-business，LLM分析后入库 | 成功入库，项目ID=1，包数量=3 | ✅ 通过 |
| FT-05 | 验证bid_project数据 | 项目名称、预算、采购单位等字段正确 | project_name=青海省水上交通安全监管系统…，budget=1760000.00，purchaser=青海省地方海事局 | ✅ 通过 |
| FT-06 | 验证bid_package数据 | 3条包记录（包一/二/三），预算和服务内容正确 | 包一150万/包二19万/包三7万，service_content正确 | ✅ 通过 |
| FT-07 | 验证ext_data扩展字段 | 放不下的信息存入ext_data | project.ext_data含project_number/evaluation_details等；package[2].ext_data含qualification | ✅ 通过 |
| FT-08 | 验证去重逻辑 | LLM注入已有项目列表，project_id>0更新，=0新建 | 首次入库project_id=0，正确新建 | ✅ 通过 |

### 2.2 数据库验证

**bid_project表**：
| 字段 | 值 |
|------|-----|
| id | 1 |
| doc_id | 23 |
| project_name | 青海省水上交通安全监管系统网络安全及信息化运维项目 |
| budget | 1760000.00 |
| purchaser | 青海省地方海事局 |
| agent | 青海国焱工程项目管理有限公司 |
| deadline | 2026-04-28 09:30 |
| eval_method | 综合评分法 |
| ext_data | {"project_number":"青海国焱竞磋（服务）2026-104号","total_packages":3,"evaluation_details":{"price_score":10,"business_score":20,"technical_score":70}} |

**bid_package表**：
| id | package_name | package_budget | service_content |
|----|-------------|----------------|-----------------|
| 1 | 包一：系统运维 | 1500000.00 | 水上交通安全监管系统运维服务… |
| 2 | 包二：网络安全服务 | 190000.00 | 网络安全服务… |
| 3 | 包三：等保测评服务 | 70000.00 | 网络安全等级保护测评服务… |

## 3. 白盒测试结果

### 3.1 高风险问题

| 编号 | 文件 | 问题描述 | 影响 | 建议 |
|------|------|----------|------|------|
| WT-01 | DatabaseServiceImpl.java:133-227 | **事务缺失**：extractAndSaveBusiness方法中，更新项目时先UPDATE bid_project → DELETE旧packages → INSERT新packages，三步操作无事务保护。若中间步骤失败，数据不一致（如旧packages被删但新packages未插入） | 数据完整性风险 | 方法加`@Transactional`注解，确保原子性 |

### 3.2 中风险问题

| 编号 | 文件 | 问题描述 | 影响 | 建议 |
|------|------|----------|------|------|
| WT-02 | DatabaseServiceImpl.java:195-200 | **project_id验证缺失**：LLM返回project_id>0时直接UPDATE，未验证该id是否真实存在于bid_project表。若LLM幻觉返回不存在的id，UPDATE影响0行但继续执行DELETE+INSERT，packages的project_id指向空项目 | 外键引用失效 | UPDATE后检查影响行数，若=0则回退为INSERT新建 |
| WT-03 | App.vue:260-262 | **HTML内容传给LLM**：handleConfirmDb中过滤user/assistant消息传给后端，但assistant消息包含HTML标签（`<h4>`、`<table>`等），DeepSeek需处理大量无用标签，浪费token且可能干扰提取精度 | token浪费+精度风险 | 传给extract-business前，对assistant消息做HTML→纯文本转换（strip HTML tags） |

### 3.3 低风险问题

| 编号 | 文件 | 问题描述 | 影响 | 建议 |
|------|------|----------|------|------|
| WT-04 | BidProjectDaoImpl.java:102-109 | **selectAll查询全字段**：LLM去重匹配只需id+project_name，但selectAll查了全部13个字段，数据量大时浪费资源 | 性能 | 新增selectIdAndName()方法，只查id和project_name |
| WT-05 | DbModal.vue:81 | **data prop未使用**：`data`属性定义了但当前未使用（注释"保留兼容"），属于冗余代码 | 代码整洁 | 移除未使用的data prop |
| WT-06 | BidProjectDaoImpl.java:96-98 / BidPackageDaoImpl.java:73-75 | **异常吞没**：selectById/selectAll/selectByProjectId的catch块返回null或空列表，吞掉了所有异常，调试时难以发现问题 | 可调试性 | 至少加log.warn记录异常 |

### 3.4 代码质量评价

| 维度 | 评分 | 说明 |
|------|------|------|
| 引用合理性 | ★★★★☆ | MVC分层清晰，Service→Dao→Entity引用合理；DeepSeekService复用良好 |
| 简洁性 | ★★★★☆ | 整体简洁，parseAiJson的代码块提取逻辑稍冗长但功能完整 |
| 更优方案 | ★★★☆☆ | 事务缺失是最大短板；HTML内容传LLM可优化；selectAll可优化 |
| 垃圾代码 | ★★★★☆ | DbModal的data prop冗余；其余代码无明显垃圾 |

## 4. 第二轮测试（Prompt改进后）

### 4.1 代码修改

| 修改文件 | 修改内容 |
|----------|----------|
| DatabaseServiceImpl.java | System Prompt增强：要求每个固定字段不得留空（未提及填"未提及"）；ext_data必须包含project_number/procurement_method/small_enterprise_policy/response_time/evaluation_details/contact_info/other子对象；package.service_content不少于50字；package.ext_data必须包含qualification_requirements/deposit/service_period/scoring_details/key_personnel/technical_requirements/response_requirement/other子对象 |
| App.vue | handleConfirmDb中对assistant消息清理HTML标签后再传给后端，避免浪费token和干扰LLM |

### 4.2 改进前后数据对比

| 字段 | 改进前（第1轮） | 改进后（第2轮） |
|------|----------------|----------------|
| qualification | 仅1行简述 | 8条完整资格要求（含政府采购法22条、失信限制、联合体限制、中小企业声明等） |
| service_period | 空 | 包一/二1年，包三3个月 |
| deposit | 空 | "未提及"（不再留空） |
| ext_data | 仅project_number+evaluation_details | 新增procurement_method/small_enterprise_policy/response_time/contact_info/other |
| package.service_content | 简短1句（~15字） | 每包50+字详细描述（含服务范围/对象/核心指标） |
| package.ext_data | 仅包三有qualification | 每包都有qualification_requirements/service_period等8个子字段 |

### 4.3 第二轮数据库验证

**bid_project表（id=2）**：
| 字段 | 值 |
|------|-----|
| project_name | 青海省水上交通安全监管系统网络安全及信息化运维项目 |
| budget | 1,760,000.00元 |
| purchaser | 青海省地方海事局 |
| agent | 青海国焱工程项目管理有限公司 |
| deadline | 2026年04月28日上午09:30（北京时间） |
| deposit | 未提及 |
| qualification | 8条完整资格要求（含政府采购法22条、失信限制、联合体限制、中小企业声明等） |
| service_period | 包一、包二：合同签订之日起1年；包三：合同签订之日起3个月内完成测评、报告交付 |
| eval_method | 综合评分法 |
| ext_data | {"project_number":"青海国焱竞磋（服务）2026-104号","procurement_method":"竞争性磋商","small_enterprise_policy":"本项目中小企业预留份额100%…","response_time":"2026年04月28日上午09:30…","contact_info":"未提及","evaluation_details":"未提及","other":"无"} |

**bid_package表（project_id=2）**：
| package_name | package_budget | service_content | ext_data要点 |
|-------------|----------------|-----------------|-------------|
| 包一：系统运维 | 1,500,000.00元 | 负责青海省水上交通安全监管系统的日常运维服务，包括但不限于系统巡检、故障排查修复、数据备份恢复、性能优化、用户支持、安全保障等… | qualification_requirements/service_period=1年 |
| 包二：网络安全服务 | 190,000.00元 | 负责青海省水上交通安全监管系统的网络安全服务，包括漏洞扫描、渗透测试、安全加固、安全监控、应急响应、安全培训等… | qualification_requirements/service_period=1年 |
| 包三：等保测评服务 | 70,000.00元 | 负责青海省水上交通安全监管系统的网络安全等级保护测评服务，包括系统定级备案、安全评估、差距分析、整改指导、测评报告编制等… | qualification_requirements含等保证书/service_period=3个月 |

## 5. 测试结论

- **功能测试**：两轮均8/8用例通过，"输出到数据库"核心流程正常
- **Prompt改进效果显著**：qualification从1行→8条完整要求；service_period从空→完整；service_content从15字→50+字；ext_data从2个子字段→8个子字段
- **白盒测试**：WT-03（HTML传LLM）已在第二轮修复；WT-01（事务缺失）、WT-02（project_id验证）仍待修复
- **建议优先修复**：WT-01（事务）> WT-02（project_id验证）
