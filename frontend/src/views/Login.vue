<template>
  <div class="login-container">
    <div class="glass-card">
      <div class="card-header">
        <h1>毕业季文创众筹平台</h1>
        <p>欢迎登录</p>
      </div>
      
      <el-form
        ref="loginFormRef"
        :model="loginForm"
        :rules="loginRules"
        class="login-form"
      >
        <div class="input-group">
          <el-icon class="input-icon"><User /></el-icon>
          <el-input
            v-model="loginForm.username"
            placeholder="用户名"
            class="glass-input"
            clearable
          />
        </div>
        
        <div class="input-group">
          <el-icon class="input-icon"><Lock /></el-icon>
          <el-input
            v-model="loginForm.password"
            type="password"
            placeholder="密码"
            class="glass-input"
            show-password
            @keyup.enter="handleLogin"
          />
        </div>
        
        <el-button
          type="primary"
          class="login-btn"
          :loading="loading"
          @click="handleLogin"
        >
          登录
        </el-button>
        
        <div class="footer-links">
          <span>还没有账号？</span>
          <a @click="goToRegister">立即注册</a>
        </div>
      </el-form>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, computed } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '../stores/user'
import { User, Lock } from '@element-plus/icons-vue'

const router = useRouter()
const userStore = useUserStore()

const loginFormRef = ref(null)
const loading = ref(false)

const loginForm = reactive({
  username: '',
  password: ''
})

// 背景样式计算 - 使用bing.img.run提供的每日壁纸直链
const bgStyle = computed(() => {
  // 使用国内镜像API，无需fetch，直接使用图片URL
  // 参考: https://bing.img.run/api.html
  //return 'url(https://bing.img.run/rand_uhd.php) center/cover no-repeat'
  //return 'url(https://uapis.cn/api/v1/image/bing-daily) center/cover no-repeat'
  return 'url(https://bing.img.run/rand_uhd.php) center/cover no-repeat'
})

const loginRules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' }
  ]
}

async function handleLogin() {
  if (!loginFormRef.value) return
  
  await loginFormRef.value.validate(async (valid) => {
    if (valid) {
      loading.value = true
      try {
        await userStore.login(loginForm)
        
        // 登录成功后根据角色跳转
        const userInfo = userStore.userInfo
        const redirect = router.currentRoute.value.query.redirect
        
        if (userInfo.role === 'admin') {
          // 管理员跳转到后台
          router.push('/admin/dashboard')
        } else if (redirect) {
          // 如果有重定向参数，跳转到指定页面
          router.push(redirect)
        } else {
          // 普通用户跳转到首页
          router.push('/')
        }
      } catch (error) {
        console.error('登录失败:', error)
      } finally {
        loading.value = false
      }
    }
  })
}

function goToRegister() {
  router.push('/register')
}
</script>

<style scoped>
.login-container {
  min-height: 100vh;
  width: 100vw;
  display: flex;
  justify-content: center;
  align-items: center;
  background: v-bind(bgStyle);
  position: relative;
  overflow: hidden;
}

.login-container::after {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.3);
  z-index: 0;
}

.login-container::before {
  content: '';
  position: absolute;
  width: 200%;
  height: 200%;
  background: 
    radial-gradient(circle, rgba(255,255,255,0.1) 1px, transparent 1px),
    radial-gradient(circle, rgba(255,255,255,0.1) 1px, transparent 1px);
  background-size: 50px 50px;
  background-position: 0 0, 25px 25px;
  animation: float 20s linear infinite;
}

@keyframes float {
  0% {
    transform: translate(0, 0);
  }
  100% {
    transform: translate(50px, 50px);
  }
}

.glass-card {
  position: relative;
  width: 420px;
  padding: 50px 40px;
  background: rgba(255, 255, 255, 0.15);
  backdrop-filter: blur(20px);
  -webkit-backdrop-filter: blur(20px);
  border-radius: 20px;
  border: 1px solid rgba(255, 255, 255, 0.25);
  box-shadow: 0 8px 32px rgba(0, 0, 0, 0.1);
  z-index: 1;
}

.card-header {
  text-align: center;
  margin-bottom: 40px;
}

.card-header h1 {
  font-size: 28px;
  font-weight: 600;
  color: #fff;
  margin: 0 0 10px 0;
  text-shadow: 0 2px 10px rgba(0, 0, 0, 0.1);
}

.card-header p {
  font-size: 14px;
  color: rgba(255, 255, 255, 0.9);
  margin: 0;
}

.login-form {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.input-group {
  position: relative;
  display: flex;
  align-items: center;
}

.input-icon {
  position: absolute;
  left: 15px;
  font-size: 20px;
  color: rgba(255, 255, 255, 0.8);
  z-index: 2;
}

.glass-input :deep(.el-input__wrapper) {
  padding-left: 45px;
  height: 50px;
  background: rgba(255, 255, 255, 0.2);
  backdrop-filter: blur(10px);
  -webkit-backdrop-filter: blur(10px);
  border: 1px solid rgba(255, 255, 255, 0.3);
  border-radius: 12px;
  box-shadow: none;
  transition: all 0.3s ease;
}

.glass-input :deep(.el-input__wrapper:hover) {
  background: rgba(255, 255, 255, 0.25);
  border-color: rgba(255, 255, 255, 0.4);
}

.glass-input :deep(.el-input__wrapper.is-focus) {
  background: rgba(255, 255, 255, 0.3);
  border-color: rgba(255, 255, 255, 0.5);
  box-shadow: 0 0 0 3px rgba(255, 255, 255, 0.1);
}

.glass-input :deep(.el-input__inner) {
  color: #fff;
  font-size: 15px;
}

.glass-input :deep(.el-input__inner::placeholder) {
  color: rgba(255, 255, 255, 0.6);
}

.glass-input :deep(.el-input__suffix) {
  color: rgba(255, 255, 255, 0.8);
}

.glass-input :deep(.el-input__clear) {
  color: rgba(255, 255, 255, 0.8);
}

.login-btn {
  height: 50px;
  font-size: 16px;
  font-weight: 600;
  border: none;
  border-radius: 12px;
  background: linear-gradient(135deg, rgba(255, 255, 255, 0.3) 0%, rgba(255, 255, 255, 0.1) 100%);
  backdrop-filter: blur(10px);
  -webkit-backdrop-filter: blur(10px);
  border: 1px solid rgba(255, 255, 255, 0.4);
  color: #fff;
  cursor: pointer;
  transition: all 0.3s ease;
  margin-top: 10px;
  text-shadow: 0 2px 4px rgba(0, 0, 0, 0.2);
}

.login-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 8px 20px rgba(102, 126, 234, 0.4);
}

.login-btn:active {
  transform: translateY(0);
}

.footer-links {
  text-align: center;
  margin-top: 20px;
  font-size: 14px;
  color: rgba(255, 255, 255, 0.9);
}

.footer-links span {
  margin-right: 8px;
}

.footer-links a {
  color: #fff;
  font-weight: 600;
  text-decoration: none;
  cursor: pointer;
  transition: all 0.3s ease;
}

.footer-links a:hover {
  text-decoration: underline;
}

/* 响应式 */
@media (max-width: 768px) {
  .glass-card {
    width: 90%;
    padding: 40px 30px;
  }
}
</style>
