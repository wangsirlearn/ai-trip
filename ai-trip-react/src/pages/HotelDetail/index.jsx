import { useState, useEffect } from 'react'
import { useParams, useNavigate } from 'react-router-dom'
import { Card, Button, Rate, Tag, DatePicker, InputNumber, Input, Descriptions, Empty, message } from 'antd'
import { getHotelDetail, getHotelRooms, bookHotel } from '@/api/hotel'
import { formatMoney, formatRating, parseJsonArray } from '@/utils'
import './index.css'

const { RangePicker } = DatePicker

const HotelDetail = () => {
  const { id } = useParams()
  const navigate = useNavigate()
  const [hotel, setHotel] = useState(null)
  const [rooms, setRooms] = useState([])
  const [loading, setLoading] = useState(true)
  const [selectedRoom, setSelectedRoom] = useState(null)
  const [dateRange, setDateRange] = useState([])
  const [nights, setNights] = useState(1)
  const [guestName, setGuestName] = useState('')
  const [guestPhone, setGuestPhone] = useState('')

  useEffect(() => {
    loadData()
  }, [id])

  const loadData = async () => {
    setLoading(true)
    try {
      const [detailRes, roomsRes] = await Promise.all([
        getHotelDetail(id),
        getHotelRooms(id)
      ])
      setHotel(detailRes.data)
      setRooms(roomsRes.data || [])
    } catch (error) {
      console.error('加载酒店详情失败:', error)
    } finally {
      setLoading(false)
    }
  }

  const handleSelectRoom = (room) => {
    setSelectedRoom(room)
  }

  const calculateTotal = () => {
    if (selectedRoom && nights) {
      return selectedRoom.price * nights
    }
    return 0
  }

  const formatDate = (date) => {
    if (!date) return ''
    const d = new Date(date)
    const year = d.getFullYear()
    const month = String(d.getMonth() + 1).padStart(2, '0')
    const day = String(d.getDate()).padStart(2, '0')
    return `${year}-${month}-${day}`
  }

  const handleBooking = async () => {
    if (!selectedRoom) {
      message.warning('请选择房型')
      return
    }
    if (!dateRange || dateRange.length < 2) {
      message.warning('请选择入住日期')
      return
    }
    if (!guestName || !guestPhone) {
      message.warning('请填写入住人信息')
      return
    }
    try {
      await bookHotel({
        hotelId: hotel.id,
        roomId: selectedRoom.id,
        checkInDate: formatDate(dateRange[0]),
        checkOutDate: formatDate(dateRange[1]),
        roomCount: 1,
        guestName: guestName,
        guestPhone: guestPhone
      })
      message.success('预订成功')
      navigate('/orders')
    } catch (error) {
      console.error('预订失败:', error)
      message.error('预订失败')
    }
  }

  const images = hotel ? parseJsonArray(hotel.images) : []
  const facilities = hotel ? parseJsonArray(hotel.facilities) : []

  if (loading) {
    return <Card>加载中...</Card>
  }

  if (!hotel) {
    return <Empty description="酒店不存在" />
  }

  return (
    <div className="hotel-detail-page">
      <div className="hotel-images">
        <div className="main-image">
          <img src={images[0] || 'https://cube.elemecdn.com/6/94/4d3ea53c084bad6931a56d5158a48jpeg.jpeg'} alt={hotel.name} />
        </div>
        <div className="sub-images">
          {images.slice(1, 5).map((img, index) => (
            <img key={index} src={img} alt={`${hotel.name} ${index + 2}`} />
          ))}
        </div>
      </div>

      <div className="hotel-content">
        <div className="hotel-info">
          <Card>
            <div className="info-header">
              <h1>{hotel.name}</h1>
              <div className="rating">
                <Rate disabled value={Number(hotel.rating) || 0} allowHalf />
                <span className="score">{formatRating(hotel.rating)}分</span>
              </div>
            </div>

            <Descriptions column={1} bordered>
              <Descriptions.Item label="地址">
                {hotel.city} {hotel.address}
              </Descriptions.Item>
              <Descriptions.Item label="星级">
                {'⭐'.repeat(hotel.star || 0)}
              </Descriptions.Item>
            </Descriptions>

            <div className="facilities-section">
              <h3>酒店设施</h3>
              <div className="facilities-list">
                {facilities.map((facility, index) => (
                  <Tag key={index}>{facility}</Tag>
                ))}
              </div>
            </div>
          </Card>

          <div className="rooms-section">
            <h2>房型列表</h2>
            {rooms.length > 0 ? (
              <div className="rooms-list">
                {rooms.map((room) => (
                  <Card
                    key={room.id}
                    className={`room-card ${selectedRoom?.id === room.id ? 'selected' : ''}`}
                    hoverable
                    onClick={() => handleSelectRoom(room)}
                  >
                    <div className="room-content">
                      <div className="room-info">
                        <h3>{room.name}</h3>
                        <p>面积：{room.area}m² | 床型：{room.bedType} | 最多入住：{room.maxOccupancy}人</p>
                        <div className="room-facilities">
                          {room.inventory > 0 ? (
                            <Tag color="success">有房</Tag>
                          ) : (
                            <Tag color="error">已满</Tag>
                          )}
                        </div>
                      </div>
                      <div className="room-price">
                        <span className="price">{formatMoney(room.price)}</span>
                        <span className="unit">/晚</span>
                      </div>
                    </div>
                  </Card>
                ))}
              </div>
            ) : (
              <Empty description="暂无可预订房型" />
            )}
          </div>
        </div>

        <div className="booking-panel">
          <Card>
            <h3>预订房间</h3>
            <div className="booking-form">
              <div className="form-item">
                <label>入住日期</label>
                <RangePicker
                  value={dateRange}
                  onChange={(val) => {
                    setDateRange(val)
                    if (val && val[0] && val[1]) {
                      const nightsCount = Math.ceil((val[1].valueOf() - val[0].valueOf()) / (1000 * 60 * 60 * 24))
                      setNights(nightsCount)
                    }
                  }}
                  placeholder={['入住日期', '退房日期']}
                />
              </div>
              <div className="form-item">
                <label>入住晚数</label>
                <InputNumber value={nights} min={1} max={30} onChange={(val) => setNights(val)} />
              </div>
              <div className="form-item">
                <label>入住人姓名</label>
                <Input placeholder="请输入入住人姓名" value={guestName} onChange={(e) => setGuestName(e.target.value)} />
              </div>
              <div className="form-item">
                <label>入住人电话</label>
                <Input placeholder="请输入入住人电话" value={guestPhone} onChange={(e) => setGuestPhone(e.target.value)} />
              </div>
              {selectedRoom && (
                <div className="price-info">
                  <div className="price-row">
                    <span>房型：</span>
                    <span>{selectedRoom.name}</span>
                  </div>
                  <div className="price-row">
                    <span>单价：</span>
                    <span>{formatMoney(selectedRoom.price)}/晚</span>
                  </div>
                  <div className="price-row total">
                    <span>总价：</span>
                    <span>{formatMoney(calculateTotal())}</span>
                  </div>
                </div>
              )}
              <Button
                type="primary"
                size="large"
                className="booking-btn"
                disabled={!selectedRoom}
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

export default HotelDetail
