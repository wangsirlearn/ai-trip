import { create } from 'zustand'
import { persist } from 'zustand/middleware'

/**
 * 全局状态管理 - 使用Zustand
 * 包含用户信息、搜索历史等状态
 */
const useStore = create(
  persist(
    (set, get) => ({
      // 用户信息状态
      userInfo: null,
      token: null,
      
      // 搜索历史
      searchHistory: [],
      
      // 购物车/预订信息
      bookingInfo: null,
      
      // 设置用户信息
      setUserInfo: (userInfo) => {
        set({ userInfo })
        if (userInfo) {
          localStorage.setItem('userInfo', JSON.stringify(userInfo))
        } else {
          localStorage.removeItem('userInfo')
        }
      },
      
      // 设置token
      setToken: (token) => {
        set({ token })
        if (token) {
          localStorage.setItem('token', token)
        } else {
          localStorage.removeItem('token')
        }
      },
      
      // 登录成功处理
      login: (userInfo, token) => {
        set({ userInfo, token })
        localStorage.setItem('userInfo', JSON.stringify(userInfo))
        localStorage.setItem('token', token)
      },
      
      // 退出登录
      logout: () => {
        set({ userInfo: null, token: null, bookingInfo: null })
        localStorage.removeItem('userInfo')
        localStorage.removeItem('token')
        localStorage.removeItem('bookingInfo')
      },
      
      // 添加搜索历史
      addSearchHistory: (keyword) => {
        const { searchHistory } = get()
        const newHistory = [keyword, ...searchHistory.filter(k => k !== keyword)].slice(0, 10)
        set({ searchHistory: newHistory })
      },
      
      // 清除搜索历史
      clearSearchHistory: () => {
        set({ searchHistory: [] })
      },
      
      // 设置预订信息
      setBookingInfo: (bookingInfo) => {
        set({ bookingInfo })
        if (bookingInfo) {
          localStorage.setItem('bookingInfo', JSON.stringify(bookingInfo))
        } else {
          localStorage.removeItem('bookingInfo')
        }
      },
      
      // 清除预订信息
      clearBookingInfo: () => {
        set({ bookingInfo: null })
        localStorage.removeItem('bookingInfo')
      }
    }),
    {
      name: 'ai-trip-storage', // 本地存储key
      partialize: (state) => ({
        userInfo: state.userInfo,
        token: state.token,
        searchHistory: state.searchHistory
      })
    }
  )
)

export default useStore
