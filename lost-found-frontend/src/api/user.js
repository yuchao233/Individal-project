import request from '@/utils/request'

export function login(data) {
  return request.post('/user/login', data)
}

export function register(data) {
  return request.post('/user/register', data)
}

export function getUserInfo() {
  return request.get('/user/info')
}

export function updateUserInfo(data) {
  return request.put('/user', data)
}

export function changePassword(data) {
  return request.put('/user/password', data)
}

export function getUserPage(params) {
  return request.get('/user/page', { params })
}

export function updateUserStatus(id, status) {
  return request.put(`/user/status/${id}?status=${status}`)
}

export function resetPassword(id) {
  return request.put(`/user/resetPwd/${id}`)
}

export function deleteUser(id) {
  return request.delete(`/user/${id}`)
}

export function getUserStats() {
  return request.get('/user/stats')
}
