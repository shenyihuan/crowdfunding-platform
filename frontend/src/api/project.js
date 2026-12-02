import request from './request'

// 项目API

// 创建项目
export function createProject(data) {
  return request({
    url: '/project/create',
    method: 'post',
    data
  })
}

// 获取项目列表
export function getProjectList(params) {
  return request({
    url: '/project/list',
    method: 'get',
    params
  })
}

// 获取项目详情
export function getProjectDetail(id) {
  return request({
    url: `/project/detail/${id}`,
    method: 'get'
  })
}

// 更新项目
export function updateProject(id, data) {
  return request({
    url: `/project/update/${id}`,
    method: 'put',
    data
  })
}

// 删除项目
export function deleteProject(id) {
  return request({
    url: `/project/delete/${id}`,
    method: 'delete'
  })
}

// 审核项目（管理员）
export function auditProject(id, approved, reason) {
  return request({
    url: `/project/audit/${id}`,
    method: 'post',
    data: { approved, reason }
  })
}

// 获取我发起的项目
export function getMyProjects(params) {
  return request({
    url: '/project/my',
    method: 'get',
    params
  })
}

// 上传文件
export function uploadFile(file) {
  const formData = new FormData()
  formData.append('file', file)
  return request({
    url: '/file/upload',
    method: 'post',
    data: formData,
    headers: {
      'Content-Type': 'multipart/form-data'
    }
  })
}

// 手动标记项目为成功
export function markProjectSuccess(id) {
  return request({
    url: `/project/mark-success/${id}`,
    method: 'post'
  })
}

