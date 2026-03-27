import { useNavigate } from 'react-router-dom'
import { Card, Rate, Tag, Button } from 'antd'
import { formatMoney, formatRating, parseJsonArray } from '@/utils'
import './index.css'

const ScenicCard = ({ scenic }) => {
  const navigate = useNavigate()

  const images = parseJsonArray(scenic.images)
  const coverImage = images[0] || 'https://cube.elemecdn.com/6/94/4d3ea53c084bad6931a56d5158a48jpeg.jpeg'

  return (
    <Card
      className="scenic-card"
      hoverable
      onClick={() => navigate(`/scenic/${scenic.id}`)}
    >
      <div className="card-content">
        <div className="card-image">
          <img src={coverImage} alt={scenic.name} />
          {scenic.level && (
            <Tag color="warning" className="level-tag">{scenic.level}</Tag>
          )}
        </div>

        <div className="card-info">
          <h3 className="scenic-name">{scenic.name}</h3>
          
          <div className="scenic-location">
            <span className="location-icon">📍</span>
            <span>{scenic.city} {scenic.address}</span>
          </div>

          <div className="scenic-meta">
            <div className="rating">
              <Rate
                disabled
                value={Number(scenic.rating) || 0}
                allowHalf
              />
              <span className="rating-score">{formatRating(scenic.rating)}分</span>
            </div>
          </div>

          {scenic.openingHours && (
            <div className="opening-hours">
              <span className="time-icon">🕐</span>
              <span>{scenic.openingHours}</span>
            </div>
          )}
        </div>

        <div className="card-price">
          <span className="price-value">{formatMoney(scenic.ticketPrice)}</span>
          <span className="price-unit">起</span>
          <Button type="primary" size="small" className="book-btn">预订</Button>
        </div>
      </div>
    </Card>
  )
}

export default ScenicCard
