import request from './request'

// ---------- 认证 ----------
export const login = data => request.post('/auth/login', data)
export const register = data => request.post('/auth/register', data)

// ---------- 用户 ----------
export const getMe = () => request.get('/user/me')
export const updateMe = data => request.put('/user/me', data)

// ---------- 分类 ----------
export const getCategories = () => request.get('/category/list')

// ---------- 商品 ----------
export const getGoods = params => request.get('/goods', { params })
export const getGoodsDetail = id => request.get(`/goods/${id}`)
export const publishGoods = data => request.post('/goods', data)
export const updateGoods = (id, data) => request.put(`/goods/${id}`, data)
export const offGoods = id => request.put(`/goods/${id}/off`)
export const onGoods = id => request.put(`/goods/${id}/on`)
export const myGoods = params => request.get('/goods/mine', { params })

// ---------- 收藏 ----------
export const addFavorite = goodsId => request.post(`/favorite/${goodsId}`)
export const removeFavorite = goodsId => request.delete(`/favorite/${goodsId}`)
export const myFavorites = params => request.get('/favorite/mine', { params })

// ---------- 订单 ----------
export const createOrder = data => request.post('/order', data)
export const cancelOrder = id => request.put(`/order/${id}/cancel`)
export const confirmOrder = id => request.put(`/order/${id}/confirm`)
export const finishOrder = id => request.put(`/order/${id}/finish`)
export const boughtOrders = params => request.get('/order/bought', { params })
export const soldOrders = params => request.get('/order/sold', { params })

// ---------- 举报 ----------
export const submitReport = data => request.post('/report', data)

// ---------- 管理后台 ----------
export const adminStats = () => request.get('/admin/stats')
export const adminUsers = params => request.get('/admin/users', { params })
export const banUser = id => request.put(`/admin/users/${id}/ban`)
export const unbanUser = id => request.put(`/admin/users/${id}/unban`)
export const adminGoods = params => request.get('/admin/goods', { params })
export const adminOffGoods = id => request.put(`/admin/goods/${id}/off`)
export const adminOnGoods = id => request.put(`/admin/goods/${id}/on`)
export const adminOrders = params => request.get('/admin/orders', { params })
export const adminReports = params => request.get('/admin/reports', { params })
export const handleReport = id => request.put(`/admin/reports/${id}/handle`)
export const rejectReport = id => request.put(`/admin/reports/${id}/reject`)
