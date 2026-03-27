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
