import request from './request'

// 消息通知API

// 获取我的消息列表
export function getMyMessages(params) {
  return request({
    url: '/message/my',
    method: 'get',
    params
  })
}

// 获取未读消息数量
export function getUnreadCount() {
  return request({
    url: '/message/unread-count',
    method: 'get'
  })
}

// 标记消息为已读
export function markMessageAsRead(messageId) {
  return request({
    url: `/message/read/${messageId}`,
    method: 'put'
  })
}

// 全部标记为已读
export function markAllMessagesAsRead() {
  return request({
    url: '/message/read-all',
    method: 'put'
  })
}

// 删除消息
export function deleteMessage(messageId) {
  return request({
    url: `/message/delete/${messageId}`,
    method: 'delete'
  })
}

