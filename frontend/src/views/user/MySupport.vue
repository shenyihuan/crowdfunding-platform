<template>
  <div class="my-support-page">
    <el-row :gutter="20" class="stats-row">
      <el-col :span="6"><el-card><el-statistic title="支持项目数" :value="stats.total"><template #suffix>个</template></el-statistic></el-card></el-col>
      <el-col :span="6"><el-card><el-statistic title="累计支付" :value="stats.totalAmount"><template #prefix>¥</template></el-statistic></el-card></el-col>
      <el-col :span="6"><el-card><el-statistic title="成功项目" :value="stats.success"><template #suffix>个</template></el-statistic></el-card></el-col>
      <el-col :span="6"><el-card><el-statistic title="进行中" :value="stats.ongoing"><template #suffix>个</template></el-statistic></el-card></el-col>
    </el-row>
    
    <el-card>
      <template #header>
        <div class="card-header">
          <span>我的支持记录</span>
          <el-radio-group v-model="statusFilter" size="small" @change="loadSupports">
            <el-radio-button label="">全部</el-radio-button>
            <el-radio-button label="crowdfunding">众筹中</el-radio-button>
            <el-radio-button label="success">众筹成功</el-radio-button>
          </el-radio-group>
        </div>
      </template>
      
      <el-table :data="supportList" v-loading="loading">
        <el-table-column prop="projectTitle" label="项目名称" min-width="200" />
        <el-table-column prop="supportCount" label="支持次数" width="100" align="center">
          <template #default="scope">{{ scope.row.supportCount }}次</template>
        </el-table-column>
        <el-table-column prop="quantity" label="总数量" width="100" align="center">
          <template #default="scope">{{ scope.row.quantity }}件</template>
        </el-table-column>
        <el-table-column prop="amount" label="累计金额" width="120" align="center">
          <template #default="scope">¥{{ scope.row.amount.toFixed(2) }}</template>
        </el-table-column>
        <el-table-column prop="projectStatus" label="项目状态" width="140" align="center">
          <template #default="scope">
            <el-tag :type="getStatusType(scope.row.projectStatus)" size="default">
              {{ getStatusText(scope.row.projectStatus) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="supportTime" label="最后支持" width="180" align="center">
          <template #default="scope">{{ formatDateTime(scope.row.supportTime) }}</template>
        </el-table-column>
        <el-table-column label="操作" width="150" align="center">
          <template #default="scope">
            <el-button type="primary" size="small" @click="viewDetail(scope.row.projectId)">查看详情</el-button>
          </template>
        </el-table-column>
      </el-table>
      
      <div class="pagination" v-if="supportList.length > 0">
        <el-pagination v-model:current-page="pagination.page" v-model:page-size="pagination.size" :page-sizes="[10, 20, 50]" :total="pagination.total" layout="total, sizes, prev, pager, next" @size-change="loadSupports" @current-change="loadSupports" />
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '../../stores/user'
import { getMySupportList } from '../../api/support'
import { ElMessage } from 'element-plus'
import { formatDateTime } from '../../utils/date'

const router = useRouter()
const loading = ref(false)
const supportList = ref([])
const statusFilter = ref('')

const stats = reactive({ total: 0, totalAmount: 0, success: 0, ongoing: 0 })
const pagination = reactive({ page: 1, size: 10, total: 0 })

onMounted(() => { loadSupports() })

async function loadSupports() {
  loading.value = true
  try {
    const res = await getMySupportList({ page: pagination.page, size: pagination.size, projectStatus: statusFilter.value })
    const rawList = res.data.list || []
    
    // 合并同项目的支持记录
    const mergedMap = {}
    rawList.forEach(item => {
      if (mergedMap[item.projectId]) {
        // 累加数量和金额
        mergedMap[item.projectId].quantity += item.quantity
        mergedMap[item.projectId].amount += item.amount
        mergedMap[item.projectId].supportCount += 1
        // 保留最新的支持时间
        if (new Date(item.supportTime) > new Date(mergedMap[item.projectId].supportTime)) {
          mergedMap[item.projectId].supportTime = item.supportTime
        }
      } else {
        mergedMap[item.projectId] = {
          ...item,
          supportCount: 1
        }
      }
    })
    
    supportList.value = Object.values(mergedMap)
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
  stats.total = supportList.value.length
  stats.totalAmount = supportList.value.reduce((sum, item) => sum + item.amount, 0)
  stats.success = supportList.value.filter(s => s.projectStatus === 'success').length
  stats.ongoing = supportList.value.filter(s => s.projectStatus === 'crowdfunding').length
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
.my-support-page { max-width: 1400px; margin: 0 auto; }
.stats-row { margin-bottom: 20px; }
.card-header { display: flex; justify-content: space-between; align-items: center; }
.pagination { display: flex; justify-content: center; margin-top: 20px; }
</style>
