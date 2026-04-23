import request from '@/utils/request'

export function getFoundPage(params) {
  return request.get('/found/page', { params })
}

export function getFoundDetail(id) {
  return request.get(`/found/${id}`)
}

export function addFound(data) {
  return request.post('/found', data)
}

export function updateFound(data) {
  return request.put('/found', data)
}

export function deleteFound(id) {
  return request.delete(`/found/${id}`)
}

export function auditFound(id, auditStatus, auditReason) {
  return request.put(`/found/audit/${id}?auditStatus=${auditStatus}&auditReason=${encodeURIComponent(auditReason || '')}`)
}

export function markFoundClaimed(id) {
  return request.put(`/found/claim/${id}`)
}

export function updateFoundTop(id, isTop) {
  return request.put(`/found/top/${id}?isTop=${isTop}`)
}

export function getFoundStats() {
  return request.get('/found/stats')
}

export function getFoundTrend() {
  return request.get('/found/trend')
}

export function getFoundByCategory() {
  return request.get('/found/category')
}
