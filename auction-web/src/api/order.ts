import request from '@/utils/request'

export interface OrderItem {
  id: number
  orderSn: string
  productId: number
  productName: string
  buyerId: number
  payAmount: number
  depositAmount: number
  status: number
  payTime?: string
  shipTime?: string
  receiverName?: string
  receiverPhone?: string
  receiverAddress?: string
  carrier?: string
  trackingNo?: string
  createTime?: string
  updateTime?: string
}

export function listMyOrders() {
  return request({
    url: '/order/my',
    method: 'get'
  })
}

export function payOrder(id: number) {
  return request({
    url: `/order/pay/${id}`,
    method: 'post'
  })
}

export function updateOrderAddress(id: number, data: { receiverName: string; receiverPhone: string; receiverAddress: string }) {
  return request({
    url: `/order/address/${id}`,
    method: 'put',
    data
  })
}

export function adminListAllOrders() {
  return request({
    url: '/order/list',
    method: 'get'
  })
}

export function adminShipOrder(id: number, carrier: string, trackingNo: string) {
  return request({
    url: `/order/ship/${id}`,
    method: 'post',
    params: { carrier, trackingNo }
  })
}

export function confirmReceipt(id: number) {
  return request({
    url: `/order/confirm/${id}`,
    method: 'post'
  })
}
