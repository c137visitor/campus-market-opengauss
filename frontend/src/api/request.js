import axios from 'axios'
import { ElMessage } from 'element-plus'
import { store } from '../store'

const request = axios.create({
  baseURL: '/api',
  timeout: 15000
})

request.interceptors.request.use(config => {
  if (store.token) {
    config.headers.Authorization = 'Bearer ' + store.token
  }
  return config
})

request.interceptors.response.use(
  res => {
    const r = res.data
    if (r.code === 0) {
      return r.data
    }
    if (r.code === 401) {
      store.logout()
      if (location.pathname !== '/login') {
        location.href = '/login'
      }
    }
    ElMessage.error(r.msg || '操作失败')
    return Promise.reject(new Error(r.msg || '操作失败'))
  },
  err => {
    const status = err.response?.status
    const msg = err.response?.data?.msg
    if (status === 401) {
      store.logout()
      if (location.pathname !== '/login') {
        location.href = '/login'
      }
      ElMessage.error(msg || '请先登录')
    } else if (status === 403) {
      ElMessage.error(msg || '无权限操作')
    } else {
      ElMessage.error(msg || '网络错误，请稍后重试')
    }
    return Promise.reject(err)
  }
)

export default request
