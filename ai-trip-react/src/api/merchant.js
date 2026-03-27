import request from './index'

/**
 * 商家模块API
 * 对应后端: trip-merchant模块
 */

// 商家入驻
export const registerMerchant = (data) => {
  return request({
    url: '/merchant/register',
    method: 'POST',
    data
  })
}

// 获取商家信息
export const getMerchantInfo = () => {
  return request({
    url: '/merchant/info',
    method: 'GET'
  })
}

// 获取商家订单
export const getMerchantOrders = (params) => {
  return request({
    url: '/merchant/orders',
    method: 'GET',
    params
  })
}

// 获取商家数据统计
export const getMerchantStatistics = () => {
  return request({
    url: '/merchant/statistics',
    method: 'GET'
  })
}

// 处理订单
export const handleMerchantOrder = (data) => {
  return request({
    url: '/merchant/order/handle',
    method: 'POST',
    data
  })
}

// 商家状态常量
export const MERCHANT_STATUS = {
  PENDING: 0,         // 待审核
  APPROVED: 1,        // 已通过
  REJECTED: 2          // 已拒绝
}
