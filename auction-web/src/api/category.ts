import request from '@/utils/request'

export interface CategoryItem {
  id: number
  name: string
  sort?: number
}

export function listCategories() {
  return request({
    url: '/product/category/list',
    method: 'get'
  })
}

export function adminAddCategory(data: Partial<CategoryItem>) {
  return request({
    url: '/product/category/admin/add',
    method: 'post',
    data
  })
}

export function adminUpdateCategory(data: Partial<CategoryItem>) {
  return request({
    url: '/product/category/admin/update',
    method: 'put',
    data
  })
}

export function adminDeleteCategory(id: number) {
  return request({
    url: `/product/category/admin/delete/${id}`,
    method: 'delete'
  })
}
