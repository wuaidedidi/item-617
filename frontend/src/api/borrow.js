import request from '@/utils/request'

// 获取借阅记录列表（管理员）
export function getBorrows(params) {
  return request.get('/borrows', { params })
}

// 获取我的借阅记录
export function getMyBorrows(params) {
  return request.get('/borrows/my', { params })
}

// 获取借阅详情
export function getBorrow(id) {
  return request.get(`/borrows/${id}`)
}

// 借阅图书
export function borrowBook(bookId) {
  return request.post(`/borrows/borrow/${bookId}`)
}

// 归还图书
export function returnBook(id) {
  return request.post(`/borrows/return/${id}`)
}

// 管理员归还图书
export function adminReturnBook(id) {
  return request.post(`/borrows/admin-return/${id}`)
}

// 续借图书
export function renewBook(id) {
  return request.post(`/borrows/renew/${id}`)
}
