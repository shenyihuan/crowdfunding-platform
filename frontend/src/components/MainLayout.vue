<template>
  <div class="main-layout">
    <el-container>
      <!-- 顶部导航栏 -->
      <el-header height="60px" class="header">
        <div class="header-left">
          <h1>🎓 毕业季文创众筹平台 - 管理后台</h1>
        </div>
        <div class="header-right">
          <el-dropdown @command="handleCommand">
            <span class="user-info">
              <el-avatar :size="36" :src="avatarUrl">{{ userStore.userInfo?.realName?.charAt(0) }}</el-avatar>
              <span class="username">{{ userStore.userInfo?.realName }}</span>
              <el-tag :type="getRoleType(userStore.userInfo?.role)" size="small" class="role-tag">
                {{ getRoleText(userStore.userInfo?.role) }}
              </el-tag>
              <el-icon><CaretBottom /></el-icon>
            </span>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="home">
                  <el-icon><HomeFilled /></el-icon>
                  前台首页
                </el-dropdown-item>
                <el-dropdown-item command="profile">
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
      </el-header>
      
      <el-container class="main-container">
        <!-- 侧边栏 -->
        <el-aside width="220px" class="aside">
          <el-menu
            :default-active="activeMenu"
            class="side-menu"
            router
            @select="handleMenuSelect"
          >
            <!-- 管理员专属菜单 -->
            <el-menu-item index="/admin/dashboard">
              <el-icon><DataLine /></el-icon>
              <span>数据统计</span>
            </el-menu-item>
            
            <el-menu-item index="/admin/audit">
              <el-icon><Document /></el-icon>
              <span>项目审核</span>
            </el-menu-item>
            
            <el-menu-item index="/admin/users">
              <el-icon><User /></el-icon>
              <span>用户管理</span>
            </el-menu-item>
            
            <el-divider />
            
            <!-- 通用菜单 -->
            <el-menu-item index="/admin/project-list">
              <el-icon><Tickets /></el-icon>
              <span>项目列表</span>
            </el-menu-item>
            
            <el-menu-item index="/admin/my-support">
              <el-icon><Star /></el-icon>
              <span>我的支持</span>
            </el-menu-item>
            
            <el-menu-item index="/admin/orders">
              <el-icon><ShoppingBag /></el-icon>
              <span>我的订单</span>
            </el-menu-item>
            
            <el-divider />
            
            <!-- 发起人菜单 -->
            <el-menu-item index="/admin/create-project">
              <el-icon><CirclePlus /></el-icon>
              <span>发起项目</span>
            </el-menu-item>
            
            <el-menu-item index="/admin/my-projects">
              <el-icon><Folder /></el-icon>
              <span>我的项目</span>
            </el-menu-item>
            
            <el-divider />
            
            <!-- 消息和个人中心 -->
            <el-menu-item index="/admin/messages">
              <template v-if="unreadCount > 0">
                <el-badge :value="unreadCount" class="badge-item">
                  <el-icon><Bell /></el-icon>
                </el-badge>
              </template>
              <template v-else>
                <el-icon><Bell /></el-icon>
              </template>
              <span>消息中心</span>
            </el-menu-item>
            
            <el-menu-item index="/admin/profile">
              <el-icon><User /></el-icon>
              <span>个人中心</span>
            </el-menu-item>
          </el-menu>
        </el-aside>
        
        <!-- 主内容区 -->
        <el-main class="main-content">
          <router-view v-slot="{ Component }">
            <transition name="fade" mode="out-in">
              <component :is="Component" />
            </transition>
          </router-view>
        </el-main>
      </el-container>
    </el-container>
  </div>
</template>

<script setup>
import { ref, computed, watch, onMounted, onBeforeUnmount } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useUserStore } from '../stores/user'
import { getUnreadCount } from '../api/message'
import { ElMessage } from 'element-plus'
import { getFileURL } from '../config'
import { 
  Tickets, Star, CirclePlus, Folder, Bell, User, 
  DataLine, Document, HomeFilled, SwitchButton, CaretBottom,
  ShoppingBag 
} from '@element-plus/icons-vue'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()

const unreadCount = ref(0)
let unreadTimer = null

// 当前激活的菜单
const activeMenu = computed(() => {
  return route.path
})

// 是否是管理员
const isAdmin = computed(() => {
  return userStore.userInfo?.role === 'admin'
})

// 计算用户头像URL
const avatarUrl = computed(() => {
  if (userStore.userInfo?.avatar) {
    // 使用统一的文件URL处理
    return getFileURL(userStore.userInfo.avatar)
  }
  return ''
})

// 加载未读消息数量
async function loadUnreadCount() {
  try {
    const res = await getUnreadCount()
    unreadCount.value = res.data || 0
  } catch (error) {
    console.error('获取未读消息数失败:', error)
  }
}

// 页面加载时获取未读消息数，并启动定时更新
onMounted(() => {
  loadUnreadCount()
  // 每30秒更新一次未读消息数
  unreadTimer = setInterval(() => {
    loadUnreadCount()
  }, 30000)
})

// 组件卸载时清除定时器
onBeforeUnmount(() => {
  if (unreadTimer) {
    clearInterval(unreadTimer)
  }
})

// 处理菜单选择
function handleMenuSelect(index) {
  // 菜单已经通过router属性自动跳转
  // 如果进入消息中心，刷新未读数
  if (index === '/admin/messages') {
    setTimeout(() => {
      loadUnreadCount()
    }, 500)
  }
}

// 处理下拉菜单命令
function handleCommand(command) {
  switch (command) {
    case 'home':
      router.push('/')  // 跳转到前台首页
      break
    case 'profile':
      router.push('/admin/profile')  // 修复路径
      break
    case 'logout':
      userStore.logout()
      ElMessage.success('已退出登录')
      break
  }
}

// 工具函数
function getRoleType(role) {
  const typeMap = {
    'admin': 'danger',
    'department': 'warning',
    'student': 'primary'
  }
  return typeMap[role] || 'info'
}

function getRoleText(role) {
  const textMap = {
    'admin': '管理员',
    'department': '院系代表',
    'student': '学生'
  }
  return textMap[role] || role
}
</script>

<style scoped>
.main-layout {
  height: 100vh;
  width: 100vw;
  overflow: hidden;
}

.el-container {
  height: 100%;
}

.header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: #fff;
  padding: 0 30px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  z-index: 1000;
}

.header-left h1 {
  margin: 0;
  font-size: 20px;
  font-weight: 600;
}

.header-right {
  display: flex;
  align-items: center;
  gap: 20px;
}

.user-info {
  display: flex;
  align-items: center;
  gap: 10px;
  cursor: pointer;
  padding: 8px 16px;
  border-radius: 20px;
  transition: all 0.3s;
}

.user-info:hover {
  background: rgba(255, 255, 255, 0.1);
}

.username {
  font-size: 15px;
  font-weight: 500;
  color: #fff;
  text-shadow: 0 1px 2px rgba(0, 0, 0, 0.2);
}

.role-tag {
  margin-left: 4px;
}

.main-container {
  height: calc(100vh - 60px);
  overflow: hidden;
}

.aside {
  background: #fff;
  border-right: 1px solid #e4e7ed;
  overflow-y: auto;
}

.side-menu {
  border-right: none;
  height: 100%;
}

.side-menu .el-menu-item {
  height: 50px;
  line-height: 50px;
  font-size: 14px;
}

.side-menu .el-menu-item:hover {
  background: #f5f7fa;
}

.side-menu .el-menu-item.is-active {
  background: #ecf5ff;
  color: #409eff;
  font-weight: 600;
}

.side-menu .el-divider {
  margin: 10px 0;
}

.badge-item {
  margin-right: 8px;
}

.main-content {
  background: #f5f7fa;
  padding: 20px;
  overflow-y: auto;
  height: calc(100vh - 60px);
}

/* 过渡动画 */
.fade-enter-active,
.fade-leave-active {
  transition: opacity 0.2s ease;
}

.fade-enter-from,
.fade-leave-to {
  opacity: 0;
}

/* 滚动条样式 */
.aside::-webkit-scrollbar,
.main-content::-webkit-scrollbar {
  width: 6px;
}

.aside::-webkit-scrollbar-thumb,
.main-content::-webkit-scrollbar-thumb {
  background: #dcdfe6;
  border-radius: 3px;
}

.aside::-webkit-scrollbar-thumb:hover,
.main-content::-webkit-scrollbar-thumb:hover {
  background: #c0c4cc;
}
</style>
