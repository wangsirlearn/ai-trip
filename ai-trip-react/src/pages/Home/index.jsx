import { useState, useEffect } from 'react'
import { Link, useNavigate } from 'react-router-dom'
import { Carousel, Card, Input, Button, Tag, Row, Col, Spin } from 'antd'
import { SearchOutlined } from '@ant-design/icons'
import { HotelCard, ScenicCard } from '@/components'
import { getHotelList } from '@/api/hotel'
import { getScenicList } from '@/api/scenic'
import { getHotWords } from '@/api/search'
import './index.css'

const Home = () => {
  const navigate = useNavigate()
  const [searchKeyword, setSearchKeyword] = useState('')
  const [hotels, setHotels] = useState([])
  const [scenics, setScenics] = useState([])
  const [scenicBanners, setScenicBanners] = useState([])
  const [hotWords, setHotWords] = useState([])
  const [loading, setLoading] = useState(true)

  const cities = ['上海', '北京', '杭州', '广州', '深圳', '成都', '西安', '三亚']

  useEffect(() => {
    loadData()
  }, [])

  const loadData = async () => {
    setLoading(true)
    try {
      const [hotelRes, scenicRes, hotRes] = await Promise.all([
        getHotelList({ page: 1, size: 6 }),
        getScenicList({ page: 1, size: 10 }),
        getHotWords()
      ])
      
      if (hotelRes.data?.list) setHotels(hotelRes.data.list)
      if (scenicRes.data?.list) {
        setScenics(scenicRes.data.list)
        setScenicBanners(scenicRes.data.list.slice(0, 5))
      }
      if (hotRes.data) setHotWords(hotRes.data)
    } catch (error) {
      console.error('加载数据失败:', error)
    } finally {
      setLoading(false)
    }
  }

  const handleSearch = () => {
    if (searchKeyword.trim()) {
      navigate(`/search?keyword=${encodeURIComponent(searchKeyword.trim())}`)
    }
  }

  const handleScenicClick = (scenicId) => {
    navigate(`/scenic/${scenicId}`)
  }

  return (
    <div className="home">
      <Carousel autoplay className="home-banner" effect="fade">
        {scenicBanners.length > 0 ? scenicBanners.map((scenic, index) => (
          <div key={scenic.id || index}>
            <div 
              className="banner-item" 
              style={{ 
                backgroundImage: `url(${scenic.images?.[0] || scenic.image || 'https://picsum.photos/1200/450?random=' + index})` 
              }}
            >
              {/* 海洋沙滩装饰 */}
              <span className="sun-bg">☀️</span>
              <span className="coconut-tree-bg left">🌴</span>
              <span className="coconut-tree-bg right">🌴</span>
              <span className="sailboat-bg s1">⛵</span>
              <span className="sailboat-bg s2">🚤</span>
              <span className="seagull s1">🕊️</span>
              <span className="seagull s2">🕊️</span>
              
              <div className="floating-shapes">
                <div className="shape shape-1"></div>
                <div className="shape shape-2"></div>
                <div className="shape shape-3"></div>
                <div className="shape shape-4"></div>
              </div>
              <div className="wave-decoration"></div>
              <div className="banner-content" onClick={() => handleScenicClick(scenic.id)} style={{ cursor: 'pointer' }}>
                <h1>{scenic.name}</h1>
                <p>{scenic.city} · {scenic.level} · 评分 {scenic.rating}</p>
                <span className="scenic-price">¥{scenic.ticketPrice}起</span>
              </div>
            </div>
          </div>
        )) : (
          <div>
            <div className="banner-item" style={{ backgroundImage: `url(https://picsum.photos/1200/450?random=1)` }}>
              <span className="sun-bg">☀️</span>
              <span className="coconut-tree-bg left">🌴</span>
              <span className="coconut-tree-bg right">🌴</span>
              <div className="wave-decoration"></div>
              <div className="banner-content">
                <h1>探索最美中国</h1>
                <p>开启您的智能旅行之旅</p>
              </div>
            </div>
          </div>
        )}
      </Carousel>

      <div className="search-section">
        <div className="search-box">
          <Input.Search
            placeholder="搜索酒店、景点、城市..."
            size="large"
            enterButton={<SearchOutlined />}
            onSearch={handleSearch}
            onChange={(e) => setSearchKeyword(e.target.value)}
          />
        </div>

        <div className="hot-cities">
          <span className="label">热门城市：</span>
          {cities.map((city) => (
            <Tag
              key={city}
              className="city-tag"
              color="blue"
              onClick={() => navigate(`/search?keyword=${encodeURIComponent(city)}`)}
              style={{ cursor: 'pointer' }}
            >
              {city}
            </Tag>
          ))}
        </div>

        {hotWords.length > 0 && (
          <div className="hot-words">
            <span className="label">热门搜索：</span>
            {hotWords.map((item, index) => (
              <Tag
                key={index}
                className="word-tag"
                color="orange"
                onClick={() => navigate(`/search?keyword=${encodeURIComponent(item.word)}`)}
                style={{ cursor: 'pointer' }}
              >
                {item.word}
              </Tag>
            ))}
          </div>
        )}
      </div>

      <section className="section">
        <div className="section-header">
          <h2 className="section-title">热门酒店</h2>
          <Link to="/hotel" className="section-more">
            查看更多 <span>→</span>
          </Link>
        </div>
        <div className="section-content">
          {loading ? (
            <Card><Spin /></Card>
          ) : hotels.length > 0 ? (
            <div className="card-list">
              {hotels.map((hotel) => (
                <HotelCard key={hotel.id} hotel={hotel} />
              ))}
            </div>
          ) : (
            <Card>暂无数据</Card>
          )}
        </div>
      </section>

      <section className="section">
        <div className="section-header">
          <h2 className="section-title">热门景点</h2>
          <Link to="/scenic" className="section-more">
            查看更多 <span>→</span>
          </Link>
        </div>
        <div className="section-content">
          {loading ? (
            <Card><Spin /></Card>
          ) : scenics.length > 0 ? (
            <div className="card-list">
              {scenics.map((scenic) => (
                <ScenicCard key={scenic.id} scenic={scenic} />
              ))}
            </div>
          ) : (
            <Card>暂无数据</Card>
          )}
        </div>
      </section>

      <section className="section features-section">
        <span className="shell-decor s1">🐚</span>
        <span className="shell-decor s2">🐚</span>
        <div className="sand-decoration"></div>
        <div className="section-header">
          <h2 className="section-title">为什么选择AI旅行</h2>
        </div>
        <Row gutter={20} className="features">
          <Col span={6}>
            <div className="feature-item">
              <span className="feature-icon">🤖</span>
              <h3>AI智能推荐</h3>
              <p>基于AI算法为您推荐最适合的旅行方案</p>
            </div>
          </Col>
          <Col span={6}>
            <div className="feature-item">
              <span className="feature-icon">💰</span>
              <h3>价格优惠</h3>
              <p>全网比价，确保您获得最优惠的价格</p>
            </div>
          </Col>
          <Col span={6}>
            <div className="feature-item">
              <span className="feature-icon">🛡️</span>
              <h3>安全保障</h3>
              <p>多重保障机制，让您的旅行更安心</p>
            </div>
          </Col>
          <Col span={6}>
            <div className="feature-item">
              <span className="feature-icon">📱</span>
              <h3>随时随地</h3>
              <p>支持手机APP随时随地预订查询</p>
            </div>
          </Col>
        </Row>
      </section>
    </div>
  )
}

export default Home
