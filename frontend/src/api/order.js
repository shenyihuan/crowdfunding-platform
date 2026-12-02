import request from './request'

// 订单API

// 分页查询我的订单
export function getMyOrders(params) {
  return request({
    url: '/order/my',
    method: 'get',
    params
  })
}

// 分页查询项目订单
export function getProjectOrders(projectId, params) {
  return request({
    url: `/order/project/${projectId}`,
    method: 'get',
    params
  })
}

// 查询订单详情
export function getOrderDetail(id) {
  return request({
    url: `/order/detail/${id}`,
    method: 'get'
  })
}

// 更新订单物流信息
export function updateOrderLogistics(orderId, logisticsNo, logisticsCompany) {
  return request({
    url: `/order/logistics/${orderId}`,
    method: 'post',
    params: { logisticsNo, logisticsCompany }
  })
}

// 申请退款
export function applyOrderRefund(orderId) {
  return request({
    url: `/order/refund/${orderId}`,
    method: 'post'
  })
}

// 确认收货
export function confirmOrderReceipt(orderId) {
  return request({
    url: `/order/confirm-receipt/${orderId}`,
    method: 'post'
  })
}

