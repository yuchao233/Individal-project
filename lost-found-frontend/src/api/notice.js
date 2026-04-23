import request from '@/utils/request'

export function getNoticeTop() {
  return request.get('/notice/top')
}

export function getNoticePage(params) {
  return request.get('/notice/page', { params })
}

export function getNoticeDetail(id) {
  return request.get(`/notice/${id}`)
}

export function addNotice(data) {
  return request.post('/notice', data)
}

export function updateNotice(data) {
  return request.put('/notice', data)
}

export function deleteNotice(id) {
  return request.delete(`/notice/${id}`)
}

export function updateNoticeTop(id, isTop) {
  return request.put(`/notice/top/${id}?isTop=${isTop}`)
}
