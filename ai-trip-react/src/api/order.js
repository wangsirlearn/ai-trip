import request from './index'

/**
 * 订单模块API
 * 对应后端: trip-order模块
 */

// 创建订单
export const createOrder = (data) => {
  return request({
    url: '/order/create',
    method: 'POST',
    data
  })
}

// 获取订单列表
export const getOrderList = (params) => {
  return request({
    url: '/order/list',
    method: 'GET',
    params
  })
}

// 支付订单
export const payOrder = (data) => {
  return request({
    url: '/order/pay',
    method: 'POST',
    data
  })
}

// 取消订单
export const cancelOrder = (data) => {
  return request({
    url: '/order/cancel',
    method: 'POST',
    data
  })
}

// 获取订单详情
export const getOrderDetail = (id) => {
  return request({
    url: `/order/${id}`,
    method: 'GET'
  })
}

// 订单状态常量
export const ORDER_STATUS = {
  PENDING_PAY: 0,      // 待支付
  PAID: 1,             // 已支付
  USED: 2,             // 已使用
  CANCELLED: 3,        // 已取消
  REFUND: 4            // 退款
}

// 订单类型常量
export const ORDER_TYPE = {
  HOTEL: 1,            // 酒店
  SCENIC: 2            // 景点
}
