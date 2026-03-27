import request from './index'

/**
 * 景点模块API
 * 对应后端: trip-scenic模块
 */

// 获取景点列表
export const getScenicList = (params) => {
  return request({
    url: '/scenic/list',
    method: 'GET',
    params
  })
}

// 获取景点详情
export const getScenicDetail = (id) => {
  return request({
    url: `/scenic/${id}`,
    method: 'GET'
  })
}

// 预订门票
export const bookScenicTicket = (scenicId) => {
  return request({
    url: '/scenic/book',
    method: 'POST',
    params: { scenicId }
  })
}

// 验票
export const verifyTicket = (code) => {
  return request({
    url: `/scenic/verify/${code}`,
    method: 'GET'
  })
}

// ==================== 秒杀相关 ====================

// 获取景点秒杀活动列表
export const getFlashSales = () => {
  return request({
    url: '/scenic/flash/sales',
    method: 'GET'
  })
}

// 获取秒杀活动详情
export const getFlashSaleDetail = (id) => {
  return request({
    url: `/scenic/flash/${id}`,
    method: 'GET'
  })
}

// 参与秒杀
export const seckill = (flashSaleId, quantity) => {
  return request({
    url: '/scenic/flash/seckill',
    method: 'POST',
    params: { flashSaleId, quantity }
  })
}

// 支付秒杀订单
export const payFlashSaleOrder = (orderNo) => {
  return request({
    url: '/scenic/flash/order/pay',
    method: 'POST',
    params: { orderNo }
  })
}

// 取消秒杀订单
export const cancelFlashSaleOrder = (orderNo) => {
  return request({
    url: '/scenic/flash/order/cancel',
    method: 'POST',
    params: { orderNo }
  })
}

// 获取用户秒杀订单
export const getUserFlashSaleOrders = () => {
  return request({
    url: '/scenic/flash/orders',
    method: 'GET'
  })
}
