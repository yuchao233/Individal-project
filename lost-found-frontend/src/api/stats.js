import request from '@/utils/request'

export function getDashboardStats() {
  return request.get('/stats/dashboard')
}

export function getTrendStats() {
  return request.get('/stats/trend')
}

export function getCategoryStats() {
  return request.get('/stats/category')
}
