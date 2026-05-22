import axios from 'axios'
import { ElMessage } from 'element-plus'

const service = axios.create({
  baseURL: '/api',
  timeout: 10000,
})

// 请求拦截器
service.interceptors.request.use(
  (config) => {
    const token = localStorage.getItem('token')
    if (token) {
      // 统一在请求头中携带 Token
      config.headers['Authorization'] = `Bearer ${token}`
    }
    return config
  },
  (error) => {
    return Promise.reject(error)
  }
)

// 响应拦截器
service.interceptors.response.use(
  (response) => {
    const res = response.data
    if (res.code !== 200) {
      const isGet = response.config.method?.toLowerCase() === 'get'
      
      if (!isGet) {
        ElMessage.error(res.msg || '操作失败')
      }
      
      if (res.code === 401) {
        localStorage.removeItem('token')
        window.location.href = '/login'
      }
      return Promise.reject(new Error(res.msg || 'Error'))
    }
    return res
  },
  (error) => {
    if (error.response?.status === 423) {
      localStorage.removeItem('token')
      ElMessage.error('您的账户已被管理员锁定，请重新登录')
      window.location.href = '/login'
      return Promise.reject(error)
    }
    const isGet = error.config?.method?.toLowerCase() === 'get'
    if (!isGet) {
      const message = error.response?.data?.msg || error.message || '网络连接异常'
      ElMessage.error(message)
    }
    return Promise.reject(error)
  }
)

export default service
