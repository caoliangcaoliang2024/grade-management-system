import axios from 'axios'
import { ElMessage } from 'element-plus'

const service = axios.create({
  baseURL: '/api',
  timeout: 20000
})

// 请求拦截：自动携带 JWT
service.interceptors.request.use((config) => {
  const token = localStorage.getItem('gms_token')
  if (token) {
    config.headers.Authorization = `Bearer ${token}`
  }
  return config
})

// 响应拦截：统一处理业务码
service.interceptors.response.use(
  (response) => {
    // 文件流直接返回
    if (response.config.responseType === 'blob') {
      return response
    }
    const res = response.data
    if (res && res.code === 200) {
      return res
    }
    if (res && res.code === 401) {
      localStorage.removeItem('gms_token')
      localStorage.removeItem('gms_user')
      if (window.location.pathname !== '/login') {
        ElMessage.warning('登录已过期，请重新登录')
        window.location.href = '/login'
      }
      return Promise.reject(new Error(res.msg || '未登录'))
    }
    ElMessage.error((res && res.msg) || '操作失败')
    return Promise.reject(new Error((res && res.msg) || '操作失败'))
  },
  (error) => {
    let msg = '网络异常，请检查后端服务是否正常'
    if (error.response) {
      msg = error.response.status === 403 ? '无权限访问' : `请求失败（${error.response.status}）`
    }
    ElMessage.error(msg)
    return Promise.reject(error)
  }
)

/**
 * 文件下载（CSV 导出）
 */
export async function downloadFile(url, params, fallbackName = 'export.csv') {
  const response = await service.get(url, { params, responseType: 'blob' })
  const blob = response.data
  const disposition = response.headers['content-disposition'] || ''
  let filename = fallbackName
  const match = disposition.match(/filename\*=UTF-8''([^;]+)/i)
  if (match && match[1]) {
    filename = decodeURIComponent(match[1])
  }
  const link = document.createElement('a')
  const objectUrl = URL.createObjectURL(blob)
  link.href = objectUrl
  link.download = filename
  document.body.appendChild(link)
  link.click()
  document.body.removeChild(link)
  URL.revokeObjectURL(objectUrl)
  ElMessage.success('导出成功，文件已开始下载')
}

export default service