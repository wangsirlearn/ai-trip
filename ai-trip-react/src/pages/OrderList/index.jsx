import { useState, useEffect } from 'react'
import { useNavigate } from 'react-router-dom'
import { Card, Select, Pagination, Empty, Button, Modal } from 'antd'
import { OrderCard } from '@/components'
import { getOrderList, payOrder, cancelOrder } from '@/api/order'
import useStore from '@/store'
import './index.css'

const OrderList = () => {
  const navigate = useNavigate()
  const { token } = useStore()
  const [orders, setOrders] = useState([])
  const [loading, setLoading] = useState(true)
  const [status, setStatus] = useState('')
  const [page, setPage] = useState(1)
  const [size, setSize] = useState(10)
  const [total, setTotal] = useState(0)

  const statusOptions = [
    { value: '', label: '全部订单' },
    { value: 0, label: '待支付' },
    { value: 1, label: '已支付' },
    { value: 2, label: '已使用' },
    { value: 3, label: '已取消' },
    { value: 4, label: '退款中' }
  ]

  useEffect(() => {
    if (!token) {
      navigate('/login')
      return
    }
    loadOrders()
  }, [status, page, size, token])

  const loadOrders = async () => {
    setLoading(true)
    try {
      const params = { page, size }
      if (status !== '') params.status = status
      const res = await getOrderList(params)
      if (res.data?.list) {
        setOrders(res.data.list)
        setTotal(res.data.total || 0)
      }
    } catch (error) {
      console.error('加载订单失败:', error)
    } finally {
      setLoading(false)
    }
  }

  const handleStatusChange = (value) => {
    setStatus(value)
    setPage(1)
  }

  const handlePageChange = (newPage) => {
    setPage(newPage)
  }

  const handlePay = async (order) => {
    try {
      await payOrder({ orderNo: order.orderNo })
      Modal.success({ title: '支付成功' })
      loadOrders()
    } catch (error) {
      console.error('支付失败:', error)
    }
  }

  const handleCancel = async (order) => {
    Modal.confirm({
      title: '提示',
      content: '确定要取消该订单吗？',
      okText: '确定',
      cancelText: '取消',
      onOk: async () => {
        try {
          await cancelOrder({ orderNo: order.orderNo })
          Modal.success({ title: '取消成功' })
          loadOrders()
        } catch (error) {
          console.error('取消失败:', error)
        }
      }
    })
  }

  return (
    <div className="order-list-page">
      <div className="page-header">
        <h1>我的订单</h1>
        <p>查看和管理您的订单</p>
      </div>

      <div className="filter-section">
        <Select
          value={status}
          placeholder="选择订单状态"
          onChange={handleStatusChange}
          allowClear
          style={{ width: 200 }}
        >
          {statusOptions.map((item) => (
            <Select.Option key={item.value} label={item.label} value={item.value} />
          ))}
        </Select>
      </div>

      <div className="order-list">
        {loading ? (
          <Card>加载中...</Card>
        ) : orders.length > 0 ? (
          <>
            <div className="card-list">
              {orders.map((order) => (
                <OrderCard
                  key={order.id}
                  order={order}
                  onPay={handlePay}
                  onCancel={handleCancel}
                />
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
          <Empty description="暂无订单" />
        )}
      </div>
    </div>
  )
}

export default OrderList
