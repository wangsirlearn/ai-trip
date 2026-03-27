import { Routes, Route, Navigate } from 'react-router-dom'
import Layout from '@/components/Layout'
import Home from '@/pages/Home'
import Login from '@/pages/Login'
import HotelList from '@/pages/HotelList'
import HotelDetail from '@/pages/HotelDetail'
import ScenicList from '@/pages/ScenicList'
import ScenicDetail from '@/pages/ScenicDetail'
import OrderList from '@/pages/OrderList'
import Search from '@/pages/Search'
import Merchant from '@/pages/Merchant'
import Chat from '@/pages/Chat'
import Profile from '@/pages/Profile'

export default function router() {
  return (
    <Routes>
      <Route path="/" element={<Layout />}>
        <Route index element={<Home />} />
        <Route path="hotel" element={<HotelList />} />
        <Route path="hotel/:id" element={<HotelDetail />} />
        <Route path="scenic" element={<ScenicList />} />
        <Route path="scenic/:id" element={<ScenicDetail />} />
        <Route path="orders" element={<OrderList />} />
        <Route path="search" element={<Search />} />
        <Route path="merchant" element={<Merchant />} />
        <Route path="chat" element={<Chat />} />
        <Route path="profile" element={<Profile />} />
      </Route>
      <Route path="/login" element={<Login />} />
      <Route path="/register" element={<Login />} />
    </Routes>
  )
}
