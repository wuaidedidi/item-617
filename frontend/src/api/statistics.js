import request from '@/utils/request'

// 获取仪表盘统计
export function getDashboardStats() {
  return request.get('/statistics/dashboard')
}

// 获取借阅趋势
export function getBorrowTrend() {
  return request.get('/statistics/borrow-trend')
}

// 获取热门图书
export function getHotBooks() {
  return request.get('/statistics/hot-books')
}
