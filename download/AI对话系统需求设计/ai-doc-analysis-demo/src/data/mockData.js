/**
 * Mock数据模块
 * 提供AI文档分析系统的模拟数据，用于前端开发测试
 */

/** AI分析结果模拟数据 */
export const MOCK_ANALYSIS = {
  /** 文档摘要信息 */
  summary: '本文档为《2026年度智慧园区项目技术方案》，共 42 页，涵盖项目背景、系统架构、功能模块、实施计划和预算清单等内容。',
  /** 关键信息提取结果列表 */
  keyInfo: [
    { id: 1, category: '项目名称', value: '智慧园区综合管理平台', confidence: '高' },
    { id: 2, category: '甲方单位', value: '武汉高新技术开发区管委会', confidence: '高' },
    { id: 3, category: '项目预算', value: '￥1,280,000.00', confidence: '高' },
    { id: 4, category: '项目周期', value: '2026年6月 — 2026年12月', confidence: '高' },
    { id: 5, category: '技术架构', value: '微服务 + Vue3 + Spring Cloud', confidence: '高' },
  ]
}

/** 模拟AI追问回复列表 */
export const MOCK_REPLIES = [
  '根据文档分析，<strong>项目预算</strong>为 ￥1,280,000.00，包含硬件采购费（约40%）、软件开发费（约35%）、实施部署费（约15%）和运维培训费（约10%）。',
  '文档中提到的<strong>核心模块</strong>包括：<ul><li><strong>设备管理</strong>：IoT设备接入、状态监控、告警管理</li><li><strong>能耗监控</strong>：电力、水务、燃气实时监控与分析</li><li><strong>访客管理</strong>：预约、审批、人脸识别通行</li><li><strong>停车场管理</strong>：车牌识别、车位引导、费用结算</li></ul>',
  '关于<strong>技术架构</strong>：后端采用 Spring Cloud 微服务架构，前端使用 Vue3 + TypeScript。数据库选用 MySQL 8.0 主从集群 + Redis 7.x 缓存层。',
  '根据文档记录，<strong>项目实施计划</strong>分为5个阶段：<ol><li>需求确认与设计（6月）</li><li>核心功能开发（7-8月）</li><li>集成测试与优化（9-10月）</li><li>试运行与培训（11月）</li><li>正式验收（12月）</li></ol>',
  '文档中关于<strong>安全要求</strong>的描述：系统需满足等保二级要求，支持国密SM2/SM3/SM4算法。用户认证采用OAuth2.0 + JWT。',
]
