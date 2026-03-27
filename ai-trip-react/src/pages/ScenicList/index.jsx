import { useState, useEffect } from 'react'
import { useSearchParams } from 'react-router-dom'
import { Card, Select, Pagination, Empty } from 'antd'
import { ScenicCard } from '@/components'
import { getScenicList } from '@/api/scenic'
import './index.css'

const ScenicList = () => {
  const [searchParams] = useSearchParams()
  const [scenics, setScenics] = useState([])
  const [loading, setLoading] = useState(true)
  const [city, setCity] = useState(searchParams.get('city') || '')
  const [page, setPage] = useState(1)
  const [size, setSize] = useState(10)
  const [total, setTotal] = useState(0)

  const cities = [
    { value: '', label: '全部城市' },
    { value: '上海', label: '上海' },
    { value: '北京', label: '北京' },
    { value: '杭州', label: '杭州' },
    { value: '广州', label: '广州' },
    { value: '深圳', label: '深圳' },
    { value: '成都', label: '成都' },
    { value: '西安', label: '西安' },
    { value: '三亚', label: '三亚' }
  ]

  useEffect(() => {
    loadScenics()
  }, [city, page, size])

  const loadScenics = async () => {
    setLoading(true)
    try {
      const params = { page, size }
      if (city) params.city = city
      const res = await getScenicList(params)
      if (res.data?.list) {
        setScenics(res.data.list)
        setTotal(res.data.total || 0)
      }
    } catch (error) {
      console.error('加载景点失败:', error)
    } finally {
      setLoading(false)
    }
  }

  const handleCityChange = (value) => {
    setCity(value)
    setPage(1)
  }

  const handlePageChange = (newPage) => {
    setPage(newPage)
  }

  return (
    <div className="scenic-list-page">
      <div className="page-header">
        <h1>景点列表</h1>
        <p>发现精彩景点</p>
      </div>

      <div className="filter-section">
        <Select
          value={city}
          placeholder="选择城市"
          onChange={handleCityChange}
          allowClear
          style={{ width: 200 }}
        >
          {cities.map((item) => (
            <Select.Option key={item.value} label={item.label} value={item.value} />
          ))}
        </Select>
      </div>

      <div className="scenic-list">
        {loading ? (
          <Card>加载中...</Card>
        ) : scenics.length > 0 ? (
          <>
            <div className="card-list">
              {scenics.map((scenic) => (
                <ScenicCard key={scenic.id} scenic={scenic} />
              ))}
            </div>
            <div className="pagination-wrapper">
              <Pagination
                showTotal={(total) => `共 ${total} 条`}
                total={total}
                pageSize={size}
                current={page}
                onChange={handlePageChange}
              />
            </div>
          </>
        ) : (
          <Empty description="暂无景点数据" />
        )}
      </div>
    </div>
  )
}

export default ScenicList
