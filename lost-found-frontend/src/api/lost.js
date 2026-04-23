import request from '@/utils/request'

export function getLostPage(params) {
  return request.get('/lost/page', { params })
}

export function getLostDetail(id) {
  return request.get(`/lost/${id}`)
}

export function addLost(data) {
  return request.post('/lost', data)
}

export function updateLost(data) {
  return request.put('/lost', data)
}

export function deleteLost(id) {
  return request.delete(`/lost/${id}`)
}

export function auditLost(id, auditStatus, auditReason) {
  return request.put(`/lost/audit/${id}?auditStatus=${auditStatus}&auditReason=${encodeURIComponent(auditReason || '')}`)
}

export function markLostFound(id) {
  return request.put(`/lost/found/${id}`)
}

export function updateLostTop(id, isTop) {
  return request.put(`/lost/top/${id}?isTop=${isTop}`)
}

export function getLostStats() {
  return request.get('/lost/stats')
}

export function getLostTrend() {
  return request.get('/lost/trend')
}

export function getLostByCategory() {
  return request.get('/lost/category')
}
