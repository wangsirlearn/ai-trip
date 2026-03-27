import dayjs from 'dayjs'

/**
 * 工具函数集合
 */

// 格式化日期
export const formatDate = (date, format = 'YYYY-MM-DD') => {
  if (!date) return ''
  return dayjs(date).format(format)
}

// 格式化日期时间
export const formatDateTime = (date, format = 'YYYY-MM-DD HH:mm:ss') => {
  if (!date) return ''
  return dayjs(date).format(format)
}

// 格式化金额
export const formatMoney = (amount) => {
  if (!amount && amount !== 0) return '¥0'
  return `¥${Number(amount).toFixed(2)}`
}

// 格式化手机号
export const formatPhone = (phone) => {
  if (!phone) return ''
  return phone.replace(/(\d{3})\d{4}(\d{4})/, '$1****$2')
}

// 格式化评分
export const formatRating = (rating) => {
  if (!rating) return '0.0'
  return Number(rating).toFixed(1)
}

// 获取订单状态文本
export const getOrderStatusText = (status) => {
  const statusMap = {
    0: '待支付',
    1: '已支付',
    2: '已使用',
    3: '已取消',
    4: '退款中'
  }
  return statusMap[status] || '未知'
}

// 获取订单状态类型
export const getOrderStatusType = (status) => {
  const typeMap = {
    0: 'warning',
    1: 'success',
    2: 'info',
    3: 'danger',
    4: 'warning'
  }
  return typeMap[status] || 'info'
}

// 获取商家状态文本
export const getMerchantStatusText = (status) => {
  const statusMap = {
    0: '待审核',
    1: '已通过',
    2: '已拒绝'
  }
  return statusMap[status] || '未知'
}

// 解析JSON字符串为数组
export const parseJsonArray = (str) => {
  if (!str) return []
  try {
    return JSON.parse(str)
  } catch {
    return []
  }
}

// 生成随机ID
export const generateId = () => {
  return Date.now().toString(36) + Math.random().toString(36).substr(2)
}

// 防抖函数
export const debounce = (func, wait = 300) => {
  let timeout
  return function executedFunction(...args) {
    const later = () => {
      clearTimeout(timeout)
      func(...args)
    }
    clearTimeout(timeout)
    timeout = setTimeout(later, wait)
  }
}

// 节流函数
export const throttle = (func, wait = 300) => {
  let timeout
  return function executedFunction(...args) {
    if (!timeout) {
      timeout = setTimeout(() => {
        timeout = null
        func(...args)
      }, wait)
    }
  }
}
