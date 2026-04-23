import request from '@/utils/request'

export function addReport(data) {
  return request.post('/report', data)
}

export function getReportPage(params) {
  return request.get('/report/page', { params })
}

export function handleReport(id, status, handleResult) {
  return request.put(`/report/handle/${id}?status=${status}&handleResult=${encodeURIComponent(handleResult || '')}`)
}

export function deleteReportedItem(id) {
  return request.delete(`/report/item/${id}`)
}
