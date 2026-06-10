import axios from 'axios'
import { ElMessage } from 'element-plus'

const request = axios.create({
  baseURL: '',
  timeout: 15000,
  headers: {}
})

request.interceptors.request.use((config) => {
  const username = localStorage.getItem('bank_username') || 'anonymous'
  config.headers['X-Username'] = username
  return config
})

request.interceptors.response.use(
  (response) => {
    const contentType = response.headers['content-type'] || ''
    if (!contentType.includes('application/json')) {
      return response
    }
    const body = response.data
    if (body && body.code !== 200) {
      ElMessage.error(body.message || '操作失败')
      return Promise.reject(new Error(body.message || '操作失败'))
    }
    return body.data
  },
  (error) => {
    ElMessage.error(error.message || '请求失败')
    return Promise.reject(error)
  }
)

export default request
