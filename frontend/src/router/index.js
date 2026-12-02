import { createRouter, createWebHistory } from 'vue-router'
import { useUserStore } from '../stores/user'
import { ElMessage } from 'element-plus'
import FrontLayout from '../components/FrontLayout.vue'
import MainLayout from '../components/MainLayout.vue'

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes: [
    // 独立页面
    {
      path: '/login',
      name: 'Login',
      component: () => import('../views/Login.vue'),
      meta: { title: '登录' }
    },
    {
      path: '/register',
      name: 'Register',
      component: () => import('../views/Register.vue'),
      meta: { title: '注册' }
    },
    
    // 前台布局路由（普通用户）
    {
      path: '/',
      component: FrontLayout,
      meta: { layout: 'front' },
      children: [
        {
          path: '',
          name: 'Home',
          component: () => import('../views/user/Home.vue'),
          meta: { title: '首页' }
        },
        {
          path: 'projects',
          name: 'ProjectList',
          component: () => import('../views/user/ProjectList.vue'),
          meta: { title: '项目列表' }
        },
        {
          path: 'project/:id',
          name: 'ProjectDetail',
          component: () => import('../views/user/ProjectDetail.vue'),
          meta: { title: '项目详情' }
        },
        {
          path: 'create-project',
          name: 'CreateProject',
          component: () => import('../views/creator/CreateProject.vue'),
          meta: { title: '发起项目', requiresAuth: true }
        },
        {
          path: 'user/profile',
          name: 'UserProfile',
          component: () => import('../views/user/Profile.vue'),
          meta: { title: '个人中心', requiresAuth: true }
        },
        {
          path: 'user/support',
          name: 'UserSupport',
          component: () => import('../views/user/MySupport.vue'),
          meta: { title: '我的支持', requiresAuth: true }
        },
        {
          path: 'user/orders',
          name: 'UserOrders',
          component: () => import('../views/user/MyOrders.vue'),
          meta: { title: '我的订单', requiresAuth: true }
        },
        {
          path: 'user/projects',
          name: 'UserProjects',
          component: () => import('../views/creator/MyProjects.vue'),
          meta: { title: '我的项目', requiresAuth: true }
        },
        {
          path: 'user/settings',
          name: 'UserSettings',
          component: () => import('../views/user/Settings.vue'),
          meta: { title: '账户设置', requiresAuth: true }
        },
        {
          path: 'messages',
          name: 'Messages',
          component: () => import('../views/user/Messages.vue'),
          meta: { title: '消息中心', requiresAuth: true }
        },
        {
          path: 'creator/update-progress/:id',
          name: 'UpdateProgress',
          component: () => import('../views/creator/UpdateProgress.vue'),
          meta: { title: '更新进度', requiresAuth: true }
        }
      ]
    },
    
    // 后台布局路由（管理员专用 - 使用之前的路径）
    {
      path: '/admin',
      component: MainLayout,
      meta: { requiresAuth: true, requiresAdmin: true, layout: 'admin' },
      children: [
        // 管理员首页
        {
          path: '',
          redirect: '/admin/dashboard'
        },
        {
          path: 'dashboard',
          name: 'AdminDashboard',
          component: () => import('../views/admin/Dashboard.vue'),
          meta: { title: '数据统计', requiresAdmin: true }
        },
        {
          path: 'users',
          name: 'AdminUsers',
          component: () => import('../views/admin/UserManagement.vue'),
          meta: { title: '用户管理', requiresAdmin: true }
        },
        {
          path: 'audit',
          name: 'AdminAudit',
          component: () => import('../views/admin/ProjectAudit.vue'),
          meta: { title: '项目审核', requiresAdmin: true }
        },
        // 管理员也能访问的通用页面（使用后台布局）
        {
          path: 'home',
          name: 'AdminHome',
          component: () => import('../views/user/Home.vue'),
          meta: { title: '首页', requiresAdmin: true }
        },
        {
          path: 'project-list',
          name: 'AdminProjectList',
          component: () => import('../views/user/ProjectList.vue'),
          meta: { title: '项目列表', requiresAdmin: true }
        },
        {
          path: 'project/:id',
          name: 'AdminProjectDetail',
          component: () => import('../views/user/ProjectDetail.vue'),
          meta: { title: '项目详情', requiresAdmin: true }
        },
        {
          path: 'my-support',
          name: 'AdminMySupport',
          component: () => import('../views/user/MySupport.vue'),
          meta: { title: '我的支持', requiresAdmin: true }
        },
        {
          path: 'orders',
          name: 'AdminOrders',
          component: () => import('../views/user/MyOrders.vue'),
          meta: { title: '我的订单', requiresAdmin: true }
        },
        {
          path: 'create-project',
          name: 'AdminCreateProject',
          component: () => import('../views/creator/CreateProject.vue'),
          meta: { title: '发起项目', requiresAdmin: true }
        },
        {
          path: 'my-projects',
          name: 'AdminMyProjects',
          component: () => import('../views/creator/MyProjects.vue'),
          meta: { title: '我的项目', requiresAdmin: true }
        },
        {
          path: 'messages',
          name: 'AdminMessages',
          component: () => import('../views/user/Messages.vue'),
          meta: { title: '消息中心', requiresAdmin: true }
        },
        {
          path: 'profile',
          name: 'AdminProfile',
          component: () => import('../views/user/Profile.vue'),
          meta: { title: '个人中心', requiresAdmin: true }
        },
        {
          path: 'update-progress/:id',
          name: 'AdminUpdateProgress',
          component: () => import('../views/creator/UpdateProgress.vue'),
          meta: { title: '更新进度', requiresAdmin: true }
        }
      ]
    },
    
    // 404页面
    {
      path: '/:pathMatch(.*)*',
      name: 'NotFound',
      component: () => import('../views/NotFound.vue'),
      meta: { title: '页面不存在' }
    }
  ]
})

// 路由守卫
router.beforeEach((to, from, next) => {
  // 设置页面标题
  document.title = `${to.meta.title || '毕业季文创众筹平台'} - 毕业季文创众筹平台`

  const userStore = useUserStore()
  const isAdmin = userStore.userInfo?.role === 'admin'

  // 需要登录的页面
  if (to.meta.requiresAuth) {
    if (!userStore.isLoggedIn) {
      // 保存当前路径用于登录后跳转
      next({ name: 'Login', query: { redirect: to.fullPath } })
      return
    }
  }

  // 需要管理员权限的页面
  if (to.meta.requiresAdmin) {
    if (!isAdmin) {
      ElMessage.error('无权限访问')
      next({ name: 'Home' })
      return
    }
  }

  // 管理员访问前台路由时，自动重定向到对应的后台路由
  if (isAdmin && to.meta.layout === 'front' && to.name !== 'Home') {
    const adminRouteMap = {
      'ProjectList': '/admin/project-list',
      'ProjectDetail': `/admin/project/${to.params.id}`,
      'CreateProject': '/admin/create-project',
      'UserProfile': '/admin/profile',
      'UserSupport': '/admin/my-support',
      'UserOrders': '/admin/orders',
      'UserProjects': '/admin/my-projects',
      'UserSettings': '/admin/profile',
      'Messages': '/admin/messages',
      'UpdateProgress': `/admin/update-progress/${to.params.id}`
    }
    
    const adminRoute = adminRouteMap[to.name]
    if (adminRoute) {
      next(adminRoute)
      return
    }
  }

  // 已登录用户访问登录/注册页面，跳转到首页
  if (userStore.isLoggedIn && (to.name === 'Login' || to.name === 'Register')) {
    if (isAdmin) {
      next({ path: '/admin/dashboard' })
    } else {
      next({ name: 'Home' })
    }
    return
  }

  next()
})

export default router
