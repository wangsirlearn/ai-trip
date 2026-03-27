import { useNavigate } from 'react-router-dom'
import { Card, Rate, Tag } from 'antd'
import { formatMoney, formatRating, parseJsonArray } from '@/utils'
import './index.css'

const HotelCard = ({ hotel }) => {
  const navigate = useNavigate()

  const images = parseJsonArray(hotel.images)
  const coverImage = images[0] || 'https://cube.elemecdn.com/6/94/4d3ea53c084bad6931a56d5158a48jpeg.jpeg'

  const renderStars = (star) => {
    const stars = []
    for (let i = 0; i < star; i++) {
      stars.push(<span key={i} className="star">★</span>)
    }
    return stars
  }

  return (
    <Card
      className="hotel-card"
      hoverable
      onClick={() => navigate(`/hotel/${hotel.id}`)}
      cover={<img alt={hotel.name} src={coverImage} />}
    >
      {hotel.status === 1 && <Tag color="success" className="status-tag">可预订</Tag>}
      <Card.Meta
        title={hotel.name}
        description={
          <>
            <div className="hotel-location">
              <span>📍</span> {hotel.city} {hotel.address}
            </div>
            <div className="hotel-meta">
              <Rate disabled defaultValue={Number(hotel.rating) || 0} />
              <span className="rating-score">{formatRating(hotel.rating)}分</span>
              <span className="stars">{renderStars(hotel.star)}</span>
            </div>
            <div className="facilities">
              {parseJsonArray(hotel.facilities)?.slice(0, 3).map((facility, index) => (
                <Tag key={index}>{facility}</Tag>
              ))}
            </div>
            <div className="card-price">
              <span className="price-label">起</span>
              <span className="price-value">{formatMoney(hotel.price || hotel.minPrice)}</span>
              <span className="price-unit">/晚</span>
            </div>
          </>
        }
      />
    </Card>
  )
}

export default HotelCard
