import axios from "axios";
import { ElMessage } from "element-plus";
const request = axios.create({
    // 默认指向本地后端；改 vue/.env.local 里的 VITE_API_BASE_URL 即可切换环境
    baseURL: import.meta.env.VITE_API_BASE_URL || 'http://localhost:9090',
    timeout: 30000
})

// 请求拦截器：统一带上 JWT
request.interceptors.request.use(config => {
    // 先保证headers一定存在
    config.headers = config.headers || {}
    // FormData 交给浏览器自己设置 Content-Type（要带 boundary）
    if (!(config.data instanceof FormData)) {
        config.headers['Content-Type'] = 'application/json;charset=utf-8';
    }
    const token = localStorage.getItem('xm-pro-token')
    if (token) {
        config.headers['Authorization'] = 'Bearer ' + token
    }
    return config
}, error => {
    return Promise.reject(error)
})

// 清掉登录态并回到登录页
const toLogin = () => {
    localStorage.removeItem('xm-pro-token')
    localStorage.removeItem('xm-pro-user')
    if (location.pathname !== '/Login') {
        // 记下当前所在页面，重新登录后由路由守卫的 redirect 参数送回来
        const back = encodeURIComponent(location.pathname + location.search)
        setTimeout(() => {
            location.href = '/Login?redirect=' + back
        }, 500)
    }
}

// 响应拦截器
request.interceptors.response.use(response => {
    let res = response.data;
    return res;
}, error => {
    const status = error.response?.status
    if (status === 401) {
        // Token 缺失、被篡改或已过期
        ElMessage.error('登录已失效，请重新登录')
        toLogin()
    } else if (status === 403) {
        ElMessage.error(error.response?.data?.msg || '没有权限访问该功能')
    } else if (status === 413) {
        // 上传文件超过容器上限（5~10MB 之间的由后端给具体提示，超过 10MB 才会走到这里）
        ElMessage.error('文件过大，请上传 5MB 以内的图片')
    } else if (status === 404) {
        ElMessage.error('未找到请求接口')
    } else if (status === 500) {
        // 后端业务异常会带具体 msg（如「第 3 行：工号已存在」），优先显示它，拿不到才用兜底文案
        ElMessage.error(error.response?.data?.msg || '系统异常，请查看后端控制台报错')
    } else {
        console.error(error.message)
    }
    return Promise.reject(error)
})

export default request
