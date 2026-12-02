<template>
  <div class="home-page">
    <!-- 轮播图 -->
    <Carousel />
    
    <!-- 主内容区 - 居中容器 -->
    <div class="main-container">
      <!-- 24小时热度榜 -->
      <div class="hot-section">
        <div class="section-header">
          <h2>24小时热度榜</h2>
        </div>
        
        <div v-loading="hotLoading" class="hot-list">
          <div
            v-for="(project, index) in hotProjects"
            :key="project.projectId"
            class="hot-item"
            @click="goToProject(project.projectId)"
          >
            <div class="hot-rank">
              <span :class="['rank-number', index < 3 ? 'top-three' : '']">
                {{ index + 1 }}
              </span>
            </div>
            <div class="hot-content">
              <div class="hot-title">{{ project.projectTitle }}</div>
              <div class="hot-meta">
                <span class="creator">{{ project.creatorName }}</span>
              </div>
            </div>
            <div class="hot-stats">
              <div class="hot-amount">¥{{ formatNumber(project.currentAmount) }}</div>
              <div class="hot-progress">{{ project.progressPercentage }}%</div>
            </div>
          </div>
          
          <el-empty v-if="!hotLoading && hotProjects.length === 0" description="暂无数据" />
        </div>
      </div>
      
      <!-- 在线项目 -->
      <div class="projects-section">
        <div class="section-header">
          <h2>在线项目</h2>
          <el-button 
            type="primary" 
            link 
            @click="goToProjectList"
            class="view-more-btn"
          >
            查看更多
            <el-icon class="el-icon--right"><ArrowRight /></el-icon>
          </el-button>
        </div>
        
        <!-- 项目列表 -->
        <div v-loading="loading" class="project-grid">
          <el-empty v-if="projectList.length === 0 && !loading" description="暂无项目" />
          
          <div
            v-for="project in projectList"
            :key="project.id"
            class="project-card"
            @click="goToProject(project.id)"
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
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { getProjectList } from '../../api/project'
import { getHotProjects } from '../../api/statistics'
import { ElMessage } from 'element-plus'
import { Picture, User, ArrowRight } from '@element-plus/icons-vue'
import Carousel from '../../components/Carousel.vue'
import { getFileURL } from '../../config'

const router = useRouter()

const loading = ref(false)
const hotLoading = ref(false)
const projectList = ref([])
const hotProjects = ref([])

onMounted(() => {
  loadHotProjects()
  loadProjects()
})

// 加载热门项目
const loadHotProjects = async () => {
  hotLoading.value = true
  try {
    const res = await getHotProjects(5) // 显示前5名
    hotProjects.value = res.data || []
  } catch (error) {
    console.error('加载热门项目失败:', error)
  } finally {
    hotLoading.value = false
  }
}

// 加载项目列表（只显示6个）
const loadProjects = async () => {
  loading.value = true
  try {
    const params = {
      page: 1,
      size: 6
    }
    
    const res = await getProjectList(params)
    projectList.value = res.data.list || []
  } catch (error) {
    console.error('加载项目列表失败:', error)
    ElMessage.error('加载项目列表失败')
  } finally {
    loading.value = false
  }
}

// 跳转到项目列表页
const goToProjectList = () => {
  router.push('/projects')
}

// 跳转到项目详情（新标签页打开）
const goToProject = (id) => {
  const route = router.resolve(`/project/${id}`)
  window.open(route.href, '_blank')
}

// 计算进度百分比（可以超过100%）
const calculateProgress = (project) => {
  if (!project.targetAmount || project.targetAmount === 0) return 0
  return Math.round((project.currentAmount / project.targetAmount) * 100)
}

// 格式化数字
const formatNumber = (num) => {
  if (!num) return '0'
  return Number(num).toLocaleString()
}

// 获取图片URL
const getImageUrl = (url) => {
  if (!url) return 'https://via.placeholder.com/300x200?text=项目封面'
  return getFileURL(url)
}
</script>

<style scoped>
.home-page {
  width: 100%;
  background: #f5f5f5;
}

/* 主容器 - 居中布局 */
.main-container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 30px 20px;
}

/* 节标题 */
.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.section-header h2 {
  font-size: 24px;
  font-weight: 600;
  color: #333;
  margin: 0;
}

/* ========== 24小时热度榜 ========== */
.hot-section {
  background: #fff;
  border-radius: 8px;
  padding: 24px;
  margin-bottom: 30px;
  box-shadow: 0 2px 8px rgba(0,0,0,0.06);
}

.hot-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.hot-item {
  display: flex;
  align-items: center;
  padding: 16px;
  background: #fafafa;
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.3s;
}

.hot-item:hover {
  background: #f0f0f0;
  transform: translateX(4px);
}

.hot-rank {
  width: 40px;
  flex-shrink: 0;
}

.rank-number {
  display: inline-block;
  width: 28px;
  height: 28px;
  line-height: 28px;
  text-align: center;
  border-radius: 4px;
  font-weight: 600;
  font-size: 14px;
  background: #e0e0e0;
  color: #666;
}

.rank-number.top-three {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: #fff;
}

.hot-content {
  flex: 1;
  padding: 0 16px;
  min-width: 0;
}

.hot-title {
  font-size: 15px;
  font-weight: 500;
  color: #333;
  margin-bottom: 6px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.hot-meta {
  font-size: 13px;
  color: #999;
}

.hot-stats {
  text-align: right;
  flex-shrink: 0;
}

.hot-amount {
  font-size: 18px;
  font-weight: 600;
  color: #00b96b;
  margin-bottom: 4px;
}

.hot-progress {
  font-size: 12px;
  color: #999;
}

/* ========== 在线项目 ========== */
.projects-section {
  background: #fff;
  border-radius: 8px;
  padding: 24px;
  box-shadow: 0 2px 8px rgba(0,0,0,0.06);
}

.view-more-btn {
  font-size: 15px;
  padding: 8px 20px;
}

/* 项目网格 */
.project-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 20px;
  margin-top: 20px;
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

/* 响应式 */
@media (max-width: 1200px) {
  .main-container {
    max-width: 960px;
  }
  
  .project-grid {
    grid-template-columns: repeat(2, 1fr);
  }
}

@media (max-width: 768px) {
  .main-container {
    padding: 20px 15px;
  }
  
  .project-grid {
    grid-template-columns: 1fr;
    gap: 15px;
  }
  
  .hot-item {
    padding: 12px;
  }
}
</style>
