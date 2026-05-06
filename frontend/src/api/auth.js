import request from '@/utils/request'

// 登录
export function login(data) {
  return request.post('/auth/login', data)
}

// 注册
export function register(data) {
  return request.post('/auth/register', data)
}

// 获取当前用户信息
export function getProfile() {
  return request.get('/auth/profile')
}

// 更新个人信息
export function updateProfile(data) {
  return request.put('/auth/profile', data)
}

// 修改密码
export function updatePassword(data) {
  return request.put('/auth/password', data)
}
