/**
 * Mock数据模块 - AI对话系统全部模拟数据
 * 包含对话列表、MCP服务器、Skill技能、Rule规则、对话消息等
 */

/* ── 对话列表Mock数据 ── */
export const mockChats = [
  { id: 1, name: '智慧园区方案讨论', model: 'deepseek', msgCount: 24, created: '2026-05-28 09:15', lastActive: '2026-06-02 08:45' },
  { id: 2, name: '微服务架构设计', model: 'deepseek', msgCount: 18, created: '2026-05-29 14:20', lastActive: '2026-06-01 16:30' },
  { id: 3, name: '数据库优化建议', model: 'glm', msgCount: 12, created: '2026-05-30 10:05', lastActive: '2026-06-01 11:20' },
  { id: 4, name: 'K8s部署问题排查', model: 'deepseek', msgCount: 32, created: '2026-05-30 15:40', lastActive: '2026-06-02 09:10' },
  { id: 5, name: 'Redis缓存策略', model: 'kimi', msgCount: 15, created: '2026-05-31 13:25', lastActive: '2026-06-01 09:40' }
]

/* ── MCP服务器Mock数据 ── */
export const mockMcpServers = [
  { id: 1, name: 'chrome-devtools', desc: 'Chrome DevTools 远程调试协议，支持页面操作与截图', connType: 'stdio', cmd: 'npx @anthropic-ai/chrome-devtools-mcp', url: '', env: { CHROME_PATH: '/usr/bin/google-chrome' }, enabled: true, online: true },
  { id: 2, name: 'filesystem', desc: '文件系统操作，支持读写、搜索、目录管理', connType: 'stdio', cmd: 'npx @anthropic-ai/filesystem-mcp', url: '', env: { ROOT_PATH: '/home/user/projects' }, enabled: true, online: true },
  { id: 3, name: 'mysql-server', desc: 'MySQL 数据库查询与DDL操作', connType: 'stdio', cmd: 'npx @anthropic-ai/mysql-mcp', url: '', env: { DB_HOST: 'localhost', DB_PORT: '3306' }, enabled: true, online: true },
  { id: 4, name: 'github-api', desc: 'GitHub API 集成，支持仓库、Issue、PR管理', connType: 'sse', cmd: '', url: 'http://localhost:4000/sse', env: { GITHUB_TOKEN: 'ghp_***' }, enabled: true, online: false },
  { id: 5, name: 'docker-manager', desc: 'Docker 容器与镜像管理', connType: 'stdio', cmd: 'npx @anthropic-ai/docker-mcp', url: '', env: { DOCKER_HOST: 'unix:///var/run/docker.sock' }, enabled: true, online: true }
]

/* ── Skill技能Mock数据 ── */
export const mockSkills = [
  { id: 1, name: 'web_search', desc: '网络搜索能力，支持关键词检索与结果摘要', mcp: 'chrome-devtools', enabled: true, content: '触发条件：用户询问需要搜索的信息\n执行：调用chrome-devtools进行网页搜索\n输出：搜索结果摘要列表' },
  { id: 2, name: 'file_read', desc: '读取本地文件内容，支持多种格式', mcp: 'filesystem', enabled: true, content: '触发条件：用户要求读取文件\n执行：使用filesystem MCP读取指定路径文件\n输出：文件内容文本' },
  { id: 3, name: 'db_query', desc: '数据库SQL查询执行', mcp: 'mysql-server', enabled: true, content: '触发条件：用户需要查询数据库\n执行：生成SQL并通过mysql-server执行\n输出：查询结果表格' },
  { id: 4, name: 'summarize', desc: '长文本摘要提取能力', mcp: '', enabled: true, content: '触发条件：用户提供长文本要求摘要\n执行：使用AI模型进行文本摘要\n输出：精简摘要文本' },
  { id: 5, name: 'translate', desc: '多语言翻译能力', mcp: '', enabled: true, content: '触发条件：用户要求翻译文本\n执行：调用翻译模型\n输出：翻译结果' }
]

/* ── Rule规则Mock数据 ── */
export const mockRules = [
  { id: 1, name: '禁止输出敏感信息', priority: 'high', content: 'AI不得输出任何涉及个人隐私、密码、密钥、身份证号等敏感信息。若用户请求此类信息，应拒绝并提示安全风险。', enabled: true, order: 1 },
  { id: 2, name: '中文优先回复', priority: 'high', content: '除非用户明确要求使用其他语言，AI应默认使用中文进行回复。技术术语可保留英文原文。', enabled: true, order: 2 },
  { id: 3, name: 'MCP工具调用透明化', priority: 'high', content: '当AI调用MCP工具时，必须向用户展示工具名称、调用参数和返回结果，保持操作透明。', enabled: true, order: 3 },
  { id: 4, name: '代码回复格式规范', priority: 'medium', content: '代码回复必须使用Markdown代码块格式，并标注语言类型。关键代码行需添加注释说明。', enabled: true, order: 4 },
  { id: 5, name: '限制单次回复长度', priority: 'medium', content: '单次回复内容不超过2000字。若需要更长内容，应主动分段输出并提示用户是否继续。', enabled: true, order: 5 }
]

/* ── 对话侧边栏列表Mock ── */
export const mockChatList = [
  { name: '智慧园区方案讨论', id: 0, model: 'deepseek' },
  { name: '微服务架构设计', id: 1, model: 'deepseek' },
  { name: '数据库优化建议', id: 2, model: 'glm' },
  { name: 'K8s部署问题排查', id: 3, model: 'deepseek' },
  { name: 'Redis缓存策略', id: 4, model: 'kimi' }
]

/* ── AI模拟回复内容 ── */
export const MOCK_REPLIES = [
  '根据您的需求，<strong>智慧园区综合管理平台</strong>的技术架构建议采用微服务模式。后端使用 Spring Cloud，前端使用 Vue3 + TypeScript，数据库选用 MySQL 8.0 + Redis 7.x 缓存层。',
  '关于<strong>设备管理模块</strong>，建议包含以下功能：<ul><li>IoT设备接入与协议适配</li><li>设备状态实时监控</li><li>异常告警与自动处理</li><li>设备生命周期管理</li></ul>',
  '针对<strong>能耗监控</strong>的需求，推荐使用时序数据库（如 TDengine）存储传感器数据，配合 Grafana 进行可视化展示，支持电力、水务、燃气的实时监控与趋势分析。',
  '<div class="mcp-tool-call"><span class="tool-name">🔧 MCP工具调用：query_database</span><div class="tool-result">查询结果：项目预算 ￥1,280,000.00，包含硬件40%、软件35%、实施15%、运维10%</div></div>根据数据库查询结果，项目预算分配合理，建议适当增加软件开发的占比以保障质量。',
  '关于<strong>安全要求</strong>，系统需满足等保二级：支持国密SM2/SM3/SM4算法，用户认证采用OAuth2.0 + JWT，接口传输全部使用HTTPS加密。'
]
