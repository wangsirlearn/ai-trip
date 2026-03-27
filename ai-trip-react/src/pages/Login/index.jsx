import { useState } from 'react'
import { Link, useNavigate } from 'react-router-dom'
import { Tabs, Input, Button, message } from 'antd'
import { UserOutlined, LockOutlined, MobileOutlined } from '@ant-design/icons'
import useStore from '@/store'
import { login, register } from '@/api/user'
import './index.css'

const Login = () => {
  const navigate = useNavigate()
  const { login: storeLogin } = useStore()
  const [activeTab, setActiveTab] = useState('login')
  const [loading, setLoading] = useState(false)
  
  const [loginForm, setLoginForm] = useState({
    username: '',
    password: ''
  })
  
  const [registerForm, setRegisterForm] = useState({
    username: '',
    password: '',
    phone: ''
  })

  const handleLogin = async () => {
    if (!loginForm.username || !loginForm.password) {
      message.warning('请输入用户名和密码')
      return
    }
    setLoading(true)
    try {
      const res = await login(loginForm)
      if (res.data?.token) {
        storeLogin(res.data.user, res.data.token)
        navigate('/')
      }
    } catch (error) {
      console.error('登录失败:', error)
      message.error('登录失败，请检查用户名和密码')
    } finally {
      setLoading(false)
    }
  }

  const handleRegister = async () => {
    if (!registerForm.username || !registerForm.password) {
      message.warning('请输入用户名和密码')
      return
    }
    if (registerForm.password.length < 6) {
      message.warning('密码长度至少6位')
      return
    }
    setLoading(true)
    try {
      await register(registerForm)
      setActiveTab('login')
      setLoginForm({ username: registerForm.username, password: '' })
      message.success('注册成功，请登录')
    } catch (error) {
      console.error('注册失败:', error)
      message.error('注册失败，请稍后重试')
    } finally {
      setLoading(false)
    }
  }

  const items = [
    {
      key: 'login',
      label: '登录',
      children: (
        <div className="form-content">
          <Input
            size="large"
            placeholder="请输入用户名"
            prefix={<UserOutlined />}
            value={loginForm.username}
            onChange={(e) => setLoginForm({ ...loginForm, username: e.target.value })}
            onPressEnter={handleLogin}
          />
          <Input.Password
            size="large"
            placeholder="请输入密码"
            prefix={<LockOutlined />}
            value={loginForm.password}
            onPressEnter={handleLogin}
            onChange={(e) => setLoginForm({ ...loginForm, password: e.target.value })}
          />
          <Button
            type="primary"
            className="submit-btn"
            loading={loading}
            onClick={handleLogin}
            size="large"
          >
            登 录
          </Button>
        </div>
      )
    },
    {
      key: 'register',
      label: '注册',
      children: (
        <div className="form-content">
          <Input
            size="large"
            placeholder="请输入用户名"
            prefix={<UserOutlined />}
            value={registerForm.username}
            onChange={(e) => setRegisterForm({ ...registerForm, username: e.target.value })}
          />
          <Input.Password
            size="large"
            placeholder="请设置密码（至少6位）"
            prefix={<LockOutlined />}
            value={registerForm.password}
            onChange={(e) => setRegisterForm({ ...registerForm, password: e.target.value })}
          />
          <Input
            size="large"
            placeholder="请输入手机号（选填）"
            prefix={<MobileOutlined />}
            value={registerForm.phone}
            onChange={(e) => setRegisterForm({ ...registerForm, phone: e.target.value })}
          />
          <Button
            type="primary"
            className="submit-btn"
            loading={loading}
            onClick={handleRegister}
            size="large"
          >
            注 册
          </Button>
        </div>
      )
    }
  ]

  return (
    <div className="login-page">
      {/* 背景动画层 */}
      <div className="login-bg-layer">
        <div className="waves-layer"></div>
        <div className="floating-circle floating-circle-1"></div>
        <div className="floating-circle floating-circle-2"></div>
        <div className="floating-circle floating-circle-3"></div>
        <div className="floating-circle floating-circle-4"></div>
      </div>

      {/* 装饰点 */}
      <div className="decoration-dot decoration-dot-1"></div>
      <div className="decoration-dot decoration-dot-2"></div>
      <div className="decoration-dot decoration-dot-3"></div>
      <div className="decoration-dot decoration-dot-4"></div>

      {/* 动漫风格飞行 */}
      <div className="airplane-wrapper airplane-1">
        <span className="airplane-icon">🛩️</span>
      </div>
      <div className="airplane-wrapper airplane-2">
        <span className="airplane-icon">✈️</span>
      </div>
      <div className="airplane-wrapper airplane-3">
        <span className="airplane-icon">🛫</span>
      </div>

      {/* 海洋装饰 */}
      <span className="sun-decoration sun-decoration-1">☀️</span>
      <span className="coconut-tree coconut-tree-1">🌴</span>
      <span className="coconut-tree coconut-tree-2">🌴</span>

      {/* 定位 */}
      <span className="location-marker location-marker-1">📍</span>
      <span className="location-marker location-marker-2">📍</span>
      <span className="location-marker location-marker-3">📍</span>

      {/* 圆形圈 */}
      <div className="circle-ring circle-ring-1"></div>
      <div className="circle-ring circle-ring-2"></div>
      <div className="circle-ring circle-ring-3"></div>

      {/* 虚线 */}
      <div className="dotted-line dotted-line-1">
        <span className="dot"></span>
        <span className="dot"></span>
        <span className="dot"></span>
        <span className="dot"></span>
        <span className="dot"></span>
      </div>
      <div className="dotted-line dotted-line-2">
        <span className="dot"></span>
        <span className="dot"></span>
        <span className="dot"></span>
        <span className="dot"></span>
      </div>

      {/* 贝壳 */}
      <span className="shell-decoration shell-decoration-1">🐚</span>
      <span className="shell-decoration shell-decoration-2">🐚</span>
      <span className="shell-decoration shell-decoration-3">🐚</span>

      {/* 沙滩球 */}
      <span className="beach-ball beach-ball-1">🏐</span>
      <span className="beach-ball beach-ball-2">⚽</span>

      {/* 帆船 */}
      <span className="sailboat sailboat-1">⛵</span>
      <span className="sailboat sailboat-2">🚤</span>

      {/* 海星 */}
      <span className="starfish starfish-1">⭐</span>
      <span className="starfish starfish-2">⭐</span>

      {/* 螃蟹 */}
      <span className="crab crab-1">🦀</span>
      <span className="crab crab-2">🦀</span>

      <div className="login-container">
        <div className="login-header">
          <div className="logo-wrapper">
            <span className="logo-icon">⛵</span>
            <span className="logo-text">AI旅行</span>
          </div>
        </div>
        
        <Tabs 
          activeKey={activeTab} 
          onChange={setActiveTab} 
          className="login-tabs"
          items={items}
        />
        
        <div className="login-footer">
          <Link to="/">返回首页</Link>
          <span style={{ color: '#ddd' }}>|</span>
          <a href="#">帮助中心</a>
        </div>
      </div>
    </div>
  )
}

export default Login