<template>
  <div class="front-layout">
    <!-- 顶部导航栏 -->
    <el-header height="60px" class="header">
      <div class="header-content">
        <!-- Logo和标题 -->
        <div class="logo-section" @click="goHome">
          <span class="logo-icon">🎓</span>
          <span class="logo-text">毕业季文创众筹平台</span>
        </div>
        
        <!-- 导航菜单 -->
        <el-menu
          mode="horizontal"
          :default-active="activeMenu"
          class="nav-menu"
          router
          @select="handleMenuSelect"
        >
          <el-menu-item index="/">首页</el-menu-item>
          <el-menu-item index="/projects">项目列表</el-menu-item>
        </el-menu>
        
        <!-- 右侧用户区域 -->
        <div class="user-section">
          <!-- 发起项目按钮 -->
          <el-button 
            type="primary" 
            @click="goCreateProject"
            class="create-project-btn"
          >
            <el-icon><CirclePlus /></el-icon>
            <span>发起项目</span>
          </el-button>
          
          <!-- 搜索框 -->
          <el-input
            v-model="searchKeyword"
            placeholder="搜索项目..."
            class="search-input"
            @keyup.enter="handleSearch"
          >
            <template #suffix>
              <el-icon @click="handleSearch" style="cursor: pointer;"><Search /></el-icon>
            </template>
          </el-input>
          
          <!-- 消息中心（仅登录后显示） -->
          <div v-if="userStore.isLoggedIn" class="message-center" @click="goMessages">
            <el-badge :value="unreadCount" :hidden="unreadCount === 0" class="message-badge">
              <el-icon :size="20"><Bell /></el-icon>
            </el-badge>
          </div>
          
          <!-- 未登录状态 -->
          <div v-if="!userStore.isLoggedIn" class="login-buttons">
            <el-button size="small" @click="goLogin">登录</el-button>
            <el-button size="small" type="primary" @click="goRegister">注册</el-button>
          </div>
          
          <!-- 已登录状态 -->
          <el-dropdown v-else @command="handleCommand" class="user-dropdown">
            <span class="user-info">
              <el-avatar :size="36" :src="avatarUrl">
                {{ userStore.userInfo?.realName?.charAt(0) }}
              </el-avatar>
              <span class="username">{{ userStore.userInfo?.realName }}</span>
              <el-icon><CaretBottom /></el-icon>
            </span>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="/user/support">
                  <el-icon><Star /></el-icon>
                  我的支持
                </el-dropdown-item>
                <el-dropdown-item command="/user/orders">
                  <el-icon><Tickets /></el-icon>
                  我的订单
                </el-dropdown-item>
                <el-dropdown-item command="/user/projects">
                  <el-icon><Folder /></el-icon>
                  我的项目
                </el-dropdown-item>
                <el-dropdown-item command="/user/profile" divided>
                  <el-icon><User /></el-icon>
                  个人中心
                </el-dropdown-item>
                <el-dropdown-item command="logout" divided>
                  <el-icon><SwitchButton /></el-icon>
                  退出登录
                </el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </div>
    </el-header>
    
    <!-- 主内容区 -->
    <el-main class="main-content">
      <router-view />
    </el-main>
    
    <!-- 底部信息栏 -->
    <el-footer height="60px" class="footer">
      <div class="footer-content">
        <p>&copy; 2025 毕业季文创众筹平台 | 让创意成为现实</p>
        <p>联系我们：admin@example.com</p>
      </div>
    </el-footer>
  </div>
</template>

<script setup>
import { ref, computed, watch, onMounted, onBeforeUnmount } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useUserStore } from '../stores/user'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getFileURL } from '../config'
import { getUnreadCount } from '../api/message'
import { 
  Search, CaretBottom, Star, Tickets, Folder, CirclePlus, 
  User, SwitchButton, Bell 
} from '@element-plus/icons-vue'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()

const searchKeyword = ref('')
const activeMenu = ref('/')
const unreadCount = ref(0)
let unreadTimer = null

// 计算用户头像URL
const avatarUrl = computed(() => {
  if (userStore.userInfo?.avatar) {
    // 使用统一的文件URL处理
    return getFileURL(userStore.userInfo.avatar)
  }
  return ''
})

// 监听路由变化更新菜单高亮
watch(
  () => route.path,
  (newPath) => {
    if (newPath === '/') {
      activeMenu.value = '/'
    } else if (newPath.startsWith('/projects') || newPath.startsWith('/project/')) {
      activeMenu.value = '/projects'
    } else if (newPath.startsWith('/create-project')) {
      activeMenu.value = '/create-project'
    }
  },
  { immediate: true }
)

// 返回首页
const goHome = () => {
  router.push('/')
}

// 跳转登录
const goLogin = () => {
  router.push('/login')
}

// 跳转注册
const goRegister = () => {
  router.push('/register')
}

// 跳转发起项目
const goCreateProject = () => {
  if (!userStore.isLoggedIn) {
    // 未登录时跳转到登录页
    ElMessage.warning('请先登录后再发起项目')
    router.push('/login')
  } else {
    // 已登录时跳转到发起项目页
    router.push('/create-project')
  }
}

// 处理菜单选择
const handleMenuSelect = (index) => {
  activeMenu.value = index
}

// 跳转消息中心
const goMessages = () => {
  router.push('/messages')
  // 跳转后刷新未读数
  setTimeout(() => {
    loadUnreadCount()
  }, 500)
}

// 加载未读消息数量
async function loadUnreadCount() {
  if (!userStore.isLoggedIn) return
  
  try {
    const res = await getUnreadCount()
    unreadCount.value = res.data || 0
  } catch (error) {
    console.error('获取未读消息数失败:', error)
  }
}

// 页面加载时获取未读消息数，并启动定时更新
onMounted(() => {
  if (userStore.isLoggedIn) {
    loadUnreadCount()
    // 每30秒更新一次未读消息数
    unreadTimer = setInterval(() => {
      if (userStore.isLoggedIn) {
        loadUnreadCount()
      }
    }, 30000)
  }
})

// 组件卸载时清除定时器
onBeforeUnmount(() => {
  if (unreadTimer) {
    clearInterval(unreadTimer)
  }
})

// 搜索功能
const handleSearch = () => {
  if (searchKeyword.value.trim()) {
    router.push({ path: '/projects', query: { keyword: searchKeyword.value } })
  }
}

// 处理下拉菜单命令
const handleCommand = async (command) => {
  if (command === 'logout') {
    try {
      await ElMessageBox.confirm('确定要退出登录吗？', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      })
      
      userStore.logout() // logout() 内部已经处理跳转
      ElMessage.success('已退出登录')
    } catch {
      // 取消退出
    }
  } else {
    router.push(command)
  }
}
</script>

<style scoped>
.front-layout {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
  background-color: #f5f5f5;
}

.header {
  background-color: #fff;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  padding: 0;
  position: sticky;
  top: 0;
  z-index: 1000;
}

.header-content {
  width: 100%;
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 40px;
}

.logo-section {
  display: flex;
  align-items: center;
  gap: 10px;
  cursor: pointer;
  transition: opacity 0.3s;
}

.logo-section:hover {
  opacity: 0.8;
}

.logo-icon {
  font-size: 32px;
}

.logo-text {
  font-size: 20px;
  font-weight: 600;
  color: #409eff;
}

.nav-menu {
  flex: 1;
  margin: 0 40px;
  border-bottom: none;
}

.nav-menu .el-menu-item {
  font-size: 15px;
  font-weight: 500;
}

.user-section {
  display: flex;
  align-items: center;
  gap: 15px;
}

.message-center {
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  padding: 8px;
  border-radius: 4px;
  transition: all 0.3s;
}

.message-center:hover {
  background-color: #f5f7fa;
}

.message-badge {
  display: flex;
  align-items: center;
  justify-content: center;
}

.message-badge :deep(.el-badge__content) {
  border: none;
}

.create-project-btn {
  font-size: 14px;
}

.create-project-btn .el-icon {
  margin-right: 4px;
}

.search-input {
  width: 240px;
}

.login-buttons {
  display: flex;
  gap: 10px;
}

.user-dropdown {
  cursor: pointer;
}

.user-info {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 5px 10px;
  border-radius: 20px;
  transition: background-color 0.3s;
}

.user-info:hover {
  background-color: #f5f7fa;
}

.username {
  font-size: 14px;
  font-weight: 500;
  color: #303133;
}

.main-content {
  flex: 1;
  padding: 20px 40px;
  width: 100%;
}

.footer {
  background-color: #fff;
  border-top: 1px solid #e4e7ed;
  display: flex;
  align-items: center;
  justify-content: center;
}

.footer-content {
  text-align: center;
}

.footer-content p {
  margin: 5px 0;
  font-size: 13px;
  color: #909399;
}

/* 响应式布局 */
@media (max-width: 1200px) {
  .search-input {
    width: 180px;
  }
  
  .username {
    display: none;
  }
}

@media (max-width: 768px) {
  .logo-text {
    font-size: 16px;
  }
  
  .nav-menu {
    margin: 0 20px;
  }
  
  .search-input {
    width: 140px;
  }
  
  .create-project-btn span {
    display: none;
  }
  
  .create-project-btn .el-icon {
    margin-right: 0;
  }
}
</style>

