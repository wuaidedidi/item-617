import request from '@/utils/request'

// 获取用户列表
export function getUsers(params) {
  return request.get('/users', { params })
}

// 获取用户详情
export function getUser(id) {
  return request.get(`/users/${id}`)
}

// 新增用户
export function createUser(data) {
  return request.post('/users', data)
}

// 更新用户
export function updateUser(id, data) {
  return request.put(`/users/${id}`, data)
}

// 删除用户
export function deleteUser(id) {
  return request.delete(`/users/${id}`)
}

// 更新用户状态
export function updateUserStatus(id, status) {
  return request.put(`/users/${id}/status`, null, { params: { status } })
}
