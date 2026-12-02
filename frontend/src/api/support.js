import request from './request'

// 众筹支持API

// 支持项目
export function supportProject(data) {
  return request({
    url: '/support/create',
    method: 'post',
    data
  })
}

// 获取我的支持列表
export function getMySupportList(params) {
  return request({
    url: '/support/my',
    method: 'get',
    params
  })
}

// 获取项目的支持列表
export function getProjectSupporters(projectId, params) {
  return request({
    url: `/support/project/${projectId}`,
    method: 'get',
    params
  })
}

// 获取支持详情
export function getSupportDetail(id) {
  return request({
    url: `/support/detail/${id}`,
    method: 'get'
  })
}

