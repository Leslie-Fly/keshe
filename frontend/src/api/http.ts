import axios, { type AxiosRequestConfig } from 'axios'

const instance = axios.create({
    baseURL: import.meta.env.VITE_API_BASE_URL || '',
    timeout: 10000,
})

instance.interceptors.response.use(
    (response) => response.data,
    (error) => {
        // 提取后端返回的具体错误信息，转换为中文可读消息
        let message = '请求失败'
        const data = error.response?.data
        if (data) {
            if (typeof data === 'string') {
                message = data
            } else if (data.message) {
                message = data.message
            } else if (data.error) {
                message = data.error
            }
        } else if (error.message) {
            message = error.message
        }
        return Promise.reject(new Error(message))
    },
)

const http = {
    get<T>(url: string, config?: AxiosRequestConfig): Promise<T> {
        return instance.get<T>(url, config) as unknown as Promise<T>
    },
    post<T>(url: string, data?: unknown, config?: AxiosRequestConfig): Promise<T> {
        return instance.post<T>(url, data, config) as unknown as Promise<T>
    },
    put<T>(url: string, data?: unknown, config?: AxiosRequestConfig): Promise<T> {
        return instance.put<T>(url, data, config) as unknown as Promise<T>
    },
    delete<T>(url: string, config?: AxiosRequestConfig): Promise<T> {
        return instance.delete<T>(url, config) as unknown as Promise<T>
    },
}

export default http
