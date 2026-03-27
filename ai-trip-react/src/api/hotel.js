import request from './index'

/**
 * 酒店模块API
 * 对应后端: trip-hotel模块
 */

// 获取酒店列表
export const getHotelList = (params) => {
  return request({
    url: '/hotel/list',
    method: 'GET',
    params
  })
}

// 获取酒店详情
export const getHotelDetail = (id) => {
  return request({
    url: `/hotel/${id}`,
    method: 'GET'
  })
}

// 获取酒店房型列表
export const getHotelRooms = (id) => {
  return request({
    url: `/hotel/${id}/rooms`,
    method: 'GET'
  })
}

// 获取房型详情
export const getRoomDetail = (id) => {
  return request({
    url: `/hotel/room/${id}`,
    method: 'GET'
  })
}

// 价格日历查询
export const getPriceCalendar = (params) => {
  return request({
    url: '/hotel/price/calendar',
    method: 'GET',
    params
  })
}

// 预订酒店
export const bookHotel = (data) => {
  return request({
    url: '/hotel/book',
    method: 'POST',
    data
  })
}

// 获取酒店热度排名
export const getHotelRanking = (limit) => {
  return request({
    url: '/hotel/ranking',
    method: 'GET',
    params: { limit }
  })
}

// 收藏酒店
export const addFavorite = (hotelId) => {
  return request({
    url: '/hotel/favorite',
    method: 'POST',
    params: { hotelId }
  })
}

// 取消收藏
export const removeFavorite = (hotelId) => {
  return request({
    url: `/hotel/favorite/${hotelId}`,
    method: 'DELETE'
  })
}

// 获取收藏列表
export const getFavorites = () => {
  return request({
    url: '/hotel/favorites',
    method: 'GET'
  })
}

// ==================== 秒杀相关 ====================

// 获取秒杀活动列表
export const getFlashList = () => {
  return request({
    url: '/hotel/flash/list',
    method: 'GET'
  })
}

// 获取秒杀活动详情
export const getFlashDetail = (id) => {
  return request({
    url: `/hotel/flash/${id}`,
    method: 'GET'
  })
}

// 获取秒杀活动剩余库存
export const getFlashInventory = (id) => {
  return request({
    url: `/hotel/flash/${id}/inventory`,
    method: 'GET'
  })
}

// 参与秒杀
export const seckill = (id) => {
  return request({
    url: '/hotel/flash/seckill',
    method: 'POST',
    params: { id }
  })
}

// ==================== 订单相关 ====================

// 获取用户订单列表
export const getHotelOrders = (params) => {
  return request({
    url: '/hotel/orders',
    method: 'GET',
    params
  })
}

// 支付订单
export const payOrder = (orderNo) => {
  return request({
    url: '/hotel/order/pay',
    method: 'POST',
    params: { orderNo }
  })
}

// 取消订单
export const cancelOrder = (orderNo) => {
  return request({
    url: '/hotel/order/cancel',
    method: 'POST',
    params: { orderNo }
  })
}

// 获取订单详情
export const getOrderDetail = (id) => {
  return request({
    url: `/hotel/order/${id}`,
    method: 'GET'
  })
}
