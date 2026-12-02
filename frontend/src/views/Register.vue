<template>
  <div class="register-container">
    <div class="glass-card">
      <div class="card-header">
        <h1>注册账号</h1>
        <p>加入毕业季文创众筹平台</p>
      </div>

      <el-form
          ref="registerFormRef"
          :model="registerForm"
          :rules="registerRules"
          class="login-form"
      >
        <div class="input-group">
          <el-icon class="input-icon"><User /></el-icon>
          <el-input
              v-model="registerForm.username"
              placeholder="用户名"
              class="glass-input"
              maxlength="20"
              clearable
          />
        </div>

        <div class="input-group">
          <el-icon class="input-icon"><Lock /></el-icon>
          <el-input
              v-model="registerForm.password"
              type="password"
              placeholder="密码（6-20位）"
              class="glass-input"
              show-password
          />
        </div>

        <div class="input-group">
          <el-icon class="input-icon"><Lock /></el-icon>
          <el-input
              v-model="registerForm.confirmPassword"
              type="password"
              placeholder="确认密码"
              class="glass-input"
              show-password
          />
        </div>

        <div class="input-group">
          <el-icon class="input-icon"><UserFilled /></el-icon>
          <el-input
              v-model="registerForm.realName"
              placeholder="真实姓名"
              class="glass-input"
              clearable
          />
        </div>

        <div class="input-group">
          <el-icon class="input-icon"><School /></el-icon>
          <el-input
              v-model="registerForm.department"
              placeholder="院系（如：信息技术与工程学院）"
              class="glass-input"
              maxlength="50"
              clearable
          />
        </div>

        <div class="input-group">
          <el-icon class="input-icon"><Calendar /></el-icon>
          <el-input
              v-model="registerForm.grade"
              placeholder="年级（如：2025）"
              class="glass-input"
              maxlength="10"
              clearable
          />
        </div>

        <div class="input-group">
          <el-icon class="input-icon"><Phone /></el-icon>
          <el-input
              v-model="registerForm.phone"
              placeholder="手机号"
              class="glass-input"
              maxlength="11"
              clearable
          />
        </div>

        <el-button
            type="primary"
            class="login-btn"
            :loading="loading"
            @click="handleRegister"
        >
          注册
        </el-button>

        <div class="footer-links">
          <span>已有账号？</span>
          <a @click="goToLogin">立即登录</a>
        </div>
      </el-form>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, computed } from 'vue'
import { useRouter } from 'vue-router'
import { register } from '../api/user'
import { ElMessage } from 'element-plus'
import { User, Lock, UserFilled, School, Calendar, Phone } from '@element-plus/icons-vue'

const router = useRouter()

const registerFormRef = ref(null)
const loading = ref(false)

const registerForm = reactive({
  username: '',
  password: '',
  confirmPassword: '',
  realName: '',
  department: '',
  grade: '',
  phone: ''
})

// 背景地址 和 登录页完全一致
const bgStyle = computed(() => {
  return 'url(https://bing.img.run/rand_uhd.php) center/cover no-repeat'
})

function validateConfirmPassword(rule, value, callback) {
  if (value !== registerForm.password) {
    callback(new Error('两次输入的密码不一致'))
  } else {
    callback()
  }
}

function validatePhone(rule, value, callback) {
  const phoneReg = /^1[3-9]\d{9}$/
  if (!phoneReg.test(value)) {
    callback(new Error('请输入正确的手机号'))
  } else {
    callback()
  }
}

const registerRules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 3, max: 20, message: '用户名长度在3-20个字符', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, max: 20, message: '密码长度在6-20个字符', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请再次输入密码', trigger: 'blur' },
    { validator: validateConfirmPassword, trigger: 'blur' }
  ],
  realName: [
    { required: true, message: '请输入真实姓名', trigger: 'blur' }
  ],
  department: [
    { required: true, message: '请输入院系', trigger: 'blur' }
  ],
  grade: [
    { required: true, message: '请输入年级', trigger: 'blur' }
  ],
  phone: [
    { required: true, message: '请输入手机号', trigger: 'blur' },
    { validator: validatePhone, trigger: 'blur' }
  ]
}

async function handleRegister() {
  if (!registerFormRef.value) return

  await registerFormRef.value.validate(async (valid) => {
    if (valid) {
      loading.value = true
      try {
        await register(registerForm)
        ElMessage.success('注册成功，请登录')
        setTimeout(() => {
          router.push('/login')
        }, 1500)
      } catch (error) {
        console.error('注册失败:', error)
      } finally {
        loading.value = false
      }
    }
  })
}

function goToLogin() {
  router.push('/login')
}
</script>

<style scoped>
/* 1. 全局强制隐藏滚动条，根除所有滚动条根源 */
:global(body), :global(html) {
  margin: 0;
  padding: 0;
  box-sizing: border-box;
  overflow: hidden !important; /* 强制隐藏页面所有滚动条 */
  height: 100%;
}
:global(*) { box-sizing: inherit; }

/* 2. 容器样式 和登录页完全一致，仅新增高度100% */
.register-container {
  min-height: 100vh;
  height: 100%; /* 新增：填满视口高度，不溢出 */
  width: 100%;
  box-sizing: border-box;
  display: flex;
  justify-content: center;
  align-items: center; /* 和登录页一致的垂直居中 */
  background: v-bind(bgStyle);
  position: relative;
  overflow: hidden !important; /* 双重保险：容器内无溢出 */
}

/* 遮罩层、网格动画 和登录页完全一致 */
.register-container::after {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.3);
  z-index: 0;
}
.register-container::before {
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
  0% { transform: translate(0, 0); }
  100% { transform: translate(50px, 50px); }
}

/* 3. 玻璃卡片 关键修改：精准限制高度，无感知压缩间距 */
.glass-card {
  position: relative;
  width: 420px; /* 和登录页一致 */
  padding: 50px 40px; /* 和登录页一致，不修改 */
  /* 核心：卡片最大高度 = 视口高度 - 40px（上下各留20px间距），刚好适配 */
  max-height: calc(100vh - 40px);
  /* 强制卡片内不滚动，所有内容必须在这个高度内 */
  overflow: hidden !important;
  background: rgba(255, 255, 255, 0.15);
  backdrop-filter: blur(20px);
  -webkit-backdrop-filter: blur(20px);
  border-radius: 20px;
  border: 1px solid rgba(255, 255, 255, 0.25);
  box-shadow: 0 8px 32px rgba(0, 0, 0, 0.1);
  z-index: 1;
}

/* 4. 标题区域 无感知压缩间距：从40px降到35px，肉眼看不出 */
.card-header {
  text-align: center;
  margin-bottom: 35px; /* 微调：比登录页少5px，减少高度 */
}
.card-header h1 {
  font-size: 28px; /* 和登录页一致 */
  font-weight: 600;
  color: #fff;
  margin: 0 0 10px 0;
  text-shadow: 0 2px 10px rgba(0, 0, 0, 0.1);
}
.card-header p {
  font-size: 14px; /* 和登录页一致 */
  color: rgba(255, 255, 255, 0.9);
  margin: 0;
}

/* 5. 表单区域 无感知压缩间距：从20px降到18px，不影响视觉 */
.login-form {
  display: flex;
  flex-direction: column;
  gap: 18px; /* 微调：比登录页少2px，关键降高度 */
}

/* 6. 输入框、图标、按钮 所有样式 和登录页完全一致，一行不改 */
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

/* 响应式 和登录页完全一致 */
@media (max-width: 768px) {
  .glass-card {
    width: 90%;
    padding: 40px 30px;
    max-height: calc(100vh - 20px); /* 手机端留10px上下间距 */
  }
}
</style>