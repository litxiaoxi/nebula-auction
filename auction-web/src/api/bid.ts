import request from '@/utils/request'

export interface BidRecordItem {
  id: number
  productId: number
  userId: number
  bidPrice: number
  bidTime: string
  createTime?: string
  updateTime?: string
  nickname?: string
}

export function doBid(params: { productId: number; bidPrice: number }) {
  return request({
    url: '/bid/doBid',
    method: 'post',
    params
  })
}

export function listBidRecords(productId: number) {
  return request({
    url: '/bid/records',
    method: 'get',
    params: { productId }
  })
}

export function listMyBidRecords() {
  return request({
    url: '/bid/myRecords',
    method: 'get'
  })
}

