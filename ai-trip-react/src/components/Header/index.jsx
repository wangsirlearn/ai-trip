import { useState } from 'react'
import { Link, useNavigate } from 'react-router-dom'
import { Input, Button, Dropdown, Avatar, Badge } from 'antd'
import { SearchOutlined, UserOutlined, DownOutlined } from '@ant-design/icons'
import useStore from '@/store'
import './index.css'

const Header = () => {
  const navigate = useNavigate()
  const { userInfo, token, logout } = useStore()
  const [searchKeyword, setSearchKeyword] = useState('')

  const handleSearch = () => {
    if (searchKeyword.trim()) {
      navigate(`/search?keyword=${encodeURIComponent(searchKeyword.trim())}`)
    }
  }

  const handleLogout = () => {
    logout()
    navigate('/')
  }

  const userAvatar = userInfo?.avatar || 'https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png'

  const items = [
    { key: 'profile', label: <span onClick={() => navigate('/profile')}>个人中心</span> },
    { key: 'orders', label: <span onClick={() => navigate('/orders')}>我的订单</span> },
    { key: 'merchant', label: <span onClick={() => navigate('/merchant')}>商家中心</span> },
    { type: 'divider' },
    { key: 'logout', label: <span onClick={handleLogout}>退出登录</span> }
  ]

  return (
    <header className="header">
      <div className="header-content">
        <div className="header-logo" onClick={() => navigate('/')}>
          <span className="logo-icon">✈</span>
          <span className="logo-text">AI旅行</span>
        </div>

        <div className="header-search">
          <Input.Search
            placeholder="搜索酒店、景点..."
            allowClear
            enterButton={<SearchOutlined />}
            onSearch={handleSearch}
            onChange={(e) => setSearchKeyword(e.target.value)}
          />
        </div>

        <nav className="header-nav">
          <Link to="/" className="nav-link">首页</Link>
          <Link to="/hotel" className="nav-link">酒店</Link>
          <Link to="/scenic" className="nav-link">景点</Link>
          <Link to="/chat" className="nav-link">AI客服</Link>
        </nav>

        <div className="header-user">
          {token ? (
            <Dropdown menu={{ items }} trigger={['click']}>
              <div className="user-info">
                <Avatar src={userAvatar} />
                <span className="user-name">{userInfo?.username || '用户'}</span>
                <DownOutlined />
              </div>
            </Dropdown>
          ) : (
            <div className="auth-buttons">
              <Button type="primary" onClick={() => navigate('/login')}>登录</Button>
              <Button onClick={() => navigate('/register')}>注册</Button>
            </div>
          )}
        </div>
      </div>
    </header>
  )
}

export default Header
