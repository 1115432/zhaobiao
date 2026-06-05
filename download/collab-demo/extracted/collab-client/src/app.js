import * as Y from 'yjs'
import { QuillBinding } from 'y-quill'
import { WebsocketProvider } from 'y-websocket'
import Quill from 'quill'

const USER_COLORS = [
  '#1c3a6e', '#25aac4', '#3aad6e', '#8a5fc8', '#e07b3a',
  '#c45757', '#4a7fc1', '#2d8c5a', '#d4a843', '#7b6db5'
]

const ROLES = ['项目经理', '投标专员', '财务人员', '技术顾问', '审核人员']

// WebSocket 服务器地址（部署时修改为实际地址）
const WS_URL = import.meta.env.VITE_WS_URL || 'ws://localhost:1234'

function getUserColor(name) {
  let hash = 0
  for (let i = 0; i < name.length; i++) {
    hash = name.charCodeAt(i) + ((hash << 5) - hash)
  }
  return USER_COLORS[Math.abs(hash) % USER_COLORS.length]
}

function showToast(msg) {
  const toast = document.getElementById('toast')
  toast.textContent = msg
  toast.style.display = 'block'
  setTimeout(() => { toast.style.display = 'none' }, 2000)
}

export function createApp() {
  let ydoc, ytext, provider, quill, binding
  let currentUsername = '张伟'
  let currentDocName = 'bid-tech-doc'

  // ========== 渲染 HTML ==========
  document.getElementById('app').innerHTML = `
    <div class="toolbar">
      <label>用户名：</label>
      <input type="text" id="usernameInput" value="${currentUsername}" placeholder="输入用户名">
      <label>文档：</label>
      <select id="docSelect">
        <option value="bid-tech-doc">技术方案.docx</option>
        <option value="bid-commercial">商务报价表.xlsx</option>
        <option value="bid-qualification">资质材料汇总.docx</option>
      </select>
      <div class="t-div"></div>
      <button class="btn btn-teal" id="saveBtn">保 存</button>
      <button class="btn btn-default" id="historyBtn">历史版本</button>
      <div class="t-div"></div>
      <div class="conn-status">
        <div class="conn-dot connecting" id="connDot"></div>
        <span id="connText">连接中...</span>
      </div>
      <div class="online-bar">
        <span class="online-label">在线：</span>
        <div id="onlineAvatars"></div>
        <span class="online-label" id="onlineCount">0人</span>
      </div>
    </div>

    <div class="main-body">
      <div class="editor-wrap">
        <div id="editor-container"></div>
      </div>
      <div class="collab-panel">
        <div class="p-tabs">
          <div class="p-tab active" id="tab-comment">评论批注</div>
          <div class="p-tab" id="tab-member">在线成员</div>
        </div>
        <div class="p-body" id="body-comment">
          <div class="c-item" style="border-left:3px solid #1c3a6e;">
            <div class="c-head">
              <div class="c-ava" style="background:#1c3a6e">张</div>
              <span class="c-name">张伟</span>
              <span class="c-time">刚刚</span>
            </div>
            <div class="c-text">Demo批注：此处协同编辑功能已连通，多人可同时编辑此文档。</div>
            <span class="c-tag tag-pending">待解决</span>
          </div>
        </div>
        <div class="p-body" id="body-member" style="display:none">
          <div id="memberList"></div>
        </div>
        <div class="add-c-area">
          <textarea id="commentInput" placeholder="输入批注内容..."></textarea>
          <div class="add-c-foot">
            <button class="btn btn-default" style="padding:3px 9px;font-size:11px" id="cancelCommentBtn">取消</button>
            <button class="btn btn-teal" style="padding:3px 9px;font-size:11px" id="submitCommentBtn">提交批注</button>
          </div>
        </div>
      </div>
    </div>

    <div class="status-bar">
      <span id="saveStatus"><span class="s-dot" style="background:#3aad6e;"></span>自动保存：未连接</span>
      <span id="docVersion">当前版本：--</span>
      <span id="syncStatus"><span class="s-dot" style="background:#f5c842;"></span>同步中...</span>
    </div>
    <div id="toast"></div>
  `

  // ========== 初始化 Quill ==========
  quill = new Quill('#editor-container', {
    theme: 'snow',
    placeholder: '开始协同编辑...',
    modules: {
      toolbar: [
        ['bold', 'italic', 'underline', 'strike'],
        ['blockquote', 'code-block'],
        [{ header: [1, 2, 3, false] }],
        [{ list: 'ordered' }, { list: 'bullet' }],
        [{ color: [] }, { background: [] }],
        [{ align: [] }],
        ['link', 'image'],
        ['clean']
      ]
    }
  })

  // ========== 连接协同 ==========
  function connectCollab() {
    ydoc = new Y.Doc()
    ytext = ydoc.getText('quill')

    provider = new WebsocketProvider(WS_URL, currentDocName, ydoc, {
      connect: true,
      params: { token: currentUsername }
    })

    // Awareness
    const userColor = getUserColor(currentUsername)
    provider.awareness.setLocalStateField('user', {
      name: currentUsername,
      color: userColor
    })

    // 监听 Awareness 变化
    provider.awareness.on('change', () => {
      updateMemberList()
      updateOnlineAvatars()
    })

    // 绑定 Quill ↔ Yjs
    binding = new QuillBinding(ytext, quill, provider.awareness)

    // 连接状态
    provider.on('status', (event) => {
      updateConnectionStatus(event.status)
    })

    // 同步状态
    provider.on('sync', (isSynced) => {
      const syncEl = document.getElementById('syncStatus')
      if (isSynced) {
        syncEl.innerHTML = '<span class="s-dot" style="background:#3aad6e;"></span>已同步'
      } else {
        syncEl.innerHTML = '<span class="s-dot" style="background:#f5c842;"></span>同步中...'
      }
    })

    // 自动保存
    ydoc.on('update', () => {
      const saveEl = document.getElementById('saveStatus')
      saveEl.innerHTML = '<span class="s-dot" style="background:#3aad6e;"></span>自动保存：刚刚'
      document.getElementById('docVersion').textContent = '当前版本：V1.0'
    })
  }

  function reconnect() {
    if (binding) { binding.destroy(); binding = null }
    if (provider) { provider.disconnect(); provider.destroy(); provider = null }
    if (ydoc) { ydoc.destroy(); ydoc = null }
    quill.setContents([])
    connectCollab()
  }

  // ========== UI 更新 ==========
  function updateConnectionStatus(status) {
    const dot = document.getElementById('connDot')
    const text = document.getElementById('connText')
    dot.className = 'conn-dot'
    switch (status) {
      case 'connected':
        dot.classList.add('connected')
        text.textContent = '已连接'
        break
      case 'disconnected':
        dot.classList.add('disconnected')
        text.textContent = '已断开'
        break
      case 'connecting':
        dot.classList.add('connecting')
        text.textContent = '连接中...'
        break
    }
  }

  function updateOnlineAvatars() {
    if (!provider) return
    const container = document.getElementById('onlineAvatars')
    const countEl = document.getElementById('onlineCount')
    container.innerHTML = ''
    const users = []
    provider.awareness.getStates().forEach((state) => {
      if (state.user) users.push(state.user)
    })
    users.forEach((user) => {
      const ava = document.createElement('div')
      ava.className = 'ava editing'
      ava.style.background = user.color
      ava.title = user.name
      ava.textContent = user.name.charAt(0)
      container.appendChild(ava)
    })
    countEl.textContent = users.length + '人'
  }

  function updateMemberList() {
    if (!provider) return
    const container = document.getElementById('memberList')
    container.innerHTML = ''
    let idx = 0
    provider.awareness.getStates().forEach((state, clientId) => {
      if (!state.user) return
      const user = state.user
      const role = ROLES[idx % ROLES.length]
      const roleBg = user.color + '18'
      const item = document.createElement('div')
      item.className = 'm-item'
      item.innerHTML = `
        <div class="m-ava-lg online" style="background:${user.color}">${user.name.charAt(0)}</div>
        <div class="m-info">
          <div class="m-name">${user.name}</div>
          <div class="m-stat" style="color:#3aad6e;">● 在线编辑</div>
        </div>
        <span class="m-role" style="background:${roleBg};color:${user.color};">${role}</span>
      `
      container.appendChild(item)
      idx++
    })
    if (idx === 0) {
      container.innerHTML = '<div style="text-align:center;color:#999;padding:20px;">暂无在线成员</div>'
    }
  }

  // ========== 事件绑定 ==========
  document.getElementById('usernameInput').addEventListener('change', function () {
    currentUsername = this.value.trim() || '匿名用户'
    if (provider && provider.awareness) {
      provider.awareness.setLocalStateField('user', {
        name: currentUsername,
        color: getUserColor(currentUsername)
      })
    }
    updateMemberList()
  })

  document.getElementById('docSelect').addEventListener('change', function () {
    currentDocName = this.value
    reconnect()
  })

  document.getElementById('saveBtn').addEventListener('click', () => {
    const content = quill.root.innerHTML
    console.log('[保存] 文档内容：', content.length, '字符')
    showToast('文档已保存')
    const saveEl = document.getElementById('saveStatus')
    saveEl.innerHTML = '<span class="s-dot" style="background:#3aad6e;"></span>已保存：刚刚'
  })

  document.getElementById('historyBtn').addEventListener('click', () => {
    showToast('历史版本功能待集成')
  })

  // Tab 切换
  document.getElementById('tab-comment').addEventListener('click', () => switchTab('comment'))
  document.getElementById('tab-member').addEventListener('click', () => switchTab('member'))

  function switchTab(tab) {
    ['comment', 'member'].forEach((t) => {
      document.getElementById('tab-' + t).classList.toggle('active', t === tab)
      document.getElementById('body-' + t).style.display = t === tab ? '' : 'none'
    })
  }

  // 评论
  document.getElementById('submitCommentBtn').addEventListener('click', () => {
    const input = document.getElementById('commentInput')
    const txt = input.value.trim()
    if (!txt) return
    const color = getUserColor(currentUsername)
    const body = document.getElementById('body-comment')
    const el = document.createElement('div')
    el.className = 'c-item'
    el.style.borderLeft = '3px solid ' + color
    const now = new Date()
    const time = String(now.getHours()).padStart(2, '0') + ':' + String(now.getMinutes()).padStart(2, '0')
    el.innerHTML = `
      <div class="c-head">
        <div class="c-ava" style="background:${color}">${currentUsername.charAt(0)}</div>
        <span class="c-name">${currentUsername}</span>
        <span class="c-time">${time}</span>
      </div>
      <div class="c-text">${txt.replace(/</g, '&lt;')}</div>
      <span class="c-tag tag-pending">待解决</span>
    `
    // 绑定解决/重开
    const tag = el.querySelector('.c-tag')
    tag.addEventListener('click', function () {
      if (this.classList.contains('tag-pending')) {
        this.classList.remove('tag-pending')
        this.classList.add('tag-resolved')
        this.textContent = '已解决'
      } else {
        this.classList.remove('tag-resolved')
        this.classList.add('tag-pending')
        this.textContent = '待解决'
      }
    })
    body.insertBefore(el, body.firstChild)
    input.value = ''
    showToast('批注已提交')
  })

  document.getElementById('cancelCommentBtn').addEventListener('click', () => {
    document.getElementById('commentInput').value = ''
  })

  // 已有批注的解决/重开
  document.querySelectorAll('.c-tag').forEach(tag => {
    tag.addEventListener('click', function () {
      if (this.classList.contains('tag-pending')) {
        this.classList.remove('tag-pending')
        this.classList.add('tag-resolved')
        this.textContent = '已解决'
      } else {
        this.classList.remove('tag-resolved')
        this.classList.add('tag-pending')
        this.textContent = '待解决'
      }
    })
  })

  // ========== 启动连接 ==========
  connectCollab()
}
