import request from '@/utils/request'

// 获取当前登录用户信息
export function getMyInfo() {
  return request({
    url: '/user/me',
    method: 'get'
  })
}

// 查询当前余额
export function getBalance() {
  return request({
    url: '/user/balance',
    method: 'get'
  })
}

// 修改个人信息
export function updateUserInfo(data: any) {
  return request({
    url: '/user/update',
    method: 'put',
    data
  })
}

// 用户充值
export function recharge(amount: number) {
  return request({
    url: '/user/recharge',
    method: 'post',
    params: { amount }
  })
}

// 用户提现（模拟）
export function withdraw(amount: number) {
  return request({
    url: '/user/withdraw',
    method: 'post',
    params: { amount }
  })
}

export interface BalanceFlowItem {
  id: number
  userId: number
  changeAmount: number
  balanceBefore: number
  balanceAfter: number
  scene: number
  refId?: number
  refSn?: string
  remark?: string
  createTime?: string
}

export interface BalanceFlowPage {
  records: BalanceFlowItem[]
  total: number
  page: number
  pageSize: number
}

export function listBalanceFlows(page = 1, pageSize = 10, scene?: number) {
  return request<BalanceFlowPage>({
    url: '/user/balance/flows',
    method: 'get',
    params: { page, pageSize, scene }
  })
}

// 管理员获取用户列表
export function listUsers(params?: {
  keyword?: string
  status?: number
  role?: number
}) {
  return request({
    url: '/user/admin/list',
    method: 'get',
    params
  })
}

// 管理员锁定/解锁用户
export function toggleUserStatus(userId: number, currentUserId: number) {
  return request({
    url: '/user/admin/toggleStatus',
    method: 'put',
    params: { userId, currentUserId }
  })
}

// 管理员设置/取消管理员
export function toggleAdminRole(userId: number, currentUserId: number) {
  return request({
    url: '/user/admin/toggleAdmin',
    method: 'put',
    params: { userId, currentUserId }
  })
}

export interface AddressItem {
  id?: number
  userId?: number
  receiverName: string
  receiverPhone: string
  receiverAddress: string
  isDefault?: number
  createTime?: string
}

export function listAddresses() {
  return request<AddressItem[]>({
    url: '/user/address/list',
    method: 'get'
  })
}

export function addAddress(data: AddressItem) {
  return request({
    url: '/user/address/add',
    method: 'post',
    data
  })
}

export function updateAddress(data: AddressItem) {
  return request({
    url: '/user/address/update',
    method: 'put',
    data
  })
}

export function deleteAddress(id: number) {
  return request({
    url: `/user/address/${id}`,
    method: 'delete'
  })
}

export function setDefaultAddress(id: number) {
  return request({
    url: `/user/address/default/${id}`,
    method: 'put'
  })
}

export interface LoginRecordItem {
  id: number
  userId: number
  loginTime: string
  ipAddress: string
  deviceInfo: string
}

export interface LoginRecordPage {
  records: LoginRecordItem[]
  total: number
  page: number
  pageSize: number
}

export function listLoginRecords(page = 1, pageSize = 10) {
  return request<LoginRecordPage>({
    url: '/user/loginRecords',
    method: 'get',
    params: { page, pageSize }
  })
}

export interface OperationLogItem {
  id: number
  userId: number
  username: string
  operation: string
  description: string
  targetId: number
  targetType: string
  ipAddress: string
  createTime: string
}

export interface OperationLogPage {
  records: OperationLogItem[]
  total: number
  page: number
  pageSize: number
}

export function listOperationLogs(params?: { userId?: number, keyword?: string, page?: number, pageSize?: number, all?: boolean }) {
  return request<OperationLogPage>({
    url: '/user/operationLogs',
    method: 'get',
    params
  })
}

export interface FavoriteItem {
  id: number
  userId: number
  productId: number
  productName: string
  productImage: string
  productPrice: number
  productStatus: number
  createTime: string
}

export function toggleFavorite(productId: number, productName?: string, productImage?: string, productPrice?: number, productStatus?: number) {
  return request<{ favorited: boolean }>({
    url: '/user/favorite/toggle',
    method: 'post',
    params: { productId, productName, productImage, productPrice, productStatus }
  })
}

export function checkFavorite(productId: number) {
  return request<{ favorited: boolean }>({
    url: '/user/favorite/check',
    method: 'get',
    params: { productId }
  })
}

export function listFavorites(page = 1, pageSize = 10) {
  return request<{ records: FavoriteItem[], total: number, page: number, pageSize: number }>({
    url: '/user/favorite/list',
    method: 'get',
    params: { page, pageSize }
  })
}

export function removeFavorite(productId: number) {
  return request({
    url: `/user/favorite/${productId}`,
    method: 'delete'
  })
}

export interface BrowseHistoryItem {
  id: number
  userId: number
  productId: number
  productName: string
  productImage: string
  productPrice: number
  productStatus: number
  createTime: string
}

export function recordBrowse(productId: number, productName?: string, productImage?: string, productPrice?: number, productStatus?: number) {
  return request({
    url: '/user/browse/record',
    method: 'post',
    params: { productId, productName, productImage, productPrice, productStatus }
  })
}

export function listBrowseHistory(page = 1, pageSize = 10) {
  return request<{ records: BrowseHistoryItem[], total: number, page: number, pageSize: number }>({
    url: '/user/browse/list',
    method: 'get',
    params: { page, pageSize }
  })
}

export function deleteBrowseHistory(id: number) {
  return request({
    url: `/user/browse/${id}`,
    method: 'delete'
  })
}

export function clearBrowseHistory() {
  return request({
    url: '/user/browse/clear',
    method: 'delete'
  })
}
