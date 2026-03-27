import { useState, useEffect } from 'react'
import { useSearchParams, useNavigate } from 'react-router-dom'
import { Card, Empty, Pagination, Spin } from 'antd'
import { HotelCard, ScenicCard } from '@/components'
import { searchHotel, searchScenic } from '@/api/search'
import './index.css'

const Search = () => {
  const [searchParams] = useSearchParams()
  const navigate = useNavigate()
  const [hotels, setHotels] = useState([])
  const [scenics, setScenics] = useState([])
  const [loading, setLoading] = useState(true)
  const [keyword, setKeyword] = useState(searchParams.get('keyword') || '')
  const [page, setPage] = useState(1)
  const [size, setSize] = useState(10)
  const [hotelTotal, setHotelTotal] = useState(0)
  const [scenicTotal, setScenicTotal] = useState(0)
  const [activeTab, setActiveTab] = useState('hotel')

  useEffect(() => {
    const kw = searchParams.get('keyword')
    if (kw) {
      setKeyword(kw)
      loadData(kw)
    }
  }, [searchParams])

  useEffect(() => {
    if (keyword) {
      loadData(keyword)
    }
  }, [page, size])

  const loadData = async (kw) => {
    setLoading(true)
    try {
      const [hotelRes, scenicRes] = await Promise.all([
        searchHotel({ keyword: kw, page: 1, size: 6 }),
        searchScenic({ keyword: kw, page: 1, size: 6 })
      ])
      
      if (hotelRes.data?.list) {
        setHotels(hotelRes.data.list)
        setHotelTotal(hotelRes.data.total || 0)
      }
      if (scenicRes.data?.list) {
        setScenics(scenicRes.data.list)
        setScenicTotal(scenicRes.data.total || 0)
      }
    } catch (error) {
      console.error('搜索失败:', error)
    } finally {
      setLoading(false)
    }
  }

  const handlePageChange = (newPage) => {
    setPage(newPage)
  }

  const hasResults = hotels.length > 0 || scenics.length > 0

  return (
    <div className="search-page">
      <div className="page-header">
        <h1>搜索结果</h1>
        <p>关键词：{keyword}</p>
      </div>

      <div className="result-tabs">
        <div 
          className={`tab-item ${activeTab === 'hotel' ? 'active' : ''}`}
          onClick={() => setActiveTab('hotel')}
        >
          酒店 {hotelTotal > 0 && <span className="count">({hotelTotal})</span>}
        </div>
        <div 
          className={`tab-item ${activeTab === 'scenic' ? 'active' : ''}`}
          onClick={() => setActiveTab('scenic')}
        >
          景点 {scenicTotal > 0 && <span className="count">({scenicTotal})</span>}
        </div>
      </div>

      <div className="search-results">
        {loading ? (
          <div className="loading-wrapper">
            <Spin size="large" />
            <p>搜索中...</p>
          </div>
        ) : !hasResults ? (
          <Empty description="未找到相关结果" />
        ) : (
          <>
            {activeTab === 'hotel' && (
              <>
                <div className="card-list">
                  {hotels.map((hotel) => (
                    <HotelCard key={hotel.id} hotel={hotel} />
                  ))}
                </div>
                {hotelTotal > size && (
                  <div className="pagination-wrapper">
                    <Pagination
                      showTotal={(total) => `共 ${total} 条`}
                      total={hotelTotal}
                      pageSize={size}
                      current={page}
                      onChange={handlePageChange}
                    />
                  </div>
                )}
              </>
            )}
            {activeTab === 'scenic' && (
              <>
                <div className="card-list">
                  {scenics.map((scenic) => (
                    <ScenicCard key={scenic.id} scenic={scenic} />
                  ))}
                </div>
                {scenicTotal > size && (
                  <div className="pagination-wrapper">
                    <Pagination
                      showTotal={(total) => `共 ${total} 条`}
                      total={scenicTotal}
                      pageSize={size}
                      current={page}
                      onChange={handlePageChange}
                    />
                  </div>
                )}
              </>
            )}
          </>
        )}
      </div>
    </div>
  )
}

export default Search
