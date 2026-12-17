import axios, { type AxiosError } from 'axios'
import { ElMessage } from 'element-plus'

export interface ApiResponse<T> { success: boolean; message: string; data: T }
export const http = axios.create({ baseURL: '/api', timeout: 15000 })
http.interceptors.request.use((config) => {
  const token = localStorage.getItem('flowdesk-token')
  if (token) config.headers.Authorization = `Bearer ${token}`
  return config
})
http.interceptors.response.use((response) => {
  const body = response.data as ApiResponse<unknown>
  if (body && body.success === false) {
    ElMessage.error(body.message || '请求失败')
    return Promise.reject(new Error(body.message || '请求失败'))
  }
  return body
}, (error: AxiosError<{ message?: string }>) => {
  const status = error.response?.status
  if (status === 401) {
    localStorage.removeItem('flowdesk-token')
    localStorage.removeItem('flowdesk-user')
    if (location.pathname !== '/login') location.href = '/login'
  } else if (status === 403) ElMessage.error(error.response?.data?.message || '没有操作权限')
  else ElMessage.error(error.response?.data?.message || error.message || '网络请求失败')
  return Promise.reject(error)
})
export async function get<T>(url: string, params?: Record<string, unknown>): Promise<T> {
  const res = await http.get(url, { params }) as unknown as ApiResponse<T>; return res.data
}
export async function post<T>(url: string, data?: unknown): Promise<T> {
  const res = await http.post(url, data) as unknown as ApiResponse<T>; return res.data
}
export async function patch<T>(url: string, data?: unknown): Promise<T> {
  const res = await http.patch(url, data) as unknown as ApiResponse<T>; return res.data
}
