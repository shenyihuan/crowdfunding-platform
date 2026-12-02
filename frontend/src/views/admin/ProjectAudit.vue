<template>
  <div class="project-audit-page">
    <el-card class="filter-card" shadow="never">
      <el-radio-group v-model="statusFilter" @change="loadProjects">
        <el-radio-button label="pending">待审核</el-radio-button>
        <el-radio-button label="crowdfunding">已通过</el-radio-button>
        <el-radio-button label="rejected">已驳回</el-radio-button>
        <el-radio-button label="">全部</el-radio-button>
      </el-radio-group>
    </el-card>
    
    <el-row :gutter="20" v-loading="loading">
      <el-col v-for="project in projectList" :key="project.id" :xs="24" :sm="12" :md="8" :lg="6">
        <el-card class="project-card" shadow="hover">
          <div class="project-image">
            <el-image :src="getImageUrl(project.designImg)" fit="cover" style="width: 100%; height: 180px">
              <template #error><div class="image-slot"><el-icon><Picture /></el-icon></div></template>
            </el-image>
            <el-tag :type="getStatusType(project.status)" class="status-tag">{{ getStatusText(project.status) }}</el-tag>
          </div>
          
          <div class="project-info">
            <h3 class="project-title">{{ project.title }}</h3>
            <p class="project-desc">{{ project.description }}</p>
            <el-descriptions :column="1" size="small">
              <el-descriptions-item label="发起人">{{ project.creatorName }}</el-descriptions-item>
              <el-descriptions-item label="单价">¥{{ project.unitPrice }}</el-descriptions-item>
              <el-descriptions-item label="目标金额">¥{{ project.targetAmount }}</el-descriptions-item>
            </el-descriptions>
            
            <div class="project-actions">
              <el-button v-if="project.status === 'pending'" type="success" size="small" @click="handleAudit(project, 'pass')">通过</el-button>
              <el-button v-if="project.status === 'pending'" type="danger" size="small" @click="handleAudit(project, 'reject')">驳回</el-button>
              <el-button type="primary" size="small" @click="viewDetail(project.id)">查看详情</el-button>
              <el-button type="warning" size="small" @click="handleEdit(project)">编辑</el-button>
              <!-- 待审核状态不显示删除按钮 -->
              <el-button v-if="project.status !== 'pending'" type="danger" size="small" @click="handleDelete(project.id)">删除</el-button>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>
    
    <el-empty v-if="!loading && projectList.length === 0" description="暂无待审核项目" />
    
    <div class="pagination" v-if="projectList.length > 0">
      <el-pagination v-model:current-page="pagination.page" v-model:page-size="pagination.size" :page-sizes="[12, 24, 36]" :total="pagination.total" layout="total, sizes, prev, pager, next" @size-change="loadProjects" @current-change="loadProjects" />
    </div>
    
    <el-dialog v-model="auditDialogVisible" :title="auditAction === 'pass' ? '审核通过' : '审核驳回'" width="500px">
      <el-form :model="auditForm" label-width="100px">
        <el-form-item label="项目名称"><span>{{ currentProject?.title }}</span></el-form-item>
        <el-form-item label="审核意见" required>
          <el-input v-model="auditForm.auditOpinion" type="textarea" :rows="4" :placeholder="auditAction === 'pass' ? '审核通过，项目符合要求' : '请填写驳回原因'" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="auditDialogVisible = false">取消</el-button>
        <el-button :type="auditAction === 'pass' ? 'success' : 'danger'" @click="confirmAudit" :loading="auditLoading">确认{{ auditAction === 'pass' ? '通过' : '驳回' }}</el-button>
      </template>
    </el-dialog>
    
    <el-dialog v-model="editDialogVisible" title="编辑项目" width="600px">
      <el-form :model="editForm" label-width="100px">
        <el-form-item label="项目名称"><el-input v-model="editForm.title" /></el-form-item>
        <el-form-item label="项目描述"><el-input v-model="editForm.description" type="textarea" :rows="4" /></el-form-item>
        <el-form-item label="单价"><el-input-number v-model="editForm.unitPrice" :min="1" :max="10000" /></el-form-item>
        <el-form-item label="最低人数"><el-input-number v-model="editForm.minSupporters" :min="10" :max="1000" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="editDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="confirmEdit" :loading="editLoading">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { getProjectList, auditProject, updateProject, deleteProject } from '../../api/project'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getFileURL } from '../../config'

const router = useRouter()
const loading = ref(false)
const auditLoading = ref(false)
const editLoading = ref(false)
const projectList = ref([])
const statusFilter = ref('pending')
const auditDialogVisible = ref(false)
const editDialogVisible = ref(false)
const auditAction = ref('pass')
const currentProject = ref(null)
const auditForm = reactive({ auditOpinion: '' })
const editForm = reactive({ id: null, title: '', description: '', unitPrice: 0, minSupporters: 0 })
const pagination = reactive({ page: 1, size: 12, total: 0 })

onMounted(() => { loadProjects() })

async function loadProjects() {
  loading.value = true
  try {
    const res = await getProjectList({ page: pagination.page, size: pagination.size, status: statusFilter.value })
    projectList.value = res.data.list || []
    pagination.total = res.data.total || 0
  } catch (error) {
    console.error('加载失败:', error)
    ElMessage.error('加载失败')
  } finally {
    loading.value = false
  }
}

function handleAudit(project, action) {
  currentProject.value = project
  auditAction.value = action
  auditForm.auditOpinion = action === 'pass' ? '审核通过，项目符合要求' : ''
  auditDialogVisible.value = true
}

async function confirmAudit() {
  if (!auditForm.auditOpinion.trim()) {
    ElMessage.warning('请填写审核意见')
    return
  }
  auditLoading.value = true
  try {
    // 转换为布尔值：'pass' -> true, 'reject' -> false
    const approved = auditAction.value === 'pass'
    await auditProject(currentProject.value.id, approved, auditForm.auditOpinion)
    ElMessage.success(auditAction.value === 'pass' ? '审核通过' : '已驳回')
    auditDialogVisible.value = false
    auditForm.auditOpinion = ''
    loadProjects()
  } catch (error) {
    console.error('审核失败:', error)
  } finally {
    auditLoading.value = false
  }
}

function viewDetail(id) { router.push(`/admin/project/${id}`) }

function handleEdit(project) {
  editForm.id = project.id
  editForm.title = project.title
  editForm.description = project.description
  editForm.unitPrice = project.unitPrice
  editForm.minSupporters = project.minSupporters
  editDialogVisible.value = true
}

async function confirmEdit() {
  editLoading.value = true
  try {
    await updateProject(editForm.id, editForm)
    ElMessage.success('编辑成功')
    editDialogVisible.value = false
    loadProjects()
  } catch (error) {
    console.error('编辑失败:', error)
  } finally {
    editLoading.value = false
  }
}

async function handleDelete(id) {
  try {
    await ElMessageBox.confirm('确认删除该项目？删除后无法恢复', '警告', {
      confirmButtonText: '确认删除',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await deleteProject(id)
    ElMessage.success('删除成功')
    loadProjects()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('删除失败:', error)
    }
  }
}

// 获取状态类型
function getStatusType(status) {
  const map = {
    'pending': 'warning',
    'crowdfunding': 'success',
    'rejected': 'danger'
  }
  return map[status] || 'info'
}

// 获取状态文本
function getStatusText(status) {
  const map = {
    'pending': '待审核',
    'crowdfunding': '已通过',
    'rejected': '驳回'
  }
  return map[status] || status
}

// 获取图片完整URL
function getImageUrl(url) {
  if (!url) return ''
  return getFileURL(url)
}
</script>

<style scoped>
.project-audit-page { max-width: 1400px; margin: 0 auto; }
.filter-card { margin-bottom: 20px; }
.project-card { margin-bottom: 20px; cursor: pointer; transition: all 0.3s; }
.project-card:hover { transform: translateY(-5px); }
.project-image { position: relative; margin: -20px -20px 0 -20px; }
.image-slot { display: flex; justify-content: center; align-items: center; height: 180px; background: #f5f7fa; font-size: 40px; color: #909399; }
.status-tag { position: absolute; top: 10px; right: 10px; }
.project-info { padding: 15px 0; }
.project-title { margin: 0 0 8px 0; font-size: 16px; font-weight: 600; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }
.project-desc { margin: 0 0 15px 0; font-size: 13px; color: #909399; height: 40px; overflow: hidden; }
.project-actions { display: flex; gap: 5px; margin-top: 15px; }
.project-actions .el-button { flex: 1; }
.pagination { display: flex; justify-content: center; margin-top: 20px; }
</style>
