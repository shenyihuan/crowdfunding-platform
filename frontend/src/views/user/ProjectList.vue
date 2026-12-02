<template>
  <div class="project-list-page">
    <!-- 居中容器 -->
    <div class="main-container">
      <!-- 页面标题 -->
      <div class="page-header">
        <h1>众筹项目</h1>
        <p class="subtitle">共 {{ pagination.total }} 个众筹项目</p>
      </div>
      
      <!-- 筛选栏 -->
      <div class="filter-section">
        <div class="filter-bar">
          <!-- 分类筛选 -->
          <div class="filter-group">
            <label>全部</label>
            <div class="filter-options">
              <span
                v-for="cat in categories"
                :key="cat.value"
                :class="['filter-option', searchForm.status === cat.value ? 'active' : '']"
                @click="handleCategoryChange(cat.value)"
              >
                {{ cat.label }}
              </span>
            </div>
          </div>
          
          <!-- 排序方式 -->
          <div class="filter-group">
            <el-select
              v-model="searchForm.sortBy"
              placeholder="排序方式"
              style="width: 150px"
              @change="handleSearch"
            >
              <el-option label="最新上线" value="latest" />
              <el-option label="金额最高" value="amount" />
            </el-select>
          </div>
        </div>
        
        <!-- 高级搜索 -->
        <el-collapse v-model="advancedSearch" class="advanced-search">
          <el-collapse-item name="1">
            <template #title>
              <span class="advanced-title">
                <el-icon><Filter /></el-icon>
                高级筛选
              </span>
            </template>
            <el-form :inline="true" :model="searchForm" class="search-form">
              <el-form-item label="关键词">
                <el-input
                  v-model="searchForm.keyword"
                  placeholder="搜索项目名称"
                  clearable
                  style="width: 220px"
                  @clear="handleSearch"
                />
              </el-form-item>
              <el-form-item label="院系">
                <el-select
                  v-model="searchForm.department"
                  placeholder="请选择院系"
                  clearable
                  style="width: 180px"
                  @change="handleSearch"
                >
                  <el-option label="信息技术与工程学院" value="信息技术与工程学院" />
                  <el-option label="商学院" value="商学院" />
                  <el-option label="外国语学院" value="外国语学院" />
                  <el-option label="艺术学院" value="艺术学院" />
                </el-select>
              </el-form-item>
              <el-form-item>
                <el-button type="primary" icon="Search" @click="handleSearch">搜索</el-button>
                <el-button icon="Refresh" @click="handleReset">重置</el-button>
              </el-form-item>
            </el-form>
          </el-collapse-item>
        </el-collapse>
      </div>
      
      <!-- 项目列表 -->
      <div v-loading="loading" class="project-grid">
        <el-empty v-if="!loading && projectList.length === 0" description="暂无项目">
          <el-button type="primary" @click="handleReset">刷新列表</el-button>
        </el-empty>
        
        <div
          v-for="project in projectList"
          :key="project.id"
          class="project-card"
          @click="goToDetail(project.id)"
        >
          <el-card :body-style="{ padding: '0px' }" shadow="hover">
            <!-- 项目封面 -->
            <div class="project-cover">
              <el-image
                :src="getImageUrl(project.designImg)"
                fit="cover"
                class="cover-image"
              >
                <template #error>
                  <div class="image-slot">
                    <el-icon><Picture /></el-icon>
                  </div>
                </template>
              </el-image>
            </div>
            
            <!-- 项目信息 -->
            <div class="project-info">
              <h3 class="project-title">{{ project.title }}</h3>
              <p class="project-creator">
                <el-icon><User /></el-icon>
                {{ project.creatorName }}
              </p>
              
              <!-- 进度条 -->
              <div class="progress-bar">
                <el-progress 
                  :percentage="Math.min(calculateProgress(project), 100)" 
                  :stroke-width="6"
                  :show-text="false"
                  :color="calculateProgress(project) >= 100 ? '#67c23a' : '#409eff'"
                />
              </div>
              
              <!-- 金额和进度 -->
              <div class="project-stats">
                <div class="amount-info">
                  <span class="current-amount">¥{{ formatNumber(project.currentAmount) }}</span>
                  <span class="progress-percent">{{ calculateProgress(project) }}%</span>
                </div>
                <div class="supporters-info">
                  <span>{{ project.currentSupporters }}人支持</span>
                  <span>·</span>
                  <span>{{ formatNumber(project.targetAmount) }}目标</span>
                </div>
              </div>
            </div>
          </el-card>
        </div>
      </div>
      
      <!-- 分页 -->
      <div v-if="pagination.total > 0" class="pagination-wrapper">
        <el-pagination
          v-model:current-page="pagination.page"
          v-model:page-size="pagination.size"
          :total="pagination.total"
          :page-sizes="[12, 24, 36]"
          layout="total, sizes, prev, pager, next"
          @current-change="handlePageChange"
          @size-change="handleSizeChange"
        />
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { getProjectList } from '../../api/project'
import { ElMessage } from 'element-plus'
import { Picture, User, Filter } from '@element-plus/icons-vue'
import { getFileURL } from '../../config'

const router = useRouter()

const categories = [
  { label: '全部', value: null },
  { label: '众筹中', value: 'crowdfunding' },
  { label: '众筹成功', value: 'success' }
]

const loading = ref(false)
const projectList = ref([])
const advancedSearch = ref([])

// 搜索表单
const searchForm = reactive({
  keyword: '',
  department: '',
  status: null, // 默认显示所有项目
  sortBy: 'latest'
})

// 分页信息
const pagination = reactive({
  page: 1,
  size: 12,
  total: 0
})

// 页面加载
onMounted(() => {
  loadProjects()
})

// 加载项目列表
async function loadProjects() {
  loading.value = true
  try {
    const params = {
      page: pagination.page,
      size: pagination.size
    }
    
    // 添加搜索条件
    if (searchForm.keyword) params.keyword = searchForm.keyword
    if (searchForm.department) params.department = searchForm.department
    
    // 众筹成功需要特殊处理，不传status到后端
    if (searchForm.status && searchForm.status !== 'success') {
      params.status = searchForm.status
    }
    
    const res = await getProjectList(params)
    let list = res.data.list || []
    let total = res.data.total || 0
    
    // 前端过滤众筹成功的项目（包括众筹成功、制作中、已发货、已完成）
    if (searchForm.status === 'success') {
      list = list.filter(p => 
        p.status === 'success' || 
        p.status === 'producing' || 
        p.status === 'shipped' || 
        p.status === 'completed'
      )
      // 过滤后重新计算总数
      total = list.length
    }
    
    // 前端排序
    if (searchForm.sortBy === 'amount') {
      // 金额最高
      list.sort((a, b) => (b.currentAmount || 0) - (a.currentAmount || 0))
    }
    // 'latest' 默认已按创建时间排序
    
    projectList.value = list
    pagination.total = total
  } catch (error) {
    console.error('加载项目列表失败:', error)
    ElMessage.error('加载失败')
  } finally {
    loading.value = false
  }
}

// 分类筛选改变
function handleCategoryChange(value) {
  searchForm.status = value
  pagination.page = 1
  loadProjects()
}

// 搜索
function handleSearch() {
  pagination.page = 1
  loadProjects()
}

// 重置
function handleReset() {
  searchForm.keyword = ''
  searchForm.department = ''
  searchForm.status = null
  searchForm.sortBy = 'latest'
  pagination.page = 1
  loadProjects()
}

// 跳转到详情（新标签页打开）
function goToDetail(id) {
  const route = router.resolve(`/project/${id}`)
  window.open(route.href, '_blank')
}

// 分页大小改变
function handleSizeChange() {
  pagination.page = 1
  loadProjects()
}

// 页码改变
function handlePageChange() {
  loadProjects()
}

// 计算项目进度百分比（可以超过100%）
function calculateProgress(project) {
  if (!project.targetAmount || project.targetAmount === 0) return 0
  const percentage = (project.currentAmount / project.targetAmount) * 100
  return Math.round(percentage)
}

// 格式化数字
function formatNumber(num) {
  if (!num) return '0'
  return Number(num).toLocaleString()
}

// 获取图片完整URL
function getImageUrl(url) {
  if (!url) return 'https://via.placeholder.com/300x200?text=项目封面'
  return getFileURL(url)
}
</script>

<style scoped>
.project-list-page {
  width: 100%;
  background: #f5f5f5;
  min-height: calc(100vh - 60px);
}

/* 主容器 - 居中布局 */
.main-container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 30px 20px;
}

/* 页面标题 */
.page-header {
  margin-bottom: 30px;
  text-align: center;
}

.page-header h1 {
  font-size: 32px;
  font-weight: 600;
  color: #333;
  margin: 0 0 8px 0;
}

.subtitle {
  font-size: 14px;
  color: #999;
  margin: 0;
}

/* 筛选栏 */
.filter-section {
  background: #fff;
  border-radius: 8px;
  padding: 20px;
  margin-bottom: 24px;
  box-shadow: 0 2px 8px rgba(0,0,0,0.06);
}

.filter-bar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  flex-wrap: wrap;
  gap: 16px;
}

.filter-group {
  display: flex;
  align-items: center;
  gap: 12px;
}

.filter-group label {
  font-size: 14px;
  color: #666;
  font-weight: 500;
}

.filter-options {
  display: flex;
  gap: 8px;
  flex-wrap: wrap;
}

.filter-option {
  padding: 6px 16px;
  font-size: 14px;
  color: #666;
  background: #f5f5f5;
  border-radius: 16px;
  cursor: pointer;
  transition: all 0.3s;
}

.filter-option:hover {
  color: #333;
  background: #e8e8e8;
}

.filter-option.active {
  color: #fff;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  font-weight: 500;
}

/* 高级搜索 */
.advanced-search {
  margin-top: 16px;
  border: none;
}

.advanced-search :deep(.el-collapse-item__header) {
  background: transparent;
  border: none;
  padding: 0;
}

.advanced-search :deep(.el-collapse-item__wrap) {
  background: transparent;
  border: none;
}

.advanced-search :deep(.el-collapse-item__content) {
  padding: 16px 0 0 0;
}

.advanced-title {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 14px;
  color: #666;
}

.search-form {
  margin: 0;
}

/* 项目网格 */
.project-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(280px, 1fr));
  gap: 20px;
  min-height: 400px;
}

/* 空状态居中 */
.project-grid :deep(.el-empty) {
  grid-column: 1 / -1;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 60px 0;
}

.project-card {
  cursor: pointer;
  transition: transform 0.3s;
}

.project-card:hover {
  transform: translateY(-4px);
}

.project-cover {
  width: 100%;
  height: 200px;
  overflow: hidden;
  position: relative;
}

.cover-image {
  width: 100%;
  height: 100%;
}

.image-slot {
  display: flex;
  justify-content: center;
  align-items: center;
  width: 100%;
  height: 100%;
  background: #f5f5f5;
  color: #909399;
  font-size: 30px;
}

.project-info {
  padding: 16px;
}

.project-title {
  font-size: 16px;
  font-weight: 500;
  color: #333;
  margin: 0 0 12px 0;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.project-creator {
  display: flex;
  align-items: center;
  gap: 4px;
  font-size: 13px;
  color: #999;
  margin: 0 0 16px 0;
}

.progress-bar {
  margin-bottom: 12px;
}

.project-stats {
  border-top: 1px solid #f0f0f0;
  padding-top: 12px;
}

.amount-info {
  display: flex;
  justify-content: space-between;
  align-items: baseline;
  margin-bottom: 8px;
}

.current-amount {
  font-size: 20px;
  font-weight: 600;
  color: #00b96b;
}

.progress-percent {
  font-size: 14px;
  color: #00b96b;
  font-weight: 500;
}

.supporters-info {
  font-size: 12px;
  color: #999;
  display: flex;
  gap: 6px;
}

/* 分页 */
.pagination-wrapper {
  display: flex;
  justify-content: center;
  margin-top: 40px;
  padding-top: 20px;
}

/* 响应式 */
@media (max-width: 1200px) {
  .main-container {
    max-width: 960px;
  }
  
  .project-grid {
    grid-template-columns: repeat(auto-fill, minmax(260px, 1fr));
  }
}

@media (max-width: 768px) {
  .main-container {
    padding: 20px 15px;
  }
  
  .page-header h1 {
    font-size: 24px;
  }
  
  .filter-bar {
    flex-direction: column;
    align-items: flex-start;
  }
  
  .project-grid {
    grid-template-columns: repeat(auto-fill, minmax(240px, 1fr));
    gap: 15px;
  }
}
</style>
