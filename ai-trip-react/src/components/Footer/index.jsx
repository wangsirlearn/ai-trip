import { Link } from 'react-router-dom'
import './index.css'

/**
 * 页脚组件
 * 包含版权信息、联系方式、友链等
 */
const Footer = () => {
  const currentYear = new Date().getFullYear()

  return (
    <footer className="footer">
      <div className="footer-wave"></div>
      <div className="footer-content">
        {/* 左侧：品牌信息 */}
        <div className="footer-brand">
          <div className="brand-logo">
            <span className="logo-icon">⛵</span>
            <span className="logo-text">AI旅行</span>
          </div>
          <p className="brand-desc">智能旅行平台，为您提供一站式旅游服务</p>
        </div>

        {/* 中间：快速链接 */}
        <div className="footer-links">
          <div className="link-group">
            <h4>产品服务</h4>
            <Link to="/hotel">酒店预订</Link>
            <Link to="/scenic">景点门票</Link>
            <Link to="/search">搜索攻略</Link>
          </div>
          <div className="link-group">
            <h4>关于我们</h4>
            <Link to="/about">公司介绍</Link>
            <Link to="/contact">联系方式</Link>
            <Link to="/privacy">隐私政策</Link>
          </div>
        </div>

        {/* 右侧：联系方式 */}
        <div className="footer-contact">
          <h4>联系我们</h4>
          <p>客服热线：400-888-8888</p>
          <p>邮箱：support@aitrip.com</p>
          <div className="social-icons">
            <span className="social-icon">微</span>
            <span className="social-icon">博</span>
            <span className="social-icon">信</span>
          </div>
        </div>
      </div>

      {/* 底部：版权信息 */}
      <div className="footer-bottom">
        <p>© {currentYear} AI旅行平台 版权所有 | ICP备案号：京ICP备XXXXXXXX号</p>
      </div>
    </footer>
  )
}

export default Footer
