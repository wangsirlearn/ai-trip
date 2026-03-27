import request from './index'

/**
 * 搜索模块API
 * 对应后端: trip-search模块
 */

// 搜索酒店
export const searchHotel = (params) => {
  return request({
    url: '/search/hotel',
    method: 'GET',
    params
  })
}

// 搜索景点
export const searchScenic = (params) => {
  return request({
    url: '/search/scenic',
    method: 'GET',
    params
  })
}

// 搜索建议
export const getSearchSuggest = (params) => {
  return request({
    url: '/search/suggest',
    method: 'GET',
    params
  })
}

// 获取热词排行
export const getHotWords = () => {
  return request({
    url: '/search/hot',
    method: 'GET'
  })
}
