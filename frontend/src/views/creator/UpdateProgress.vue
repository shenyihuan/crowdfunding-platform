<template>
  <div class="update-progress-page">
    <el-page-header @back="goBack" content="更新项目进度" />
    
    <el-card style="margin-top: 20px;" v-loading="loading">
      <template #header>
        <div class="card-header">
          <span>{{ project.title }}</span>
          <el-tag :type="getStatusType(project.status)">{{ getStatusText(project.status) }}</el-tag>
        </div>
      </template>
      
      <!-- 进度时间轴 -->
      <el-timeline>
        <el-timeline-item
          v-for="(progress, index) in progressList"
          :key="index"
          :timestamp="formatDateTime(progress.createTime)"
          placement="top"
          :type="getProgressType(progress.stage)"
          :icon="getProgressIcon(progress.stage)"
        >
          <el-card>
            <h4>{{ getStageText(progress.stage) }}</h4>
            <p>{{ progress.description }}</p>
            <p v-if="progress.logisticsNo" class="logistics">物流单号：{{ progress.logisticsNo }}</p>
            <p v-if="progress.estimatedTime" class="estimated-time">
              预计时间：{{ formatDateTime(progress.estimatedTime) }}
            </p>
          </el-card>
        </el-timeline-item>
      </el-timeline>
      
      <!-- 添加进度按钮 -->
      <div class="progress-actions" v-if="project.status === 'success' || project.status === 'producing'">
        <el-button
          v-if="!hasDesignConfirm"
          type="primary"
          @click="showProgressDialog('design_confirm')"
        >
          <el-icon><Check /></el-icon>
          确认设计稿
        </el-button>
        <el-button
          v-if="hasDesignConfirm && !hasProducing"
          type="success"
          @click="showProgressDialog('producing')"
        >
          <el-icon><Tools /></el-icon>
          更新生产进度
        </el-button>
        <el-button
          v-if="hasDesignConfirm && hasProducing"
          type="warning"
          @click="showShippingDialog"
        >
          <el-icon><Van /></el-icon>
          订单发货管理
        </el-button>
      </div>
    </el-card>
    
    <!-- 订单发货管理对话框 -->
    <el-dialog
      v-model="shippingDialogVisible"
      title="订单发货管理"
      width="900px"
    >
      <el-table :data="orderList" v-loading="orderLoading" stripe>
        <el-table-column prop="orderNo" label="订单号" width="180" show-overflow-tooltip />
        <el-table-column prop="userName" label="收货人" width="100" />
        <el-table-column prop="userPhone" label="联系电话" width="120" />
        <el-table-column prop="quantity" label="数量" width="80" align="center">
          <template #default="scope">{{ scope.row.quantity }}件</template>
        </el-table-column>
        <el-table-column label="物流状态" width="100" align="center">
          <template #default="scope">
            <el-tag :type="scope.row.logisticsStatus === 'shipped' ? 'success' : 'info'">
              {{ scope.row.logisticsStatus === 'shipped' ? '已发货' : '待发货' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="180" align="center">
          <template #default="scope">
            <el-button 
              v-if="scope.row.logisticsStatus !== 'shipped'"
              type="primary" 
              size="small" 
              @click="openLogisticsForm(scope.row)"
            >
              填写物流
            </el-button>
            <el-button 
              v-else
              type="success" 
              size="small" 
              @click="viewLogistics(scope.row)"
            >
              查看物流
            </el-button>
          </template>
        </el-table-column>
      </el-table>
      
      <template #footer>
        <el-button @click="shippingDialogVisible = false">关闭</el-button>
      </template>
    </el-dialog>
    
    <!-- 填写物流信息对话框 -->
    <el-dialog
      v-model="logisticsFormVisible"
      title="填写物流信息"
      width="500px"
    >
      <el-form :model="logisticsForm" :rules="logisticsRules" ref="logisticsFormRef" label-width="100px">
        <el-form-item label="订单号">
          <el-input v-model="currentOrder.orderNo" disabled />
        </el-form-item>
        <el-form-item label="收货人">
          <el-input v-model="currentOrder.userName" disabled />
        </el-form-item>
        <el-form-item label="物流公司" prop="logisticsCompany">
          <el-select v-model="logisticsForm.logisticsCompany" placeholder="请选择物流公司" style="width: 100%;">
            <el-option label="顺丰速运" value="顺丰速运" />
            <el-option label="中通快递" value="中通快递" />
            <el-option label="圆通速递" value="圆通速递" />
            <el-option label="申通快递" value="申通快递" />
            <el-option label="韵达快递" value="韵达快递" />
            <el-option label="京东物流" value="京东物流" />
            <el-option label="邮政EMS" value="邮政EMS" />
          </el-select>
        </el-form-item>
        <el-form-item label="物流单号" prop="logisticsNo">
          <el-input v-model="logisticsForm.logisticsNo" placeholder="请输入物流单号" />
        </el-form-item>
      </el-form>
      
      <template #footer>
        <el-button @click="logisticsFormVisible = false">取消</el-button>
        <el-button type="primary" @click="submitLogistics" :loading="logisticsSubmitLoading">确定</el-button>
      </template>
    </el-dialog>
    
    <!-- 进度添加对话框 -->
    <el-dialog
      v-model="dialogVisible"
      :title="getDialogTitle()"
      width="600px"
    >
      <el-form :model="progressForm" :rules="formRules" ref="progressFormRef" label-width="120px">
        <el-form-item label="进度描述" prop="description">
          <el-input
            v-model="progressForm.description"
            type="textarea"
            :rows="4"
            placeholder="请详细描述当前进度"
            maxlength="500"
            show-word-limit
          />
        </el-form-item>
        
        <el-form-item label="预计时间" prop="estimatedTime" v-if="progressForm.stage !== 'producing'">
          <el-date-picker
            v-model="progressForm.estimatedTime"
            type="datetime"
            placeholder="选择预计完成/到达时间"
            style="width: 100%;"
          />
        </el-form-item>
        
        <el-form-item label="物流单号" prop="logisticsNo" v-if="progressForm.stage === 'shipping'">
          <el-input
            v-model="progressForm.logisticsNo"
            placeholder="不填写将自动生成"
          />
        </el-form-item>
      </el-form>
      
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit" :loading="submitLoading">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useUserStore } from '../../stores/user'
import { getProjectDetail } from '../../api/project'
import { getProjectProgress, createProgress } from '../../api/progress'
import { getProjectOrders } from '../../api/order'
import { updateOrderLogistics } from '../../api/order'
import { ElMessage, ElMessageBox } from 'element-plus'
import { formatDateTime } from '../../utils/date'

const route = useRoute()
const router = useRouter()

const loading = ref(false)
const submitLoading = ref(false)
const dialogVisible = ref(false)
const project = ref({})
const progressList = ref([])

// 订单发货相关
const shippingDialogVisible = ref(false)
const logisticsFormVisible = ref(false)
const orderLoading = ref(false)
const logisticsSubmitLoading = ref(false)
const orderList = ref([])
const currentOrder = ref({})

const progressFormRef = ref(null)
const progressForm = reactive({
  projectId: null,
  stage: '',
  description: '',
  logisticsNo: '',
  estimatedTime: null
})

const logisticsFormRef = ref(null)
const logisticsForm = reactive({
  logisticsCompany: '',
  logisticsNo: ''
})

const logisticsRules = {
  logisticsCompany: [
    { required: true, message: '请选择物流公司', trigger: 'change' }
  ],
  logisticsNo: [
    { required: true, message: '请输入物流单号', trigger: 'blur' }
  ]
}

const formRules = {
  description: [
    { required: true, message: '请填写进度描述', trigger: 'blur' }
  ],
  estimatedTime: [
    { required: true, message: '请选择预计时间', trigger: 'change' }
  ]
}

const hasDesignConfirm = computed(() => {
  return progressList.value.some(p => p.stage === 'design_confirm')
})

const hasProducing = computed(() => {
  return progressList.value.some(p => p.stage === 'producing')
})

onMounted(() => {
  loadProjectDetail()
  loadProgress()
})

async function loadProjectDetail() {
  loading.value = true
  try {
    const res = await getProjectDetail(route.params.id)
    project.value = res.data
    progressForm.projectId = res.data.id
  } catch (error) {
    console.error('加载失败:', error)
    ElMessage.error('加载项目详情失败')
  } finally {
    loading.value = false
  }
}

async function loadProgress() {
  try {
    const res = await getProjectProgress(route.params.id)
    progressList.value = res.data || []
  } catch (error) {
    console.error('加载进度失败:', error)
  }
}

function showProgressDialog(stage) {
  progressForm.stage = stage
  progressForm.description = ''
  progressForm.logisticsNo = ''
  progressForm.estimatedTime = null
  dialogVisible.value = true
}

async function showShippingDialog() {
  shippingDialogVisible.value = true
  await loadOrders()
}

async function loadOrders() {
  orderLoading.value = true
  try {
    const res = await getProjectOrders(route.params.id, { page: 1, size: 100 })
    orderList.value = res.data.list || []
  } catch (error) {
    console.error('加载订单失败:', error)
    ElMessage.error('加载订单失败')
  } finally {
    orderLoading.value = false
  }
}

function openLogisticsForm(order) {
  currentOrder.value = order
  logisticsForm.logisticsCompany = ''
  logisticsForm.logisticsNo = ''
  logisticsFormVisible.value = true
}

async function submitLogistics() {
  if (!logisticsFormRef.value) return
  
  await logisticsFormRef.value.validate(async (valid) => {
    if (valid) {
      logisticsSubmitLoading.value = true
      try {
        await updateOrderLogistics(
          currentOrder.value.id,
          logisticsForm.logisticsNo,
          logisticsForm.logisticsCompany
        )
        ElMessage.success('物流信息已更新')
        logisticsFormVisible.value = false
        await loadOrders()
      } catch (error) {
        console.error('更新失败:', error)
        ElMessage.error('更新失败: ' + (error.message || '系统异常'))
      } finally {
        logisticsSubmitLoading.value = false
      }
    }
  })
}

function viewLogistics(order) {
  ElMessageBox.alert(
    `物流公司：${order.logisticsCompany}<br/>物流单号：${order.logisticsNo}<br/>发货时间：${formatDateTime(order.shipTime)}`,
    '物流信息',
    {
      dangerouslyUseHTMLString: true,
      confirmButtonText: '关闭'
    }
  )
}

function getDialogTitle() {
  const titles = {
    'design_confirm': '确认设计稿',
    'producing': '更新生产进度',
    'shipping': '添加发货信息'
  }
  return titles[progressForm.stage] || '更新进度'
}

async function handleSubmit() {
  if (!progressFormRef.value) return
  
  await progressFormRef.value.validate(async (valid) => {
    if (valid) {
      submitLoading.value = true
      try {
        // 格式化时间 - 保持本地时间，不转换为UTC
        let formattedTime = null
        if (progressForm.estimatedTime) {
          const date = new Date(progressForm.estimatedTime)
          // 格式化为 YYYY-MM-DD HH:mm:ss（本地时间）
          const year = date.getFullYear()
          const month = String(date.getMonth() + 1).padStart(2, '0')
          const day = String(date.getDate()).padStart(2, '0')
          const hours = String(date.getHours()).padStart(2, '0')
          const minutes = String(date.getMinutes()).padStart(2, '0')
          const seconds = String(date.getSeconds()).padStart(2, '0')
          formattedTime = `${year}-${month}-${day} ${hours}:${minutes}:${seconds}`
        }
        
        const submitData = {
          ...progressForm,
          estimatedTime: formattedTime
        }
        await createProgress(submitData)
        ElMessage.success('进度更新成功')
        dialogVisible.value = false
        await loadProjectDetail()
        await loadProgress()
      } catch (error) {
        console.error('提交失败:', error)
        ElMessage.error('提交失败: ' + (error.message || '系统异常'))
      } finally {
        submitLoading.value = false
      }
    }
  })
}

function goBack() {
  const userStore = useUserStore()
  if (userStore.userInfo?.role === 'admin') {
    router.push('/admin/my-projects')
  } else {
    router.push('/user/projects')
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
    'producing': '制作中',
    'shipped': '已发货'
  }
  return map[status] || status
}

function getProgressType(stage) {
  const map = {
    'design_confirm': 'primary',
    'producing': 'warning',
    'shipping': 'success'
  }
  return map[stage] || 'primary'
}

function getProgressIcon(stage) {
  const map = {
    'design_confirm': 'Check',
    'producing': 'Tools',
    'shipping': 'Van'
  }
  return map[stage] || 'Check'
}

function getStageText(stage) {
  const map = {
    'design_confirm': '设计稿确认',
    'producing': '生产中',
    'shipping': '已发货'
  }
  return map[stage] || stage
}
</script>

<style scoped>
.update-progress-page { max-width: 1200px; margin: 0 auto; }
.card-header { display: flex; justify-content: space-between; align-items: center; }
.logistics, .estimated-time { color: #909399; font-size: 14px; margin-top: 10px; }
.progress-actions { text-align: center; margin-top: 30px; padding-top: 20px; border-top: 1px solid #ebeef5; }
.progress-actions .el-button { margin: 0 10px; }
</style>
