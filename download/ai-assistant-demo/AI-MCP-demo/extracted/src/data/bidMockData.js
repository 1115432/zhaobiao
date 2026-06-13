/**
 * 招标文件解析优化升级 常量映射模块
 * 提供条款类型和商务要求类别的展示标签和CSS类名映射
 * 映射key与后端API返回的中文枚举值保持一致
 */

// ============================================================
// 以下为历史Mock数据，已于前后端对接阶段移除
// 前端数据现由 GET /api/project-detail/{id} 接口提供
// ============================================================

/**
 * 招标基础关键信息模拟数据（表1）- 已废弃，前后端对接后移除
 * @deprecated 使用 getProjectDetail API 替代
 */
export const MOCK_BASIC_INFO_LIST = [
  {
    projectId: 1,
    projectName: '青海省网络安全运维服务项目',
    purchaser: '青海省公安厅',
    agent: '青海诚信招标有限公司',
    signupTime: '2026年5月10日 — 2026年5月16日',
    openTime: '2026年5月20日 09:00',
    budget: '176万元',
    period: '1年（自合同签订之日起）',
    payMethod: '季度支付，每季度末支付合同总额的25%',
    projectScope: '青海省公安厅网络安全运维服务，包含安全监控、应急响应、漏洞扫描、安全加固等',
    /* 来源标注：每项信息标注原文章节和页码 */
    sources: {
      projectName: '第一章 公告 P1',
      purchaser: '第一章 公告 P1',
      budget: '第二章 投标人须知 P5',
      payMethod: '第二章 投标人须知 P7',
      signupTime: '第一章 公告 P2',
      openTime: '第一章 公告 P2',
      period: '第二章 投标人须知 P6',
      projectScope: '第三章 服务需求 P9',
      agent: '第一章 公告 P1'
    }
  },
  {
    projectId: 2,
    projectName: '兰州市智慧交通信号控制系统采购项目',
    purchaser: '兰州市公安局交警支队',
    agent: '甘肃公信招标代理有限公司',
    signupTime: '2026年6月1日 — 2026年6月7日',
    openTime: '2026年6月12日 14:30',
    budget: '520万元',
    period: '8个月（含安装调试）',
    payMethod: '预付30%，验收后60%，质保期满10%',
    projectScope: '兰州市主城区200个路口智慧交通信号控制系统建设，含信号机、检测器、中心平台',
    sources: {
      projectName: '第一章 公告 P1',
      purchaser: '第一章 公告 P1',
      budget: '第二章 投标人须知 P4',
      payMethod: '第二章 投标人须知 P6',
      signupTime: '第一章 公告 P2',
      openTime: '第一章 公告 P3',
      period: '第二章 投标人须知 P5',
      projectScope: '第三章 技术需求 P8',
      agent: '第一章 公告 P1'
    }
  },
  {
    projectId: 3,
    projectName: '成都市政务云平台扩容升级项目',
    purchaser: '成都市大数据中心',
    agent: '四川中诚招标有限公司',
    signupTime: '2026年4月15日 — 2026年4月22日',
    openTime: '2026年4月28日 10:00',
    budget: '890万元',
    period: '6个月',
    payMethod: '里程碑支付：方案确认30%，部署完成40%，验收通过30%',
    projectScope: '政务云平台计算、存储、网络资源扩容，含虚拟化平台升级和容灾体系建设',
    sources: {
      projectName: '第一章 公告 P1',
      purchaser: '第一章 公告 P1',
      budget: '第二章 投标人须知 P3',
      payMethod: '第二章 投标人须知 P5',
      signupTime: '第一章 公告 P1',
      openTime: '第一章 公告 P2',
      period: '第二章 投标人须知 P4',
      projectScope: '第三章 技术规格 P7',
      agent: '第一章 公告 P1'
    }
  },
  {
    projectId: 4,
    projectName: '南京市消防救援指挥系统建设项目',
    purchaser: '南京市消防救援支队',
    agent: '江苏华信招标咨询有限公司',
    signupTime: '2026年7月3日 — 2026年7月10日',
    openTime: '2026年7月15日 09:30',
    budget: '1350万元',
    period: '12个月',
    payMethod: '按季度等额支付，每季度25%',
    projectScope: '消防救援指挥调度系统建设，含GIS指挥一张图、智能接处警、移动指挥终端等',
    sources: {
      projectName: '第一章 公告 P1',
      purchaser: '第一章 公告 P1',
      budget: '第二章 投标人须知 P6',
      payMethod: '第二章 投标人须知 P8',
      signupTime: '第一章 公告 P2',
      openTime: '第一章 公告 P3',
      period: '第二章 投标人须知 P7',
      projectScope: '第三章 项目需求 P10',
      agent: '第一章 公告 P1'
    }
  },
  {
    projectId: 5,
    projectName: '武汉市医保基金智能监管平台项目',
    purchaser: '武汉市医疗保障局',
    agent: '湖北公诚招标有限公司',
    signupTime: '2026年5月20日 — 2026年5月27日',
    openTime: '2026年6月2日 14:00',
    budget: '430万元',
    period: '10个月',
    payMethod: '合同签订后支付20%，中期验收30%，终验40%，质保金10%',
    projectScope: '医保基金智能监管平台开发，含大数据分析引擎、规则审核引擎、可视化监管大屏',
    sources: {
      projectName: '第一章 公告 P1',
      purchaser: '第一章 公告 P1',
      budget: '第二章 投标人须知 P4',
      payMethod: '第二章 投标人须知 P6',
      signupTime: '第一章 公告 P2',
      openTime: '第一章 公告 P2',
      period: '第二章 投标人须知 P5',
      projectScope: '第三章 功能需求 P8',
      agent: '第一章 公告 P1'
    }
  }
]

/**
 * 实质性条款汇总模拟数据（表2）
 * 条款类型：deny=否决性, hard=硬性约束, must=实质性响应
 */
export const MOCK_CLAUSE_LIST = [
  {
    projectId: 1,
    clauses: [
      { no: 'C001', type: 'deny', content: '投标人必须具备信息系统安全集成服务资质', require: '须提供有效资质证书复印件', chapter: '第三章', page: 'P10', origin: '...不具备信息系统安全集成服务资质的投标人，其投标将被否决...' },
      { no: 'C002', type: 'deny', content: '项目负责人必须持有CISP或CISM证书', require: '须提供证书原件及社保证明', chapter: '第三章', page: 'P11', origin: '...项目负责人须持有CISP或CISM认证，否则视为无效投标...' },
      { no: 'C003', type: 'hard', content: '投标报价不得高于最高限价176万元', require: '报价超出限价视为废标', chapter: '第二章', page: 'P8', origin: '...投标报价超出预算金额的投标文件按废标处理...' },
      { no: 'C004', type: 'must', content: '须提供7×24小时安全监控服务', require: '服务方案中须明确监控覆盖时段', chapter: '第三章', page: 'P12', origin: '...投标人须承诺提供7×24小时不间断安全监控服务...' },
      { no: 'C005', type: 'hard', content: '质保期不得少于2年', require: '合同中须明确质保期限', chapter: '第二章', page: 'P9', origin: '...质保期不少于2年，自验收合格之日起计算...' }
    ]
  },
  {
    projectId: 2,
    clauses: [
      { no: 'C001', type: 'deny', content: '投标人须具有公路交通工程专业承包资质', require: '须提供资质证书正本复印件', chapter: '第三章', page: 'P9', origin: '...不具备公路交通工程专业承包资质的投标将被否决...' },
      { no: 'C002', type: 'hard', content: '信号机须通过公安部交通检测中心认证', require: '须提供检测报告', chapter: '第三章', page: 'P11', origin: '...信号机设备须持有公安部交通检测中心出具的检测合格报告...' },
      { no: 'C003', type: 'must', content: '须提供本地化运维团队不少于5人', require: '须提供人员名单及社保证明', chapter: '第三章', page: 'P13', origin: '...投标人须在本地配置不少于5人的运维团队...' },
      { no: 'C004', type: 'deny', content: '投标保证金15万元未按时到账视为弃权', require: '须在截止时间前到账', chapter: '第二章', page: 'P5', origin: '...未按时足额缴纳投标保证金的投标将被拒绝...' },
      { no: 'C005', type: 'hard', content: '系统响应时间不超过200ms', require: '须提供性能测试报告', chapter: '第三章', page: 'P15', origin: '...系统平均响应时间须控制在200毫秒以内...' }
    ]
  },
  {
    projectId: 3,
    clauses: [
      { no: 'C001', type: 'deny', content: '投标人须持有涉密信息系统集成资质乙级以上', require: '须提供有效资质证书', chapter: '第三章', page: 'P8', origin: '...不具备涉密信息系统集成资质乙级及以上的投标将被否决...' },
      { no: 'C002', type: 'must', content: '须提供等保三级测评方案', require: '方案需涵盖物理、网络、应用安全', chapter: '第三章', page: 'P10', origin: '...投标人须提供完整的等保三级测评实施方案...' },
      { no: 'C003', type: 'hard', content: '容灾RTO≤4小时，RPO≤1小时', require: '须提供容灾切换测试报告', chapter: '第三章', page: 'P12', origin: '...容灾系统RTO不超过4小时，RPO不超过1小时...' },
      { no: 'C004', type: 'deny', content: '核心设备须为国产自主可控品牌', require: '须提供设备产地证明', chapter: '第四章', page: 'P14', origin: '...核心计算和存储设备须采用国产自主可控品牌...' },
      { no: 'C005', type: 'must', content: '须提供3年免费质保及技术支持', require: '合同中须明确质保条款', chapter: '第二章', page: 'P6', origin: '...投标人须承诺提供不少于3年的免费质保及技术支持...' }
    ]
  },
  {
    projectId: 4,
    clauses: [
      { no: 'C001', type: 'deny', content: '投标人须具备消防工程一级资质', require: '须提供资质证书原件', chapter: '第三章', page: 'P11', origin: '...不具备消防工程一级资质的投标将被否决...' },
      { no: 'C002', type: 'hard', content: '系统可用性不低于99.99%', require: '须提供SLA承诺书', chapter: '第三章', page: 'P14', origin: '...系统年可用率须达到99.99%以上...' },
      { no: 'C003', type: 'must', content: '须配备不少于3名持有消防设施操作员证书的运维人员', require: '须提供人员证书及社保证明', chapter: '第三章', page: 'P16', origin: '...运维团队须配备不少于3名持证消防设施操作员...' },
      { no: 'C004', type: 'deny', content: 'GIS平台须支持国产坐标系CGCS2000', require: '须提供技术白皮书', chapter: '第四章', page: 'P18', origin: '...GIS平台须原生支持CGCS2000坐标系，不支持者视为无效...' },
      { no: 'C005', type: 'hard', content: '移动终端须通过IP68防护等级认证', require: '须提供检测报告', chapter: '第四章', page: 'P20', origin: '...移动指挥终端须达到IP68防护等级...' }
    ]
  },
  {
    projectId: 5,
    clauses: [
      { no: 'C001', type: 'deny', content: '投标人须持有CMMI3级及以上认证', require: '须提供有效认证证书', chapter: '第三章', page: 'P9', origin: '...不具备CMMI3级及以上认证的投标将被否决...' },
      { no: 'C002', type: 'must', content: '须对接国家医保信息平台', require: '须提供接口对接方案', chapter: '第三章', page: 'P11', origin: '...系统须实现与国家医保信息平台的标准接口对接...' },
      { no: 'C003', type: 'hard', content: '数据脱敏后才能用于模型训练', require: '须提供数据安全方案', chapter: '第三章', page: 'P13', origin: '...用于模型训练的数据须经过脱敏处理...' },
      { no: 'C004', type: 'deny', content: '核心算法不得使用境外开源框架', require: '须提供技术自主性说明', chapter: '第四章', page: 'P15', origin: '...核心算法不得依赖境外开源框架，否则视为不合格...' },
      { no: 'C005', type: 'must', content: '须提供5年数据存储和查询服务', require: '合同中须明确数据保留期限', chapter: '第二章', page: 'P7', origin: '...投标人须承诺提供不少于5年的数据存储和查询服务...' }
    ]
  }
]

/**
 * 商务资质&人员&业绩要求模拟数据（表3）
 * 要求类别：ent=企业资质, per=人员资质, perf=业绩要求, fin=财务要求, biz=商务限制
 */
export const MOCK_BIZ_REQ_LIST = [
  {
    projectId: 1,
    requirements: [
      { no: 'B001', cat: 'ent', content: '信息系统安全集成服务资质三级及以上', level: '三级及以上', relScore: 'S003', chapter: '第三章', page: 'P10', origin: '...投标人须持有信息系统安全集成服务资质三级及以上...' },
      { no: 'B002', cat: 'ent', content: 'ISO27001信息安全管理体系认证', level: '有效认证', relScore: 'S003', chapter: '第三章', page: 'P10', origin: '...须持有有效的ISO27001信息安全管理体系认证证书...' },
      { no: 'B003', cat: 'per', content: '项目负责人持有CISP或CISM证书', level: 'CISP/CISM', relScore: 'S005', chapter: '第三章', page: 'P11', origin: '...项目负责人须持有CISP或CISM证书...' },
      { no: 'B004', cat: 'per', content: '至少配备3名具有CISP证书的安全工程师', level: 'CISP', relScore: 'S006', chapter: '第三章', page: 'P13', origin: '...配备安全工程师不少于3名，均须持有CISP...' },
      { no: 'B005', cat: 'perf', content: '近三年内完成过1项200万元以上网络安全运维项目', level: '合同额≥200万', relScore: 'S004', chapter: '第三章', page: 'P14', origin: '...近三年完成同类项目合同金额不低于200万元...' }
    ]
  },
  {
    projectId: 2,
    requirements: [
      { no: 'B001', cat: 'ent', content: '公路交通工程专业承包二级及以上资质', level: '二级及以上', relScore: 'S003', chapter: '第三章', page: 'P9', origin: '...须持有公路交通工程专业承包二级及以上资质...' },
      { no: 'B002', cat: 'ent', content: '电子与智能化工程专业承包二级', level: '二级', relScore: 'S003', chapter: '第三章', page: 'P10', origin: '...须持有电子与智能化工程专业承包二级资质...' },
      { no: 'B003', cat: 'per', content: '项目经理须持有一级建造师（公路工程）证书', level: '一级建造师', relScore: 'S005', chapter: '第三章', page: 'P12', origin: '...项目经理须持有一级建造师（公路工程）执业资格...' },
      { no: 'B004', cat: 'perf', content: '近三年完成不少于2个同类智慧交通项目', level: '≥2项', relScore: 'S004', chapter: '第三章', page: 'P14', origin: '...近三年完成不少于2个智慧交通信号控制类项目...' },
      { no: 'B005', cat: 'biz', content: '投标报价不得低于成本价，不得高于520万元', level: '≤520万', relScore: '—', chapter: '第二章', page: 'P5', origin: '...投标报价不得超出预算金额...' }
    ]
  },
  {
    projectId: 3,
    requirements: [
      { no: 'B001', cat: 'ent', content: '涉密信息系统集成资质乙级及以上', level: '乙级及以上', relScore: 'S003', chapter: '第三章', page: 'P8', origin: '...须持有涉密信息系统集成资质乙级及以上...' },
      { no: 'B002', cat: 'ent', content: '云计算服务安全评估认证', level: '增强级', relScore: 'S003', chapter: '第三章', page: 'P9', origin: '...须通过云计算服务安全评估（增强级）...' },
      { no: 'B003', cat: 'per', content: '技术负责人须持有CISSP证书', level: 'CISSP', relScore: 'S005', chapter: '第三章', page: 'P11', origin: '...技术负责人须持有CISSP认证...' },
      { no: 'B004', cat: 'perf', content: '近三年完成1个500万元以上政务云项目', level: '合同额≥500万', relScore: 'S004', chapter: '第三章', page: 'P13', origin: '...近三年完成政务云项目合同金额不低于500万元...' },
      { no: 'B005', cat: 'fin', content: '近三年年均营业额不低于2000万元', level: '年均≥2000万', relScore: '—', chapter: '第三章', page: 'P14', origin: '...近三年年均营业额不低于2000万元人民币...' }
    ]
  },
  {
    projectId: 4,
    requirements: [
      { no: 'B001', cat: 'ent', content: '消防工程一级资质', level: '一级', relScore: 'S003', chapter: '第三章', page: 'P11', origin: '...须持有消防工程一级资质...' },
      { no: 'B002', cat: 'ent', content: 'ITSS信息技术服务运行维护二级', level: '二级', relScore: 'S003', chapter: '第三章', page: 'P12', origin: '...须持有ITSS运行维护二级及以上认证...' },
      { no: 'B003', cat: 'per', content: '项目经理须持有PMP证书', level: 'PMP', relScore: 'S005', chapter: '第三章', page: 'P15', origin: '...项目经理须持有PMP项目管理专业人士认证...' },
      { no: 'B004', cat: 'perf', content: '近三年完成2个1000万元以上应急指挥系统项目', level: '合同额≥1000万', relScore: 'S004', chapter: '第三章', page: 'P17', origin: '...近三年完成应急指挥系统项目不少于2个，合同额不低于1000万...' },
      { no: 'B005', cat: 'biz', content: '质保期不少于3年，质保期内免费维护', level: '≥3年', relScore: '—', chapter: '第二章', page: 'P8', origin: '...质保期不少于3年，质保期内提供免费维护...' }
    ]
  },
  {
    projectId: 5,
    requirements: [
      { no: 'B001', cat: 'ent', content: 'CMMI3级及以上认证', level: 'CMMI3级', relScore: 'S003', chapter: '第三章', page: 'P9', origin: '...须持有CMMI3级及以上认证...' },
      { no: 'B002', cat: 'ent', content: '软件企业认定证书', level: '有效认定', relScore: 'S003', chapter: '第三章', page: 'P10', origin: '...须持有有效的软件企业认定证书...' },
      { no: 'B003', cat: 'per', content: '项目技术负责人须持有系统架构设计师证书', level: '架构师', relScore: 'S005', chapter: '第三章', page: 'P12', origin: '...项目技术负责人须持有系统架构设计师资格证书...' },
      { no: 'B004', cat: 'perf', content: '近三年完成1个医保信息化项目', level: '医保类项目', relScore: 'S004', chapter: '第三章', page: 'P14', origin: '...近三年完成医保信息化项目不少于1个...' },
      { no: 'B005', cat: 'fin', content: '近三年年均营业额不低于1000万元', level: '年均≥1000万', relScore: '—', chapter: '第三章', page: 'P15', origin: '...近三年年均营业额不低于1000万元人民币...' }
    ]
  }
]

/**
 * 商务评分细则模拟数据（表4）
 * 关联表3中的资质/人员/业绩要求编号
 */
export const MOCK_SCORE_LIST = [
  {
    projectId: 1,
    scores: [
      { no: 'S001', factor: '价格评审', content: '价格分=满分×（基准价/投标价）', score: 40, relB: '—', relP: '—', relPerf: '—', chapter: '第二章', page: 'P9', origin: '...价格评分采用...计算公式...' },
      { no: 'S002', factor: '技术方案', content: '技术方案完整性、针对性、可行性综合评分', score: 20, relB: '—', relP: 'B003,B004', relPerf: '—', chapter: '第二章', page: 'P9', origin: '...技术方案满分20分...' },
      { no: 'S003', factor: '资质实力', content: '提供信息系统安全集成服务资质三级得3分，二级及以上得5分', score: 5, relB: 'B001,B002', relP: '—', relPerf: '—', chapter: '第二章', page: 'P10', origin: '...资质满分5分...' },
      { no: 'S004', factor: '业绩能力', content: '每提供1项200万以上同类业绩得3分，最高得9分', score: 9, relB: '—', relP: '—', relPerf: 'B005', chapter: '第二章', page: 'P10', origin: '...业绩评分标准...' },
      { no: 'S005', factor: '人员配置', content: '项目负责人持CISP得2分，持CISM得3分', score: 3, relB: '—', relP: 'B003', relPerf: '—', chapter: '第二章', page: 'P11', origin: '...项目负责人资质评分...' }
    ]
  },
  {
    projectId: 2,
    scores: [
      { no: 'S001', factor: '价格评审', content: '价格分=满分×（基准价/投标价）', score: 30, relB: '—', relP: '—', relPerf: '—', chapter: '第二章', page: 'P6', origin: '...价格评分采用低价优先法...' },
      { no: 'S002', factor: '技术方案', content: '技术方案完整性、先进性、可行性评分', score: 25, relB: '—', relP: 'B003', relPerf: '—', chapter: '第二章', page: 'P7', origin: '...技术方案满分25分...' },
      { no: 'S003', factor: '资质实力', content: '公路交通工程专业承包一级得5分，二级得3分', score: 5, relB: 'B001,B002', relP: '—', relPerf: '—', chapter: '第二章', page: 'P8', origin: '...资质评分标准...' },
      { no: 'S004', factor: '业绩能力', content: '每提供1项同类业绩得4分，最高得12分', score: 12, relB: '—', relP: '—', relPerf: 'B004', chapter: '第二章', page: 'P8', origin: '...业绩评分标准...' },
      { no: 'S005', factor: '人员配置', content: '项目经理持一级建造师得5分', score: 5, relB: '—', relP: 'B003', relPerf: '—', chapter: '第二章', page: 'P9', origin: '...项目经理资质评分...' }
    ]
  },
  {
    projectId: 3,
    scores: [
      { no: 'S001', factor: '价格评审', content: '价格分=满分×（基准价/投标价）', score: 30, relB: '—', relP: '—', relPerf: '—', chapter: '第二章', page: 'P5', origin: '...价格评分公式...' },
      { no: 'S002', factor: '技术方案', content: '云架构方案合理性、安全性、可扩展性评分', score: 20, relB: '—', relP: 'B003', relPerf: '—', chapter: '第二章', page: 'P6', origin: '...技术方案满分20分...' },
      { no: 'S003', factor: '资质实力', content: '涉密乙级得3分，甲级得5分；云安全增强级加3分', score: 8, relB: 'B001,B002', relP: '—', relPerf: '—', chapter: '第二章', page: 'P6', origin: '...资质评分标准...' },
      { no: 'S004', factor: '业绩能力', content: '每提供1个500万以上政务云业绩得5分，最高10分', score: 10, relB: '—', relP: '—', relPerf: 'B004', chapter: '第二章', page: 'P7', origin: '...业绩评分标准...' },
      { no: 'S005', factor: '服务承诺', content: '承诺7×24响应得3分，4小时到场得2分', score: 5, relB: '—', relP: '—', relPerf: '—', chapter: '第二章', page: 'P7', origin: '...服务承诺评分...' }
    ]
  },
  {
    projectId: 4,
    scores: [
      { no: 'S001', factor: '价格评审', content: '价格分=满分×（基准价/投标价）', score: 30, relB: '—', relP: '—', relPerf: '—', chapter: '第二章', page: 'P7', origin: '...价格评分公式...' },
      { no: 'S002', factor: '技术方案', content: '指挥系统架构合理性、先进性评分', score: 25, relB: '—', relP: 'B003', relPerf: '—', chapter: '第二章', page: 'P8', origin: '...技术方案满分25分...' },
      { no: 'S003', factor: '资质实力', content: '消防一级得5分，ITSS二级加3分', score: 8, relB: 'B001,B002', relP: '—', relPerf: '—', chapter: '第二章', page: 'P9', origin: '...资质评分标准...' },
      { no: 'S004', factor: '业绩能力', content: '每提供1个1000万以上应急指挥业绩得6分，最高12分', score: 12, relB: '—', relP: '—', relPerf: 'B004', chapter: '第二章', page: 'P9', origin: '...业绩评分标准...' },
      { no: 'S005', factor: '人员配置', content: '项目经理持PMP得5分', score: 5, relB: '—', relP: 'B003', relPerf: '—', chapter: '第二章', page: 'P10', origin: '...项目经理资质评分...' }
    ]
  },
  {
    projectId: 5,
    scores: [
      { no: 'S001', factor: '价格评审', content: '价格分=满分×（基准价/投标价）', score: 30, relB: '—', relP: '—', relPerf: '—', chapter: '第二章', page: 'P5', origin: '...价格评分公式...' },
      { no: 'S002', factor: '技术方案', content: '监管平台技术方案完整性、智能算法先进性评分', score: 25, relB: '—', relP: 'B003', relPerf: '—', chapter: '第二章', page: 'P6', origin: '...技术方案满分25分...' },
      { no: 'S003', factor: '资质实力', content: 'CMMI3级得3分，4级得5分，5级得8分', score: 8, relB: 'B001,B002', relP: '—', relPerf: '—', chapter: '第二章', page: 'P6', origin: '...资质评分标准...' },
      { no: 'S004', factor: '业绩能力', content: '每提供1个医保信息化业绩得5分，最高10分', score: 10, relB: '—', relP: '—', relPerf: 'B004', chapter: '第二章', page: 'P7', origin: '...业绩评分标准...' },
      { no: 'S005', factor: '数据安全', content: '数据脱敏方案完整得3分，加密方案合理得2分', score: 5, relB: '—', relP: '—', relPerf: '—', chapter: '第二章', page: 'P7', origin: '...数据安全评分...' }
    ]
  }
]

/**
 * 条款类型标签样式映射：clauseType（API中文值）→ CSS类名
 * key与后端枚举值一致：否决性 / 硬性约束 / 实质性响应
 */
export const CLAUSE_TYPE_TAG_MAP = {
  '否决性': 'tag-deny',
  '硬性约束': 'tag-hard',
  '实质性响应': 'tag-must'
}

/**
 * 要求类别标签样式映射：reqCategory（API中文值）→ CSS类名
 * key与后端枚举值一致：企业资质 / 人员资质 / 业绩 / 财务 / 商务限制
 */
export const BIZ_CAT_TAG_MAP = {
  '企业资质': 'tag-ent',
  '人员资质': 'tag-per',
  '业绩': 'tag-perf',
  '财务': 'tag-fin',
  '商务限制': 'tag-biz'
}
