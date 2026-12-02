import request from './request'

// 数据统计API

// 获取平台统计数据（管理员）
export function getPlatformStatistics() {
  return request({
    url: '/statistics/platform',
    method: 'get'
  })
}

// 获取热门项目排行
export function getHotProjects(limit = 10) {
  return request({
    url: '/statistics/hot-projects',
    method: 'get',
    params: { limit }
  })
}

// 获取个人统计数据
export function getMyStatistics() {
  return request({
    url: '/statistics/my',
    method: 'get'
  })
}

