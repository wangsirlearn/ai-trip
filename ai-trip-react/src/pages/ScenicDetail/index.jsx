import { useState, useEffect } from 'react'
import { useParams, useNavigate } from 'react-router-dom'
import { Card, Button, Rate, Tag, DatePicker, Descriptions, Empty, message } from 'antd'
import { getScenicDetail, bookScenicTicket } from '@/api/scenic'
import { createOrder } from '@/api/order'
import { formatMoney, formatRating, parseJsonArray, formatDate } from '@/utils'
import './index.css'

const ScenicDetail = () => {
  const { id } = useParams()
  const navigate = useNavigate()
  const [scenic, setScenic] = useState(null)
  const [loading, setLoading] = useState(true)
  const [bookingDate, setBookingDate] = useState(null)
  const [bookingLoading, setBookingLoading] = useState(false)

  useEffect(() => {
    loadData()
  }, [id])

  const loadData = async () => {
    setLoading(true)
    try {
      const res = await getScenicDetail(id)
      setScenic(res.data)
    } catch (error) {
      console.error('加载景点详情失败:', error)
    } finally {
      setLoading(false)
    }
  }

  const handleBooking = async () => {
    if (!bookingDate) {
      message.warning('请选择游玩日期')
      return
    }
    setBookingLoading(true)
    try {
      const orderRes = await createOrder({
        type: 2,
        targetId: scenic.id,
        targetName: scenic.name,
        checkInDate: formatDate(bookingDate, 'YYYY-MM-DD'),
        nights: 1,
        totalAmount: scenic.ticketPrice
      })
      
      await bookScenicTicket({ scenicId: scenic.id })
      
      message.success('预订成功')
      navigate('/orders')
    } catch (error) {
      console.error('预订失败:', error)
      message.error('预订失败')
    } finally {
      setBookingLoading(false)
    }
  }

  const images = scenic ? parseJsonArray(scenic.images) : []

  if (loading) {
    return <Card>加载中...</Card>
  }

  if (!scenic) {
    return <Empty description="景点不存在" />
  }

  return (
    <div className="scenic-detail-page">
      <div className="scenic-images">
        <div className="main-image">
          <img src={images[0] || 'https://cube.elemecdn.com/6/94/4d3ea53c084bad6931a56d5158a48jpeg.jpeg'} alt={scenic.name} />
          {scenic.level && (
            <Tag color="warning" className="level-tag">{scenic.level}</Tag>
          )}
        </div>
        <div className="sub-images">
          {images.slice(1, 5).map((img, index) => (
            <img key={index} src={img} alt={`${scenic.name} ${index + 2}`} />
          ))}
        </div>
      </div>

      <div className="scenic-content">
        <div className="scenic-info">
          <Card>
            <div className="info-header">
              <h1>{scenic.name}</h1>
              <div className="rating">
                <Rate disabled value={Number(scenic.rating) || 0} allowHalf />
                <span className="score">{formatRating(scenic.rating)}分</span>
              </div>
            </div>

            <Descriptions column={1} bordered>
              <Descriptions.Item label="地址">
                {scenic.city} {scenic.address}
              </Descriptions.Item>
              <Descriptions.Item label="开放时间">
                {scenic.openingHours || '暂无信息'}
              </Descriptions.Item>
              <Descriptions.Item label="景点级别">
                {scenic.level || '暂无评级'}
              </Descriptions.Item>
            </Descriptions>

            <div className="description-section">
              <h3>景点介绍</h3>
              <p>{scenic.description || '暂无介绍'}</p>
            </div>
          </Card>
        </div>

        <div className="booking-panel">
          <Card>
            <h3>预订门票</h3>
            <div className="price-display">
              <span className="price-label">门票价格</span>
              <span className="price-value">{formatMoney(scenic.ticketPrice)}</span>
              <span className="price-unit">/人</span>
            </div>
            <div className="booking-form">
              <div className="form-item">
                <label>游玩日期</label>
                <DatePicker
                  value={bookingDate}
                  onChange={setBookingDate}
                  placeholder="选择游玩日期"
                  format="YYYY-MM-DD"
                  disabledDate={(current) => current && current < Date.now().startOfDay()}
                />
              </div>
              <Button
                type="primary"
                size="large"
                className="booking-btn"
                loading={bookingLoading}
                onClick={handleBooking}
                block
              >
                立即预订
              </Button>
            </div>
          </Card>
        </div>
      </div>
    </div>
  )
}

export default ScenicDetail
