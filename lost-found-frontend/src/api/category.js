import request from '@/utils/request'

export function getCategoryList() {
  return request.get('/category/list')
}

export function getCategoryPage(params) {
  return request.get('/category/page', { params })
}

export function addCategory(data) {
  return request.post('/category', data)
}

export function updateCategory(data) {
  return request.put('/category', data)
}

export function deleteCategory(id) {
  return request.delete(`/category/${id}`)
}

export function updateCategoryStatus(id, status) {
  return request.put(`/category/status/${id}?status=${status}`)
}
