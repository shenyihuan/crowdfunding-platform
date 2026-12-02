import request from './request'

// 用户API

// 用户注册
export function register(data) {
  return request({
    url: '/user/register',
    method: 'post',
    data
  })
}

// 用户登录
export function login(data) {
  return request({
    url: '/user/login',
    method: 'post',
    data
  })
}

// 获取当前用户信息
export function getUserInfo() {
  return request({
    url: '/user/info',
    method: 'get'
  })
}

// 更新用户信息
export function updateUserInfo(data) {
  return request({
    url: '/user/update',
    method: 'put',
    data
  })
}

// 修改密码
export function updatePassword(data) {
  return request({
    url: '/user/password',
    method: 'put',
    data
  })
}

// 更新个人资料
export function updateProfile(data) {
  return request({
    url: '/user/profile',
    method: 'put',
    data
  })
}

// 获取用户列表（管理员）
export function getUserList(params) {
  return request({
    url: '/user/list',
    method: 'get',
    params
  })
}

// 管理员重置用户密码
export function resetUserPassword(userId, newPassword) {
  return request({
    url: `/user/reset-password/${userId}`,
    method: 'put',
    data: { newPassword }
  })
}

// 管理员启用/禁用用户
export function toggleUserStatus(userId, enabled) {
  return request({
    url: `/user/status/${userId}`,
    method: 'put',
    data: { enabled }
  })
}

