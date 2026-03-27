import { useNavigate } from 'react-router-dom'
import { Card, Tag, Button, Dropdown } from 'antd'
import { formatDate, formatMoney, getOrderStatusText, getOrderStatusType } from '@/utils'
import './index.css'

const OrderCard = ({ order, onPay, onCancel }) => {
  const navigate = useNavigate()

  const typeIcon = order.type === 1 ? '🏨' : '🎢'

  return (
    <Card className="order-card" hoverable>
      <div className="card-content">
        <div className="card-header">
          <div className="order-no">
            <span className="type-icon">{typeIcon}</span>
            <span>订单号：{order.orderNo}</span>
          </div>
          <Tag color={getOrderStatusType(order.status)}>
            {getOrderStatusText(order.status)}
          </Tag>
        </div>

        <div className="card-body" onClick={() => navigate(`/order/${order.id}`)}>
          <div className="order-info">
            <h3 className="order-title">{order.targetName}</h3>
            <div className="order-detail">
              <span>日期：{formatDate(order.checkInDate)}</span>
              {order.nights && <span>晚数：{order.nights}晚</span>}
            </div>
          </div>
          <div className="order-amount">
            <span className="amount-label">应付金额</span>
            <span className="amount-value">{formatMoney(order.totalAmount)}</span>
          </div>
        </div>

        <div className="card-footer">
          <span className="order-time">{formatDate(order.createTime, 'YYYY-MM-DD HH:mm')}</span>
          <div className="order-actions">
            {order.status === 0 && (
              <>
                <Button type="primary" size="small" onClick={(e) => { e.stopPropagation(); onPay?.(order); }}>
                  立即支付
                </Button>
                <Button size="small" onClick={(e) => { e.stopPropagation(); onCancel?.(order); }}>
                  取消订单
                </Button>
              </>
            )}
            {order.status === 1 && (
              <Button size="small" onClick={(e) => { e.stopPropagation(); navigate(`/order/${order.id}`); }}>
                查看详情
              </Button>
            )}
          </div>
        </div>
      </div>
    </Card>
  )
}

export default OrderCard
