// 使用 y-websocket 自带的 server 端工具，与客户端协议 100% 兼容
const { WebSocketServer } = require('ws')
const { setupWSConnection, getYDoc } = require('y-websocket/bin/utils')

const PORT = process.env.COLLAB_PORT || 1234

const wss = new WebSocketServer({ port: PORT })
console.log(`[启动] y-websocket 协同服务器运行在 ws://localhost:${PORT}`)

wss.on('connection', (ws, req) => {
  // 解析文档名，去掉查询参数
  const docName = decodeURIComponent(req.url.split('?')[0].slice(1)) || 'default'
  console.log(`[连接] 客户端加入文档: ${docName}`)
  
  // 使用 y-websocket 内置的连接处理（含同步、广播、Awareness）
  const doc = getYDoc(docName, false)
  setupWSConnection(ws, doc, { docName })
})
