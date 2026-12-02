<template>
  <div class="my-projects-page">
    <el-row :gutter="20" class="stats-row">
      <el-col :span="6"><el-card><el-statistic title="总项目数" :value="stats.total" /></el-card></el-col>
      <el-col :span="6"><el-card><el-statistic title="众筹中" :value="stats.crowdfunding" /></el-card></el-col>
      <el-col :span="6"><el-card><el-statistic title="众筹成功" :value="stats.success" /></el-card></el-col>
      <el-col :span="6"><el-card><el-statistic title="待审核" :value="stats.pending" /></el-card></el-col>
    </el-row>
    
    <el-card>
      <template #header>
        <div class="card-header">
          <span>我的项目</span>
          <el-radio-group v-model="statusFilter" size="small" @change="loadProjects">
            <el-radio-button label="">全部</el-radio-button>
            <el-radio-button label="pending">待审核</el-radio-button>
            <el-radio-button label="crowdfunding">众筹中</el-radio-button>
            <el-radio-button label="success">众筹成功</el-radio-button>
          </el-radio-group>
        </div>
      </template>
      
      <el-table :data="projectList" v-loading="loading">
        <el-table-column prop="title" label="项目名称" min-width="200" />
        <el-table-column prop="status" label="状态" width="120" align="center">
          <template #default="scope">
            <el-tag :type="getStatusType(scope.row.status)">{{ getStatusText(scope.row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="众筹进度" width="250">
          <template #default="scope">
            <el-progress :percentage="Math.min(calculateProgress(scope.row), 100)" :status="calculateProgress(scope.row) >= 100 ? 'success' : undefined" />
            <div class="progress-text">
              <span>¥{{ scope.row.currentAmount }} / ¥{{ scope.row.targetAmount }}</span>
              <span v-if="calculateProgress(scope.row) > 100" class="excess-tag">({{ calculateProgress(scope.row) }}%)</span>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="currentSupporters" label="支持人数" width="120" align="center">
          <template #default="scope">{{ scope.row.currentSupporters }} / {{ scope.row.minSupporters }}</template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="180" align="center">
          <template #default="scope">{{ formatDateTime(scope.row.createTime) }}</template>
        </el-table-column>
        <el-table-column label="操作" min-width="300" fixed="right">
          <template #default="scope">
            <el-button type="primary" size="small" @click="viewDetail(scope.row.id)">查看详情</el-button>
            <el-button v-if="canMarkSuccess(scope.row)" type="success" size="small" @click="markSuccess(scope.row)">标记成功</el-button>
            <el-button v-if="scope.row.status === 'success' || scope.row.status === 'producing'" type="success" size="small" @click="updateProgress(scope.row.id)">更新进度</el-button>
            <el-button v-if="scope.row.status === 'pending'" type="danger" size="small" @click="deleteProject(scope.row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
      
      <div class="pagination" v-if="projectList.length > 0">
        <el-pagination v-model:current-page="pagination.page" v-model:page-size="pagination.size" :page-sizes="[10, 20, 50]" :total="pagination.total" layout="total, sizes, prev, pager, next" @size-change="loadProjects" @current-change="loadProjects" />
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '../../stores/user'
import { getMyProjects, deleteProject as deleteProjectApi, markProjectSuccess } from '../../api/project'
import { ElMessage, ElMessageBox } from 'element-plus'
import { formatDateTime } from '../../utils/date'

const router = useRouter()
const loading = ref(false)
const projectList = ref([])
const statusFilter = ref('')

const stats = reactive({ total: 0, pending: 0, crowdfunding: 0, success: 0 })
const pagination = reactive({ page: 1, size: 10, total: 0 })

onMounted(() => { loadProjects() })

async function loadProjects() {
  loading.value = true
  try {
    const res = await getMyProjects({ page: pagination.page, size: pagination.size, status: statusFilter.value })
    projectList.value = res.data.list || []
    pagination.total = res.data.total || 0
    calculateStats()
  } catch (error) {
    console.error('加载失败:', error)
    ElMessage.error('加载失败')
  } finally {
    loading.value = false
  }
}

function calculateStats() {
  stats.total = projectList.value.length
  stats.pending = projectList.value.filter(p => p.status === 'pending').length
  stats.crowdfunding = projectList.value.filter(p => p.status === 'crowdfunding').length
  stats.success = projectList.value.filter(p => p.status === 'success').length
}

function calculateProgress(project) {
  if (!project.targetAmount) return 0
  // 支持超过100%的显示
  return Math.round((project.currentAmount / project.targetAmount) * 100)
}

function viewDetail(id) { 
  const userStore = useUserStore()
  if (userStore.userInfo?.role === 'admin') {
    // 管理员后台保持当前页跳转
    router.push(`/admin/project/${id}`)
  } else {
    // 前台用户新标签页打开
    const route = router.resolve(`/project/${id}`)
    window.open(route.href, '_blank')
  }
}
function updateProgress(id) { 
  const userStore = useUserStore()
  if (userStore.userInfo?.role === 'admin') {
    router.push(`/admin/update-progress/${id}`)
  } else {
    router.push(`/creator/update-progress/${id}`)
  }
}

// 判断是否可以手动标记成功
function canMarkSuccess(project) {
  if (!project.targetAmount) return false
  const progress = Math.round((project.currentAmount / project.targetAmount) * 100)
  return project.status === 'crowdfunding' && progress >= 100
}

async function markSuccess(project) {
  try {
    await ElMessageBox.confirm('确认将项目提前标记为众筹成功？此操作不可撤销。', '确认操作', { 
      confirmButtonText: '确认', 
      cancelButtonText: '取消', 
      type: 'warning' 
    })
    await markProjectSuccess(project.id)
    ElMessage.success('项目已标记为众筹成功！')
    loadProjects()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('操作失败:', error)
      ElMessage.error('操作失败: ' + (error.message || '系统异常'))
    }
  }
}

async function deleteProject(project) {
  try {
    await ElMessageBox.confirm(`确定删除项目"${project.title}"吗？`, '确认删除', { type: 'warning' })
    await deleteProjectApi(project.id)
    ElMessage.success('删除成功')
    loadProjects()
  } catch (error) {
    if (error !== 'cancel') console.error('删除失败:', error)
  }
}

function getStatusType(status) {
  const map = { 
    'pending': 'info', 
    'crowdfunding': 'primary', 
    'success': 'success', 
    'failed': 'danger',
    'producing': 'warning',
    'shipped': 'success'
  }
  return map[status] || 'info'
}

function getStatusText(status) {
  const map = { 
    'pending': '待审核', 
    'crowdfunding': '众筹中', 
    'success': '众筹成功', 
    'failed': '众筹失败',
    'producing': '生产中',
    'shipped': '已发货'
  }
  return map[status] || status
}
</script>

<style scoped>
.my-projects-page { max-width: 1400px; margin: 0 auto; }
.stats-row { margin-bottom: 20px; }
.card-header { display: flex; justify-content: space-between; align-items: center; }
.progress-text { font-size: 12px; color: #606266; margin-top: 5px; display: block; }
.excess-tag { color: #67c23a; font-weight: bold; margin-left: 5px; }
.pagination { display: flex; justify-content: center; margin-top: 20px; }
</style>
