import { useState, useEffect } from 'react'
import { useNavigate } from 'react-router-dom'
import { Card, Form, Input, Button, Avatar, message } from 'antd'
import { getUserInfo } from '@/api/user'
import useStore from '@/store'
import './index.css'

const Profile = () => {
  const navigate = useNavigate()
  const { token, userInfo, setUserInfo } = useStore()
  const [loading, setLoading] = useState(true)
  const [profile, setProfile] = useState({
    username: '',
    phone: '',
    email: '',
    avatar: ''
  })

  useEffect(() => {
    if (!token) {
      navigate('/login')
      return
    }
    loadUserInfo()
  }, [token])

  const loadUserInfo = async () => {
    setLoading(true)
    try {
      const res = await getUserInfo()
      if (res.data) {
        setProfile(res.data)
        setUserInfo(res.data)
      }
    } catch (error) {
      console.error('获取用户信息失败:', error)
    } finally {
      setLoading(false)
    }
  }

  const handleAvatarChange = () => {
    message.info('头像修改功能开发中')
  }

  return (
    <div className="profile-page">
      <div className="page-header">
        <h1>个人中心</h1>
        <p>管理您的个人资料</p>
      </div>

      <Card className="profile-card">
        <div className="avatar-section">
          <Avatar size={100} src={profile.avatar || 'https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png'} />
          <Button size="small" onClick={handleAvatarChange}>更换头像</Button>
        </div>

        <Form className="profile-form" layout="vertical">
          <Form.Item label="用户名">
            <Input value={profile.username} disabled />
          </Form.Item>
          <Form.Item label="手机号">
            <Input value={profile.phone} onChange={(e) => setProfile({ ...profile, phone: e.target.value })} />
          </Form.Item>
          <Form.Item label="邮箱">
            <Input value={profile.email} onChange={(e) => setProfile({ ...profile, email: e.target.value })} />
          </Form.Item>
          <Form.Item label="会员积分">
            <Input value={profile.points || 0} disabled />
          </Form.Item>
          <Form.Item>
            <Button type="primary">保存修改</Button>
          </Form.Item>
        </Form>
      </Card>
    </div>
  )
}

export default Profile
