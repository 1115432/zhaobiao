const { WebSocketServer } = require('ws')
const { getYDoc, setupWSConnection } = require('y-websocket/bin/utils')

const host = process.env.HOST || '0.0.0.0'
const port = process.env.PORT || 1234

const wss = new WebSocketServer({ host, port })

wss.on('connection', (ws, req) => {
  const url = new URL(req.url, `http://${req.headers.host}`)
  const room = url.pathname.slice(1)
  const token = url.searchParams.get('token')

  // TODO: 生产环境应验证token
  // if (!verifyToken(token)) { ws.close(4001, 'Unauthorized'); return }

  console.log(`[y-websocket] 新连接: room=${room}, ip=${req.socket.remoteAddress}`)

  // 使用y-websocket内置的文档管理和连接处理
  setupWSConnection(ws, req, { docName: room })
})

console.log(`[y-websocket] 协同编辑WebSocket服务启动: ws://${host}:${port}`)
