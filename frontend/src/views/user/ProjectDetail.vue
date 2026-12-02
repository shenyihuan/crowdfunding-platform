<template>
  <div class="project-detail-page">
    <div class="detail-container">
      <el-row :gutter="20" v-loading="loading">
        <el-col :xs="24" :md="16">
          <el-card class="detail-card">
          <div class="project-header">
            <h2>{{ project.title }}</h2>
            <el-tag :type="getStatusType(project.status)" size="large">
              {{ getStatusText(project.status) }}
            </el-tag>
          </div>
          
          <div class="project-image">
            <el-image :src="getImageUrl(project.designImg)" fit="cover" style="width: 100%; max-height: 500px">
              <template #error>
                <div class="image-slot"><el-icon><Picture /></el-icon></div>
              </template>
            </el-image>
          </div>
          
          <el-descriptions :column="2" border class="project-info">
            <el-descriptions-item label="发起人">{{ project.creatorName }}</el-descriptions-item>
            <el-descriptions-item label="院系">{{ project.department }}</el-descriptions-item>
            <el-descriptions-item label="单价">¥{{ project.unitPrice }}</el-descriptions-item>
            <el-descriptions-item label="目标金额">¥{{ project.targetAmount }}</el-descriptions-item>
            <el-descriptions-item label="已筹金额">
              <span class="amount">¥{{ project.currentAmount }}</span>
            </el-descriptions-item>
            <el-descriptions-item label="支持人数">
              {{ project.currentSupporters }} / {{ project.minSupporters }}人
            </el-descriptions-item>
          </el-descriptions>
          
          <div class="progress-section">
            <h3>众筹进度</h3>
            <el-progress 
              :percentage="Math.min(progressPercentage, 100)" 
              :status="progressPercentage >= 100 ? 'success' : undefined"
              :stroke-width="20"
              :show-text="false"
            />
            <div class="progress-text-center">
              <span class="progress-label">{{ progressPercentage }}%</span>
            </div>
            <div class="progress-info">
              <p class="progress-tip">还剩 {{ remainingDays }} 天结束</p>
              <p v-if="excessAmount > 0" class="excess-tip">🎉 已超额 ¥{{ excessAmount }}</p>
            </div>
            <el-button 
              v-if="canMarkSuccess" 
              type="success" 
              size="large" 
              @click="handleMarkSuccess"
              style="width: 100%; margin-top: 10px;"
            >
              <el-icon><CircleCheck /></el-icon>
              <span>提前标记为成功</span>
            </el-button>
          </div>
          
          <div class="description-section">
            <h3>项目描述</h3>
            <p>{{ project.description }}</p>
          </div>
          
          <!-- 进度时间轴 -->
          <div class="progress-timeline-section" v-if="progressList.length > 0">
            <h3>📋 项目进度</h3>
            <el-timeline>
              <el-timeline-item
                v-for="(progress, index) in progressList"
                :key="index"
                :timestamp="formatDateTime(progress.createTime)"
                placement="top"
                :type="getProgressType(progress.stage)"
              >
                <el-card>
                  <h4>{{ getStageText(progress.stage) }}</h4>
                  <p>{{ progress.description }}</p>
                  <p v-if="progress.estimatedTime" class="estimated-time">
                    预计时间：{{ formatDateTime(progress.estimatedTime) }}
                  </p>
                  <p v-if="progress.stage === 'shipping'" class="shipping-tip">
                    💡 物流信息请前往"我的订单"查看您的专属物流单号
                  </p>
                </el-card>
              </el-timeline-item>
            </el-timeline>
          </div>
        </el-card>
        
        <el-card class="supporters-card">
          <template #header><span>💝 支持者列表</span></template>
          <el-table :data="supporters" max-height="400">
            <el-table-column prop="userName" label="支持者" />
            <el-table-column prop="quantity" label="数量" width="80" align="center">
              <template #default="scope">{{ scope.row.quantity }}件</template>
            </el-table-column>
            <el-table-column prop="amount" label="金额" width="100" align="center">
              <template #default="scope">¥{{ scope.row.amount.toFixed(2) }}</template>
            </el-table-column>
            <el-table-column prop="supportTime" label="支持时间" width="180" align="center">
              <template #default="scope">{{ formatDateTime(scope.row.supportTime) }}</template>
            </el-table-column>
          </el-table>
          <el-empty v-if="supporters.length === 0" description="暂无支持者" />
        </el-card>
      </el-col>
      
      <el-col :xs="24" :md="8">
        <el-card class="support-card" v-if="project.status === 'crowdfunding'">
          <h3 style="margin-top: 0;">💰 立即支持</h3>
          <el-form :model="supportForm" label-width="80px" label-position="left">
            <el-form-item label="支持数量">
              <el-input-number v-model="supportForm.quantity" :min="1" :max="100" style="width: 100%;" />
            </el-form-item>
            <el-form-item label="支付金额">
              <el-input :value="totalAmount" disabled>
                <template #append>元</template>
              </el-input>
            </el-form-item>
            <el-form-item style="margin-bottom: 0;">
              <el-button type="primary" size="large" @click="handleSupport" :loading="supportLoading" style="width: 100%;">
                立即支持
              </el-button>
            </el-form-item>
          </el-form>
        </el-card>
      </el-col>
      </el-row>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useUserStore } from '../../stores/user'
import { getProjectDetail, markProjectSuccess } from '../../api/project'
import { supportProject, getProjectSupporters } from '../../api/support'
import { getProjectProgress } from '../../api/progress'
import { ElMessage, ElMessageBox } from 'element-plus'
import { formatDateTime } from '../../utils/date'
import { Picture, CircleCheck } from '@element-plus/icons-vue'
import { getFileURL } from '../../config'

// 初始化路由和用户状态
const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

// 响应式数据
const loading = ref(false)
const supportLoading = ref(false)
const project = ref({})
const supporters = ref([])
const progressList = ref([])

const supportForm = reactive({
  quantity: 1
})

// 计算属性
const totalAmount = computed(() => {
  return (project.value.unitPrice * supportForm.quantity).toFixed(2)
})

const progressPercentage = computed(() => {
  if (!project.value.targetAmount) return 0
  return Math.round((project.value.currentAmount / project.value.targetAmount) * 100)
})

const excessAmount = computed(() => {
  if (!project.value.targetAmount || project.value.currentAmount <= project.value.targetAmount) return 0
  return (project.value.currentAmount - project.value.targetAmount).toFixed(2)
})

const canMarkSuccess = computed(() => {
  return project.value.status === 'crowdfunding' && 
         progressPercentage.value >= 100 &&
         (userStore.userInfo?.role === 'admin' || project.value.creatorId === userStore.userInfo?.id)
})

const remainingDays = computed(() => {
  if (!project.value.endTime) return 0
  const end = new Date(project.value.endTime)
  const now = new Date()
  const days = Math.ceil((end - now) / (1000 * 60 * 60 * 24))
  return days > 0 ? days : 0
})

// 页面挂载时加载数据
onMounted(() => {
  loadProjectDetail()
  loadSupporters()
  loadProgress()
})

// 加载项目详情
async function loadProjectDetail() {
  loading.value = true
  try {
    const res = await getProjectDetail(route.params.id)
    project.value = res.data
  } catch (error) {
    console.error('加载失败:', error)
    ElMessage.error('加载项目详情失败')
  } finally {
    loading.value = false
  }
}

// 加载支持者列表
async function loadSupporters() {
  try {
    const res = await getProjectSupporters(route.params.id, { page: 1, size: 100 })
    supporters.value = res.data.list || []
  } catch (error) {
    console.error('加载支持者失败:', error)
  }
}

// 加载项目进度
async function loadProgress() {
  try {
    const res = await getProjectProgress(route.params.id)
    progressList.value = res.data || []
  } catch (error) {
    console.error('加载进度失败:', error)
  }
}

// 核心修复：支持按钮点击事件（登录拦截+终止逻辑）
async function handleSupport() {
  // 1. 未登录时拦截，跳转后直接终止函数
  if (!userStore.isLoggedIn) {
    try {
      await ElMessageBox.confirm(
        '请先登录后再支持项目',
        '需要登录',
        { confirmButtonText: '去登录', cancelButtonText: '取消', type: 'warning' }
      )
      // 跳转登录页，并记录当前页面（登录后返回）
      router.push({ path: '/login', query: { redirect: route.fullPath } })
      return  // 关键：跳转后立即终止，不执行后续支付逻辑
    } catch {
      // 用户点击"取消"，同样终止函数
      return
    }
  }

  // 2. 已登录才执行支付确认流程
  try {
    await ElMessageBox.confirm(
      `确认支持 ${supportForm.quantity} 件，支付 ¥${totalAmount.value}？`,
      '确认支持',
      { confirmButtonText: '确认支付', cancelButtonText: '取消', type: 'warning' }
    )
    
    supportLoading.value = true
    await supportProject({
      projectId: project.value.id,
      quantity: supportForm.quantity,
      amount: parseFloat(totalAmount.value)
    })
    
    ElMessage.success('支持成功！')
    // 重新加载数据更新页面
    await loadProjectDetail()
    await loadSupporters()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('支持失败:', error)
      ElMessage.error('支持失败，请稍后重试')
    }
  } finally {
    supportLoading.value = false
  }
}

// 标记项目成功
async function handleMarkSuccess() {
  try {
    await ElMessageBox.confirm(
      '确认将项目提前标记为众筹成功？此操作不可撤销。',
      '确认操作',
      { confirmButtonText: '确认', cancelButtonText: '取消', type: 'warning' }
    )
    
    await markProjectSuccess(project.value.id)
    ElMessage.success('项目已标记为众筹成功！')
    await loadProjectDetail()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('操作失败:', error)
      ElMessage.error('操作失败: ' + (error.message || '系统异常'))
    }
  }
}

// 状态类型映射（标签颜色）
function getStatusType(status) {
  const map = { 'pending': 'info', 'crowdfunding': 'primary', 'success': 'success', 'failed': 'danger', 'producing': 'warning', 'shipped': 'success' }
  return map[status] || 'info'
}

// 状态文本映射
function getStatusText(status) {
  const map = { 'pending': '待审核', 'crowdfunding': '众筹中', 'success': '众筹成功', 'failed': '众筹失败', 'producing': '制作中', 'shipped': '已发货' }
  return map[status] || status
}

// 图片URL处理
function getImageUrl(url) {
  if (!url) return ''
  return getFileURL(url)
}

// 进度阶段类型映射（时间轴颜色）
function getProgressType(stage) {
  const map = { 'design_confirm': 'primary', 'producing': 'warning', 'shipping': 'success' }
  return map[stage] || 'info'
}

// 进度阶段文本映射
function getStageText(stage) {
  const map = { 'design_confirm': '设计稿确认', 'producing': '生产中', 'shipping': '已发货' }
  return map[stage] || stage
}
</script>

<style scoped>
.project-detail-page {
  width: 100%;
  background: #f5f5f5;
  padding: 30px 20px;
}

.detail-container {
  max-width: 1200px;
  margin: 0 auto;
}

.project-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 20px; }
.project-header h2 { margin: 0; }
.project-image { margin-bottom: 20px; }
.image-slot { display: flex; justify-content: center; align-items: center; height: 300px; background: #f5f7fa; font-size: 40px; color: #909399; }
.project-info { margin-bottom: 20px; }
.amount { font-size: 20px; font-weight: bold; color: #67c23a; }
.progress-section, .description-section { margin: 20px 0; }
.progress-section h3, .description-section h3 { margin-bottom: 15px; }
.progress-info { margin-top: 10px; }
.progress-tip { text-align: center; color: #909399; }
.excess-tip { text-align: center; color: #67c23a; font-weight: bold; font-size: 16px; margin-top: 5px; }
.progress-text-center { text-align: center; margin-top: 10px; }
.progress-label { font-weight: bold; font-size: 18px; color: #409eff; }
.supporters-card { margin-top: 20px; }
.support-card { position: sticky; top: 20px; }
.support-card h3 { margin-top: 0; }

.progress-timeline-section { margin-top: 30px; padding-top: 30px; border-top: 1px solid #ebeef5; }
.progress-timeline-section h3 { color: #303133; margin-bottom: 20px; }
.progress-timeline-section .el-timeline-item h4 { margin: 0 0 10px 0; color: #409eff; }
.progress-timeline-section .el-timeline-item p { margin: 5px 0; color: #606266; line-height: 1.6; }
.progress-timeline-section .estimated-time { color: #909399; font-size: 13px; }
.progress-timeline-section .shipping-tip { color: #409eff; font-size: 13px; font-style: italic; margin-top: 10px; }

/* 响应式 */
@media (max-width: 1200px) {
  .detail-container {
    max-width: 960px;
  }
}

@media (max-width: 768px) {
  .project-detail-page {
    padding: 20px 15px;
  }
}
</style>