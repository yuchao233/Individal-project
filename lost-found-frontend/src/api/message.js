import request from '@/utils/request'

export function getMessagePage(params) {
  return request.get('/message/page', { params })
}

export function getUnreadCount() {
  return request.get('/message/unread')
}

export function markAsRead(id) {
  return request.put(`/message/read/${id}`)
}

export function markAllAsRead() {
  return request.put('/message/readAll')
}

export function sendMessage(data) {
  return request.post('/message', data)
}

export function deleteMessage(id) {
  return request.delete(`/message/${id}`)
}
