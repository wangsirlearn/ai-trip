import { Outlet } from 'react-router-dom'
import { Header, Footer } from '@/components'
import './index.css'

/**
 * 布局组件
 * 包含Header和Footer的公共布局
 */
const Layout = () => {
  return (
    <div className="layout">
      <Header />
      <main className="main-content">
        <Outlet />
      </main>
      <Footer />
    </div>
  )
}

export default Layout
