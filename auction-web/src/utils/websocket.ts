import { Client, type IFrame, type IMessage } from '@stomp/stompjs'

interface WsConfig {
  productId?: number
  userId?: number
  onBidUpdate?: (data: any) => void
  onAuctionEnd?: (data: any) => void
  onProductStats?: (data: any) => void
  onProductUpdate?: (data: any) => void
  onNotification?: (data: any) => void
}

let client: Client | null = null
let reconnectTimer: ReturnType<typeof setTimeout> | null = null
const activeSubscriptions: Set<string> = new Set()

function getWsUrl(): string {
  const protocol = window.location.protocol === 'https:' ? 'wss:' : 'ws:'
  const isDev = window.location.hostname === 'localhost' || window.location.hostname === '127.0.0.1'
  if (isDev) {
    return `${protocol}//${window.location.hostname}:3000/bid/ws`
  }
  return `${protocol}//${window.location.host}/bid/ws`
}

export function connectWebSocket(config: WsConfig) {
  if (client?.active) {
    subscribeTopics(config)
    return
  }

  client = new Client({
    brokerURL: getWsUrl(),
    reconnectDelay: 3000,
    heartbeatIncoming: 10000,
    heartbeatOutgoing: 10000,
    onConnect: () => {
      if (reconnectTimer) {
        clearTimeout(reconnectTimer)
        reconnectTimer = null
      }
      subscribeTopics(config)
    },
    onStompError: (frame: IFrame) => {
      console.error('STOMP error:', frame.headers['message'])
    },
    onWebSocketClose: () => {
      activeSubscriptions.clear()
    }
  })

  client.activate()
}

function subscribeTopics(config: WsConfig) {
  if (!client || !client.active) return

  if (config.productId) {
    const topic = `/topic/product/${config.productId}`
    if (!activeSubscriptions.has(topic)) {
      activeSubscriptions.add(topic)
      client.subscribe(topic, (msg: IMessage) => {
        try {
          const wsMsg = JSON.parse(msg.body)
          if (!wsMsg) return

          if (wsMsg.type === 'BID' && config.onBidUpdate) {
            config.onBidUpdate(wsMsg.data)
          } else if (wsMsg.type === 'AUCTION_END' && config.onAuctionEnd) {
            config.onAuctionEnd(wsMsg.data)
          } else if (wsMsg.type === 'PRODUCT_STATS' && config.onProductStats) {
            config.onProductStats(wsMsg.data)
          } else if (wsMsg.type === 'PRODUCT_UPDATE' && config.onProductUpdate) {
            config.onProductUpdate(wsMsg.data)
          } else if (wsMsg.type === 'END_TIME_UPDATE' && config.onBidUpdate) {
            config.onBidUpdate(wsMsg.data)
          }
        } catch (e) {
          // ignore parse errors
        }
      })
    }
  }

  if (config.userId && config.onNotification) {
    const topic = `/topic/notifications/${config.userId}`
    if (!activeSubscriptions.has(topic)) {
      activeSubscriptions.add(topic)
      client.subscribe(topic, (msg: IMessage) => {
        try {
          const wsMsg = JSON.parse(msg.body)
          if (wsMsg && wsMsg.type === 'NOTIFICATION' && config.onNotification) {
            config.onNotification(wsMsg.data)
          }
        } catch (e) {
          // ignore parse errors
        }
      })
    }
  }
}

export function disconnectWebSocket() {
  activeSubscriptions.clear()
  if (reconnectTimer) {
    clearTimeout(reconnectTimer)
    reconnectTimer = null
  }
  if (client) {
    client.deactivate()
    client = null
  }
}
