/**
 * AI 智能助手前后端字段映射工具
 * 将后端接口返回结构转为页面组件所需格式
 */

/**
 * 解析状态映射为前端展示状态
 * @param {string} parseStatus 后端 parseStatus
 * @returns {string} ing|ok|fail|wait
 */
export function mapParseStatus(parseStatus) {
  const statusMap = { parsing: 'ing', parsed: 'ok', failed: 'fail' }
  return statusMap[parseStatus] || 'wait'
}

/**
 * 生成状态映射为前端步骤
 * @param {string} generateStatus 后端 generateStatus
 * @returns {number} 步骤索引 0-3
 */
export function mapGenerateStep(generateStatus) {
  if (generateStatus === 'generating') return 2
  if (generateStatus === 'completed') return 3
  return 0
}

/**
 * 检查状态映射
 * @param {string} checkStatus 后端 checkStatus
 * @returns {boolean} 是否检查完成
 */
export function isCheckCompleted(checkStatus) {
  return checkStatus === 'completed'
}

/**
 * 安全解析 JSON 字符串
 * @param {string|Object} jsonStr JSON 文本或对象
 * @returns {Object|string}
 */
export function tryParseJson(jsonStr) {
  if (!jsonStr) return ''
  if (typeof jsonStr === 'object') return jsonStr
  try {
    return JSON.parse(jsonStr)
  } catch (e) {
    return jsonStr
  }
}

/**
 * 资质要求字段格式化（兼容对象、数组、JSON 字符串）
 * @param {*} qualification 后端 qualificationReq
 * @returns {string}
 */
export function formatQualification(qualification) {
  const parsed = tryParseJson(qualification)
  if (!parsed) return '—'
  if (typeof parsed === 'string') {
    if (parsed === '[]' || parsed === '{}') return '—'
    return parsed
  }
  if (Array.isArray(parsed)) {
    if (!parsed.length) return '—'
    return parsed.map(item => {
      if (typeof item === 'string') return item
      if (item && typeof item === 'object') {
        return item.level || item.name || item.content || item.requirement || ''
      }
      return String(item)
    }).filter(Boolean).join('；') || '—'
  }
  if (typeof parsed === 'object') {
    return parsed.level || parsed.name || Object.values(parsed).filter(v => v && typeof v !== 'object').join('；') || '—'
  }
  return String(parsed)
}

/**
 * 将 AI 返回的风险项统一为 Tab 展示结构
 * @param {Array} items rawAi.riskItems
 * @returns {Array}
 */
export function normalizeRiskItems(items) {
  return (items || []).map(item => ({
    level: mapRiskLevel(item.riskLevel || item.level),
    content: item.riskTitle || item.riskDescription || item.content || '',
    source: item.clauseSource || item.riskType || item.source || '',
    suggestion: item.suggestion || ''
  }))
}

/**
 * 风险等级归一化
 * @param {string} level 原始等级
 * @returns {string}
 */
function mapRiskLevel(level) {
  const map = {
    high: 'high', medium: 'med', med: 'med', low: 'low',
    高: 'high', 中: 'med', 低: 'low'
  }
  return map[level] || level || 'low'
}

/**
 * 将后端解析记录转为页面展示结构
 * @param {Object} data 后端 BidParseResult
 * @returns {Object} 页面用解析结果
 */
export function transformParseResult(data) {
  const qualification = tryParseJson(data.qualificationReq)
  const scoringCriteria = tryParseJson(data.scoringCriteria)
  const commercialTerms = tryParseJson(data.commercialTerms)
  const scheduleReq = tryParseJson(data.scheduleReq)
  const technicalParams = tryParseJson(data.technicalParams)
  const rawAi = tryParseJson(data.rawAiResponse)
  const budget = (commercialTerms && commercialTerms.budget) || (rawAi && rawAi.budget) || ''
  const deadline = (commercialTerms && commercialTerms.deadline) || (rawAi && rawAi.deadline) || ''
  return {
    ...data,
    projectId: data.projectId != null ? String(data.projectId) : '',
    projectName: data.projectSummary || '',
    bidNo: (rawAi && rawAi.bidNo) || '',
    budget,
    deadline,
    duration: (scheduleReq && scheduleReq.duration) || (rawAi && rawAi.duration) || '',
    evaluation: (rawAi && rawAi.evaluation) || '综合评分法',
    qualification: formatQualification(qualification),
    commercialTerms: (commercialTerms && typeof commercialTerms === 'object')
      ? { ...commercialTerms, budget: commercialTerms.budget || budget, deadline: commercialTerms.deadline || deadline }
      : { budget, deadline },
    scheduleReq,
    technicalParams: technicalParams && typeof technicalParams === 'object' ? technicalParams : (rawAi && rawAi.technicalParams) || {},
    rawAiParsed: rawAi || {},
    riskItems: normalizeRiskItems((rawAi && rawAi.riskItems) || []),
    scoreItems: buildScoreItems(scoringCriteria)
  }
}

/**
 * 评分标准转表格行
 * @param {Object|Array} scoringCriteria 评分标准
 * @returns {Array}
 */
export function buildScoreItems(scoringCriteria) {
  if (!scoringCriteria) return []
  if (Array.isArray(scoringCriteria)) {
    return scoringCriteria.map(item => ({
      name: item.name || item.itemName || '',
      score: item.score || 0,
      weight: item.weight || '',
      scoringMethod: item.scoringMethod || '',
      keyPoints: item.keyPoints || [],
      covered: item.covered !== false
    }))
  }
  if (typeof scoringCriteria === 'object') {
    return Object.keys(scoringCriteria).map(name => ({
      name,
      score: scoringCriteria[name],
      weight: '',
      scoringMethod: '',
      keyPoints: [],
      covered: name !== 'BIM应用方案'
    }))
  }
  return []
}

/**
 * 后端风险列表转详情 Tab 展示格式
 * @param {Array} rows 后端 BidRiskAlert 列表
 * @returns {Array}
 */
export function mapRiskRows(rows) {
  return (rows || []).map(row => ({
    level: row.riskLevel === 'medium' ? 'med' : (row.riskLevel || 'low'),
    content: row.riskContent || row.riskTitle || '',
    source: row.clauseSource || row.riskType || '',
    suggestion: row.suggestion || ''
  }))
}

/**
 * 后端检查明细 JSON 转前端 Check 组件格式
 * @param {Object} data 后端 BidCheckReport
 * @returns {Object|null}
 */
export function transformCheckResult(data) {
  if (!data) return null
  const rawDetail = tryParseJson(data.checkDetail || data.checkResult)
  const dimensions = mapCheckDimensions(rawDetail, data.totalScore)
  const issues = mapCheckIssues((rawDetail && rawDetail.issues) || [])
  const coverage = mapCheckCoverage((rawDetail && rawDetail.coverage) || [])
  const highCount = data.highIssueCount || 0
  const medCount = data.mediumIssueCount || 0
  const lowCount = data.lowIssueCount || 0
  return {
    ...data,
    totalScore: data.totalScore || 0,
    totalScoreLabel: getScoreLabel(data.totalScore),
    errorCount: highCount,
    warnCount: medCount,
    okCount: lowCount,
    checkTime: data.updateTime || data.createTime || '',
    dimensions,
    issues,
    coverage,
    history: (rawDetail && rawDetail.history) || []
  }
}

/**
 * 检查维度字段对齐（code → key）
 * @param {Object} rawDetail 检查明细
 * @param {number} totalScore 综合评分
 * @returns {Array}
 */
function mapCheckDimensions(rawDetail, totalScore) {
  const dims = (rawDetail && rawDetail.dimensions) || []
  const mapped = dims.map(d => ({
    key: d.code || d.key || d.name,
    name: d.name,
    score: d.score,
    status: d.status,
    issueCount: d.issueCount || 0
  }))
  if (mapped.length && !mapped.find(d => d.key === 'all')) {
    mapped.unshift({
      key: 'all',
      name: '综合评分',
      score: totalScore || 0,
      status: (totalScore || 0) >= 80 ? 'ok' : 'warn',
      issueCount: mapped.reduce((sum, d) => sum + (d.issueCount || 0), 0)
    })
  }
  return mapped
}

/**
 * 检查问题列表字段对齐（severity → sev）
 * @param {Array} issues 后端问题列表
 * @returns {Array}
 */
function mapCheckIssues(issues) {
  return issues.map((item, idx) => ({
    id: item.id || ('i' + (idx + 1)),
    dim: item.dim,
    sev: item.severity === 'medium' ? 'med' : (item.severity || item.sev || 'low'),
    desc: item.desc || item.description || '',
    detail: item.location || item.detail || '',
    fix: item.suggestion || item.fix || '',
    acked: false
  }))
}

/**
 * 评分点覆盖字段对齐
 * @param {Array} coverage 后端覆盖列表
 * @returns {Array}
 */
function mapCheckCoverage(coverage) {
  return coverage.map(item => {
    const status = item.status === 'covered' || item.status === 'ok' ? 'ok'
      : (item.status === 'uncovered' || item.status === 'fail' ? 'fail' : 'warn')
    return {
      label: item.name || item.label || '',
      status,
      text: item.text || (status === 'ok' ? '已覆盖' : (status === 'fail' ? '未覆盖' : '部分覆盖'))
    }
  })
}

/**
 * 综合评分文案
 * @param {number} score 分数
 * @returns {string}
 */
export function getScoreLabel(score) {
  if (score >= 90) return '优秀'
  if (score >= 70) return '良好'
  if (score >= 60) return '合格'
  return '不合格'
}

/**
 * 模板推荐列表转前端卡片格式
 * @param {Array} templates 后端 BidTemplate 列表
 * @returns {Array}
 */
export function mapTemplateList(templates) {
  return (templates || []).map((tpl, idx) => ({
    id: String(tpl.id),
    name: tpl.templateName || tpl.name || '未命名模板',
    desc: tpl.description || tpl.industry || '',
    match: Math.max(95 - idx * 8, 60),
    tag: idx === 0 ? '推荐' : '',
    docType: tpl.templateType || tpl.industry || ''
  }))
}

/**
 * 极简 Markdown 转换 HTML 解析器（支持标题、列表、引用、表格和换行等标书常规排版）
 */
function simpleMarkdownToHtml(md) {
  if (!md) return ''
  let html = ''
  const lines = md.split('\n')
  let inList = false
  let inTable = false
  let tableHeaders = []
  let tableRows = []

  for (let i = 0; i < lines.length; i++) {
    let line = lines[i].trim()

    // 1. 处理表格
    if (line.startsWith('|')) {
      if (inList) {
        html += '</ul>'
        inList = false
      }
      // 忽略类似 |---|---| 这样的分隔线
      if (line.match(/^\|[\s-|-]*\|$/)) {
        continue
      }
      inTable = true
      const cells = line.split('|').map(c => c.trim()).filter((_, idx, arr) => idx > 0 && idx < arr.length - 1)
      if (tableHeaders.length === 0) {
        tableHeaders = cells
      } else {
        tableRows.push(cells)
      }
      continue
    } else {
      if (inTable) {
        // 输出积累的表格
        html += '<table style="width:100%; border-collapse:collapse; margin: 15px 0; font-size:13px; text-align:left; border:1px solid #e0e6f0;">'
        if (tableHeaders.length) {
          html += '<thead style="background:#f4f7fa; color:#1c3a6e; font-weight:700;"><tr>'
          tableHeaders.forEach(h => {
            html += `<th style="padding:10px; border:1px solid #e0e6f0;">${h}</th>`
          })
          html += '</tr></thead>'
        }
        html += '<tbody>'
        tableRows.forEach(row => {
          html += '<tr>'
          row.forEach(c => {
            html += `<td style="padding:10px; border:1px solid #e0e6f0; color:#444;">${c}</td>`
          })
          html += '</tr>'
        })
        html += '</tbody></table>'
        inTable = false
        tableHeaders = []
        tableRows = []
      }
    }

    // 2. 处理标题
    if (line.startsWith('### ')) {
      if (inList) { html += '</ul>'; inList = false }
      html += `<h4 style="color:#1c3a6e; font-size:14px; margin-top:16px; margin-bottom:8px; font-weight:700;">${line.substring(4)}</h4>`
    } else if (line.startsWith('## ')) {
      if (inList) { html += '</ul>'; inList = false }
      html += `<h3 style="color:#1c3a6e; font-size:16px; margin-top:20px; border-left:3px solid #1c3a6e; padding-left:8px; margin-bottom:10px; font-weight:700;">${line.substring(3)}</h3>`
    } else if (line.startsWith('# ')) {
      if (inList) { html += '</ul>'; inList = false }
      html += `<h2 style="color:#1c3a6e; font-size:18px; margin-top:24px; border-bottom:2px solid #e8edf5; padding-bottom:6px; margin-bottom:12px; font-weight:700;">${line.substring(2)}</h2>`
    }
    // 3. 处理无序列表
    else if (line.startsWith('- ') || line.startsWith('* ')) {
      if (!inList) {
        html += '<ul style="margin:8px 0; padding-left:20px; color:#444; line-height:1.6;">'
        inList = true
      }
      html += `<li style="margin-bottom:4px;">${line.substring(2)}</li>`
    }
    // 4. 处理引用
    else if (line.startsWith('> ')) {
      if (inList) { html += '</ul>'; inList = false }
      html += `<blockquote style="margin:10px 0; padding:10px 15px; background:#f8fafc; border-left:4px solid #e07b3a; color:#555; border-radius:0 4px 4px 0; font-size:13px;">${line.substring(2)}</blockquote>`
    }
    // 5. 处理空行
    else if (line === '') {
      if (inList) {
        html += '</ul>'
        inList = false
      }
    }
    // 6. 普通文本
    else {
      if (inList) {
        html += '</ul>'
        inList = false
      }
      html += `<p style="line-height:1.6; color:#444; font-size:13px; margin:8px 0; text-indent:0px;">${line}</p>`
    }
  }

  // 兜底处理未闭合的列表或表格
  if (inList) html += '</ul>'
  if (inTable) {
    html += '<table style="width:100%; border-collapse:collapse; margin: 15px 0; font-size:13px; text-align:left; border:1px solid #e0e6f0;">'
    if (tableHeaders.length) {
      html += '<thead style="background:#f4f7fa; color:#1c3a6e; font-weight:700;"><tr>'
      tableHeaders.forEach(h => {
        html += `<th style="padding:10px; border:1px solid #e0e6f0;">${h}</th>`
      })
      html += '</tr></thead>'
    }
    html += '<tbody>'
    tableRows.forEach(row => {
      html += '<tr>'
      row.forEach(c => {
        html += `<td style="padding:10px; border:1px solid #e0e6f0; color:#444;">${c}</td>`
      })
      html += '</tr>'
    })
    html += '</tbody></table>'
  }

  return html
}

/**
 * 生成内容 JSON 转章节编辑区
 * @param {string|Object} generatedContent 后端生成内容
 * @returns {Object} sections 与 sectionContents
 */
export function mapGeneratedContent(generatedContent) {
  const content = tryParseJson(generatedContent)
  if (!content || typeof content !== 'object') {
    return {
      sections: [
        { key: 'letter', title: '投标函', chapter: '第一章', aiGenerated: true },
        { key: 'tech', title: '技术方案', chapter: '第四章', aiGenerated: true }
      ],
      sectionContents: {
        letter: '<p>（暂无生成内容）</p>',
        tech: '<p>（暂无生成内容）</p>'
      }
    }
  }

  // 1. 如果是新多步编排方案，包含 outline / chapters / deviationItems 等键
  if (content.outline || content.chapters || content.deviationItems) {
    const sections = []
    const sectionContents = {}

    // A. 放入美化的大纲规划
    if (content.outline) {
      const outlineObj = typeof content.outline === 'string' ? tryParseJson(content.outline) : content.outline
      const outlineTemplateName = outlineObj.templateName || content.templateName || '标准投标文件模板'
      const outlineChapters = outlineObj.chapters || []
      
      sections.push({
        key: 'outline_plan',
        title: '文档大纲规划',
        chapter: '大纲策划',
        aiGenerated: true
      })

      let html = `<div style="padding: 10px 5px;">
        <h3 style="color:#1c3a6e; margin-top:0; border-bottom: 2px solid #e8edf5; padding-bottom: 8px; display:flex; align-items:center;">
          <span style="font-size: 20px; margin-right: 8px;">📑</span> 投标文件大纲规划与配置要点
        </h3>
        <p style="font-size:13px; color:#555; margin-bottom: 15px;">
          基准模板：<strong style="color:#1c3a6e;">${outlineTemplateName}</strong>
        </p>
        <table style="width:100%; border-collapse:collapse; font-size:13px; text-align:left; border:1px solid #e0e6f0; border-radius: 4px; overflow: hidden;">
          <thead style="background:#f4f7fa; color:#1c3a6e; font-weight:700;">
            <tr>
              <th style="padding:12px 10px; border:1px solid #e0e6f0; width: 180px;">章节名称</th>
              <th style="padding:12px 10px; border:1px solid #e0e6f0;">章节核心要点</th>
              <th style="padding:12px 10px; border:1px solid #e0e6f0; width: 140px;">RAG检索关键词</th>
              <th style="padding:12px 10px; border:1px solid #e0e6f0; width: 80px; text-align:right;">预计字数</th>
            </tr>
          </thead>
          <tbody>`

      outlineChapters.forEach(chap => {
        const points = Array.isArray(chap.keyPoints) ? chap.keyPoints : [chap.keyPoints]
        const pointsHtml = points.map(p => `<li style="margin-bottom:4px;">${p}</li>`).join('')
        html += `<tr style="transition: background 0.2s;">
          <td style="padding:12px 10px; border:1px solid #e0e6f0; font-weight:600; color:#1c3a6e;">${chap.title}</td>
          <td style="padding:12px 10px; border:1px solid #e0e6f0;">
            <ul style="margin:0; padding-left:16px; color:#444; line-height:1.5;">${pointsHtml}</ul>
          </td>
          <td style="padding:12px 10px; border:1px solid #e0e6f0; color:#666;">
            <span style="background:#eef2f6; padding:2px 6px; border-radius:3px; font-size:11px;">${chap.keywords || '标书结构'}</span>
          </td>
          <td style="padding:12px 10px; border:1px solid #e0e6f0; text-align:right; font-weight:bold; color:#e07b3a;">${chap.estimatedWords || 1000}字</td>
        </tr>`
      })

      html += `</tbody>
        </table>
      </div>`
      sectionContents['outline_plan'] = html
    }

    // B. 将分章正文独立拆解为各侧边菜单项
    if (content.chapters) {
      const chapsArray = typeof content.chapters === 'string' ? tryParseJson(content.chapters) : content.chapters
      if (Array.isArray(chapsArray)) {
        chapsArray.forEach((chap, idx) => {
          const key = `chap_${idx}`
          sections.push({
            key,
            title: chap.title || `未命名章节 ${idx + 1}`,
            chapter: `第 ${idx + 1} 章`,
            aiGenerated: true
          })
          sectionContents[key] = `<div style="padding: 10px 5px;">` + simpleMarkdownToHtml(chap.content) + `</div>`
        })
      } else if (typeof chapsArray === 'object' && chapsArray !== null) {
        Object.keys(chapsArray).forEach((title, idx) => {
          const key = `chap_${idx}`
          sections.push({
            key,
            title: title,
            chapter: `第 ${idx + 1} 节`,
            aiGenerated: true
          })
          sectionContents[key] = `<div style="padding: 10px 5px;">` + simpleMarkdownToHtml(chapsArray[title]) + `</div>`
        })
      }
    }

    // C. 偏离比对表放入独立菜单
    if (content.deviationItems) {
      const devsArray = typeof content.deviationItems === 'string' ? tryParseJson(content.deviationItems) : content.deviationItems
      if (Array.isArray(devsArray) && devsArray.length > 0) {
        sections.push({
          key: 'deviation_table',
          title: '商务与技术偏离表',
          chapter: '偏离响应',
          aiGenerated: true
        })

        let html = `<div style="padding: 10px 5px;">
          <h3 style="color:#1c3a6e; margin-top:0; border-bottom: 2px solid #e8edf5; padding-bottom: 8px; display:flex; align-items:center;">
            <span style="font-size: 20px; margin-right: 8px;">📋</span> 商务与技术条款偏离比对表
          </h3>
          <p style="font-size:13px; color:#555; margin-bottom: 15px;">
            AI 已根据招标要求及对应生成章节，自动提取和汇总条款偏离比对。
          </p>
          <table style="width:100%; border-collapse:collapse; font-size:13px; text-align:left; border:1px solid #e0e6f0; border-radius:4px; overflow:hidden;">
            <thead style="background:#f4f7fa; color:#1c3a6e; font-weight:700;">
              <tr>
                <th style="padding:12px 10px; border:1px solid #e0e6f0; width:220px;">招标要求条款</th>
                <th style="padding:12px 10px; border:1px solid #e0e6f0;">投标响应内容</th>
                <th style="padding:12px 10px; border:1px solid #e0e6f0; width:110px; text-align:center;">偏离类型</th>
                <th style="padding:12px 10px; border:1px solid #e0e6f0; width:120px;">来源章节</th>
              </tr>
            </thead>
            <tbody>`

        devsArray.forEach(d => {
          let badgeColor = '#27a65a'
          let badgeBg = '#e8f7ee'
          let label = '完全响应'

          if (d.deviationType === 'negative' || d.deviationType === '负偏离') {
            badgeColor = '#f56c6c'
            badgeBg = '#fef0f0'
            label = '负偏离'
          } else if (d.deviationType === 'positive' || d.deviationType === '正偏离') {
            badgeColor = '#409eff'
            badgeBg = '#ecf5ff'
            label = '正偏离'
          } else if (d.deviationType === 'neutral') {
            badgeColor = '#e6a23c'
            badgeBg = '#fdf6ec'
            label = '中性响应'
          }

          html += `<tr>
            <td style="padding:12px 10px; border:1px solid #e0e6f0; color:#2c3e50; font-weight:600;">${d.requirement}</td>
            <td style="padding:12px 10px; border:1px solid #e0e6f0; color:#555; line-height:1.5;">${d.response}</td>
            <td style="padding:12px 10px; border:1px solid #e0e6f0; text-align:center;">
              <span style="display:inline-block; padding:3px 10px; border-radius:20px; font-size:11px; font-weight:600; color:${badgeColor}; background:${badgeBg};">${label}</span>
            </td>
            <td style="padding:12px 10px; border:1px solid #e0e6f0; color:#666;">${d.sourceChapter || '—'}</td>
          </tr>`
        })

        html += `</tbody>
          </table>
        </div>`
        sectionContents['deviation_table'] = html
      }
    }

    return { sections, sectionContents }
  }

  // 2. 传统老结构兼容
  const sections = []
  const sectionContents = {}
  const keyTitleMap = {
    templateName: '模板名称',
    parseSummary: '项目概况',
    chapters: '技术方案章节',
    deviationItems: '偏离表',
    letter: '投标函',
    tech: '技术方案',
    commercial: '商务部分',
    qualification: '资质文件',
    servicePlan: '服务方案',
    teamPlan: '团队配置',
    riskResponse: '风险应对'
  }
  const keys = Object.keys(content)
  keys.forEach((key, idx) => {
    const val = content[key]
    const title = typeof val === 'object' ? (val.title || keyTitleMap[key] || key) : (keyTitleMap[key] || key)
    sections.push({
      key,
      title,
      chapter: '第' + (idx + 1) + '章',
      aiGenerated: true
    })
    sectionContents[key] = typeof val === 'string' ? val : (val.content || JSON.stringify(val))
  })
  if (!sections.length) {
    sectionContents.main = String(generatedContent)
    sections.push({ key: 'main', title: '生成草稿', chapter: '正文', aiGenerated: true })
  }
  return { sections, sectionContents }
}
