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
export const bookScenicTicket = (data) => {
  return request({
    url: '/scenic/book',
    method: 'POST',
    data
  })
}

// 验票
export const verifyTicket = (code) => {
  return request({
    url: `/scenic/verify/${code}`,
    method: 'GET'
  })
}
