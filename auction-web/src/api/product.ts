import request from '@/utils/request'

export interface ProductItem {
  id: number
  name: string
  categoryId?: number
  description?: string
  images?: string
  startPrice: number
  currentPrice: number
  deposit: number
  bidIncrement?: number
  delaySeconds?: number
  startTime: string
  endTime: string
  status: number
  bidderCount?: number
  bidCount?: number
  viewCount?: number
  favoriteCount?: number
}

export interface ProductPage {
  records: ProductItem[]
  total: number
  page: number
  pageSize: number
}

export function listProducts(params?: { categoryId?: number; status?: number; name?: string; page?: number; pageSize?: number; sortField?: string; sortOrder?: string }) {
  return request<ProductPage>({
    url: '/product/list',
    method: 'get',
    params
  })
}

export function getProductDetail(id: number) {
  return request({
    url: `/product/${id}`,
    method: 'get'
  })
}

export function adminAddProduct(data: Partial<ProductItem>) {
  return request({
    url: '/product/admin/add',
    method: 'post',
    data
  })
}

export function adminUpdateProduct(data: Partial<ProductItem>) {
  return request({
    url: '/product/admin/update',
    method: 'put',
    data
  })
}

export function adminDeleteProduct(id: number) {
  return request({
    url: `/product/admin/delete/${id}`,
    method: 'delete'
  })
}

export function uploadProductImage(file: File) {
  const formData = new FormData()
  formData.append('file', file)
  return request({
    url: '/product/upload',
    method: 'post',
    data: formData,
    headers: { 'Content-Type': 'multipart/form-data' }
  })
}
