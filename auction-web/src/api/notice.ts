import request from '@/utils/request'

export interface NotificationItem {
  id: number
  userId: number
  title: string
  content: string
  type: number
  isRead: number
  createTime?: string
  updateTime?: string
}

export function listNotices() {
  return request({
    url: '/notice/list',
    method: 'get'
  })
}

export function readNotice(id: number) {
  return request({
    url: `/notice/read/${id}`,
    method: 'put'
  })
}

export function deleteNotice(id: number) {
  return request({
    url: `/notice/${id}`,
    method: 'delete'
  })
}

