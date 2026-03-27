import { useState, useEffect } from 'react'
import { useNavigate } from 'react-router-dom'
import { Card, Button, Form, Input, Tag, Table, Row, Col, Empty, message } from 'antd'
import { registerMerchant, getMerchantInfo, getMerchantOrders, getMerchantStatistics, handleMerchantOrder } from '@/api/merchant'
import useStore from '@/store'
import { formatMoney, formatDate, getOrderStatusText, getOrderStatusType, getMerchantStatusText } from '@/utils'
import './index.css'

const Merchant = () => {
  const navigate = useNavigate()
  const { token, userInfo } = useStore()
  const [merchant, setMerchant] = useState(null)
  const [orders, setOrders] = useState([])
  const [statistics, setStatistics] = useState(null)
  const [loading, setLoading] = useState(true)
  const [registerForm, setRegisterForm] = useState({ name: '', phone: '', email: '' })
  const [activeTab, setActiveTab] = useState('info')

  useEffect(() => {
    if (!token) {
      navigate('/login')
      return
    }
    loadData()
  }, [token])

  const loadData = async () => {
    setLoading(true)
    try {
      const [infoRes, ordersRes, statRes] = await Promise.all([
        getMerchantInfo(),
        getMerchantOrders({ page: 1, size: 10 }),
        getMerchantStatistics()
      ])
      
      setMerchant(infoRes.data)
      if (ordersRes.data?.list) {
        setOrders(ordersRes.data.list)
      }
      if (statRes.data) {
        setStatistics(statRes.data)
      }
    } catch (error) {
      console.error('加载商家信息失败:', error)
    } finally {
      setLoading(false)
    }
  }

  const handleRegister = async () => {
    if (!registerForm.name || !registerForm.phone) {
      message.warning('请填写完整信息')
      return
    }
    try {
      await registerMerchant(registerForm)
      message.success('入驻申请已提交，请等待审核')
      loadData()
    } catch (error) {
      console.error('入驻失败:', error)
      message.error('入驻失败')
    }
  }

  const handleOrder = async (orderNo, action) => {
    try {
      await handleMerchantOrder({ orderNo, action })
      message.success(action === 1 ? '订单已确认' : '订单已拒绝')
      loadData()
    } catch (error) {
      console.error('处理订单失败:', error)
      message.error('操作失败')
    }
  }

  if (!loading && !merchant) {
    return (
      <div className="merchant-page">
        <div className="page-header">
          <h1>商家中心</h1>
          <p>成为商家，开始您的业务</p>
        </div>
        <Card className="register-card">
          <h2>商家入驻</h2>
          <Form className="register-form" layout="vertical">
            <Form.Item label="商家名称">
              <Input
                value={registerForm.name}
                placeholder="请输入商家名称"
                onChange={(e) => setRegisterForm({ ...registerForm, name: e.target.value })}
              />
            </Form.Item>
            <Form.Item label="联系电话">
              <Input
                value={registerForm.phone}
                placeholder="请输入联系电话"
                onChange={(e) => setRegisterForm({ ...registerForm, phone: e.target.value })}
              />
            </Form.Item>
            <Form.Item label="邮箱">
              <Input
                value={registerForm.email}
                placeholder="请输入邮箱（选填）"
                onChange={(e) => setRegisterForm({ ...registerForm, email: e.target.value })}
              />
            </Form.Item>
            <Form.Item>
              <Button type="primary" onClick={handleRegister}>提交入驻申请</Button>
            </Form.Item>
          </Form>
        </Card>
      </div>
    )
  }

  const columns = [
    { title: '订单编号', dataIndex: 'orderNo', key: 'orderNo', width: 180 },
    { title: '订单内容', dataIndex: 'targetName', key: 'targetName' },
    { title: '金额', dataIndex: 'totalAmount', key: 'totalAmount', width: 100, render: (val) => formatMoney(val) },
    { title: '状态', dataIndex: 'status', key: 'status', width: 100, render: (val) => <Tag color={getOrderStatusType(val)}>{getOrderStatusText(val)}</Tag> },
    { 
      title: '操作', 
      key: 'action', 
      width: 150,
      render: (_, record) => (
        <div>
          {record.status === 0 && (
            <>
              <Button type="success" size="small" onClick={() => handleOrder(record.orderNo, 1)} style={{ marginRight: 8 }}>
                确认
              </Button>
              <Button type="danger" size="small" onClick={() => handleOrder(record.orderNo, 2)}>
                拒绝
              </Button>
            </>
          )}
        </div>
      )
    }
  ]

  return (
    <div className="merchant-page">
      <div className="page-header">
        <h1>商家中心</h1>
        <p>管理您的商家业务</p>
      </div>

      {merchant && (
        <Card className="merchant-info-card">
          <div className="merchant-info">
            <h2>{merchant.name}</h2>
            <Tag color={merchant.status === 1 ? 'success' : 'warning'}>
              {getMerchantStatusText(merchant.status)}
            </Tag>
          </div>
        </Card>
      )}

      {statistics && (
        <Row gutter={20} className="statistics-row">
          <Col span={6}>
            <div className="stat-card">
              <span className="stat-value">{formatMoney(statistics.totalRevenue)}</span>
              <span className="stat-label">总收入</span>
            </div>
          </Col>
          <Col span={6}>
            <div className="stat-card">
              <span className="stat-value">{statistics.totalOrders}</span>
              <span className="stat-label">总订单</span>
            </div>
          </Col>
          <Col span={6}>
            <div className="stat-card">
              <span className="stat-value">{statistics.todayOrders}</span>
              <span className="stat-label">今日订单</span>
            </div>
          </Col>
          <Col span={6}>
            <div className="stat-card">
              <span className="stat-value">{statistics.avgRating}</span>
              <span className="stat-label">平均评分</span>
            </div>
          </Col>
        </Row>
      )}

      <Card className="orders-card">
        <h3>订单管理</h3>
        {orders.length > 0 ? (
          <Table dataSource={orders} columns={columns} rowKey="id" pagination={false} />
        ) : (
          <Empty description="暂无订单" />
        )}
      </Card>
    </div>
  )
}

export default Merchant
