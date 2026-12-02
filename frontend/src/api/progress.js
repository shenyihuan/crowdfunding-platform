import request from './request'

// 进度API

// 创建进度记录
export function createProgress(data) {
  return request({
    url: '/progress/create',
    method: 'post',
    data
  })
}

// 更新进度记录
export function updateProgress(id, data) {
  return request({
    url: `/progress/update/${id}`,
    method: 'put',
    data
  })
}

// 删除进度记录
export function deleteProgress(id) {
  return request({
    url: `/progress/delete/${id}`,
    method: 'delete'
  })
}

// 查询项目的所有进度
export function getProjectProgress(projectId) {
  return request({
    url: `/progress/project/${projectId}`,
    method: 'get'
  })
}

// 查询进度详情
export function getProgressDetail(id) {
  return request({
    url: `/progress/${id}`,
    method: 'get'
  })
}
