import { useState } from 'react'
import { Link, useNavigate } from 'react-router-dom'
import { Form, Input, Button, Tabs, message } from 'antd'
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
      message.error('登录失败')
    } finally {
      setLoading(false)
    }
  }

  const handleRegister = async () => {
    if (!registerForm.username || !registerForm.password) {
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
      message.error('注册失败')
    } finally {
      setLoading(false)
    }
  }

  return (
    <div className="login-page">
      <div className="login-container">
        <div className="login-header">
          <span className="logo-icon">✈</span>
          <span className="logo-text">AI旅行</span>
        </div>
        
        <Tabs activeKey={activeTab} onChange={setActiveTab} className="login-tabs">
          <Tabs.TabPane tab="登录" key="login">
            <Form className="login-form">
              <Form.Item>
                <Input
                  value={loginForm.username}
                  placeholder="请输入用户名"
                  prefix={<span>👤</span>}
                  onChange={(e) => setLoginForm({ ...loginForm, username: e.target.value })}
                  onPressEnter={handleLogin}
                />
              </Form.Item>
              <Form.Item>
                <Input.Password
                  value={loginForm.password}
                  placeholder="请输入密码"
                  prefix={<span>🔒</span>}
                  onPressEnter={handleLogin}
                  onChange={(e) => setLoginForm({ ...loginForm, password: e.target.value })}
                />
              </Form.Item>
              <Form.Item>
                <Button
                  type="primary"
                  className="submit-btn"
                  loading={loading}
                  onClick={handleLogin}
                  block
                >
                  登录
                </Button>
              </Form.Item>
            </Form>
          </Tabs.TabPane>
          
          <Tabs.TabPane tab="注册" key="register">
            <Form className="login-form">
              <Form.Item>
                <Input
                  value={registerForm.username}
                  placeholder="请输入用户名"
                  prefix={<span>👤</span>}
                  onChange={(e) => setRegisterForm({ ...registerForm, username: e.target.value })}
                />
              </Form.Item>
              <Form.Item>
                <Input.Password
                  value={registerForm.password}
                  placeholder="请输入密码"
                  prefix={<span>🔒</span>}
                  onChange={(e) => setRegisterForm({ ...registerForm, password: e.target.value })}
                />
              </Form.Item>
              <Form.Item>
                <Input
                  value={registerForm.phone}
                  placeholder="请输入手机号（选填）"
                  prefix={<span>📱</span>}
                  onChange={(e) => setRegisterForm({ ...registerForm, phone: e.target.value })}
                />
              </Form.Item>
              <Form.Item>
                <Button
                  type="primary"
                  className="submit-btn"
                  loading={loading}
                  onClick={handleRegister}
                  block
                >
                  注册
                </Button>
              </Form.Item>
            </Form>
          </Tabs.TabPane>
        </Tabs>
        
        <div className="login-footer">
          <Link to="/">返回首页</Link>
        </div>
      </div>
    </div>
  )
}

export default Login
