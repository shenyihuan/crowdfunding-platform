// 后端API配置
// 根据当前访问的地址动态确定后端地址
const getBaseURL = () => {
  // 如果是开发环境，使用 vite proxy
  if (import.meta.env.DEV) {
    return '/api'
  }
  
  // 生产环境或局域网访问
  // 获取当前访问的host（包含IP和端口）
  const protocol = window.location.protocol // http: 或 https:
  const hostname = window.location.hostname // IP或域名
  const port = '8080' // 后端端口
  
  // 如果是localhost，使用localhost
  if (hostname === 'localhost' || hostname === '127.0.0.1') {
    return `${protocol}//localhost:${port}/api`
  }
  
  // 否则使用当前hostname（局域网IP）
  return `${protocol}//${hostname}:${port}/api`
}

// 获取完整的文件访问URL（用于图片等静态资源）
const getFileURL = (relativePath) => {
  if (!relativePath) return ''
  
  // 如果已经是完整URL，直接返回
  if (relativePath.startsWith('http://') || relativePath.startsWith('https://')) {
    return relativePath
  }
  
  // 如果是相对路径，添加后端地址
  const baseURL = getBaseURL()
  return `${baseURL}${relativePath}`
}

export const API_BASE_URL = getBaseURL()
export { getFileURL }

