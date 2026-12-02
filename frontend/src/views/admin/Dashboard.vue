<template>
  <div class="dashboard-page">
    <el-row :gutter="20" class="stats-row">
      <el-col :span="6"><el-card class="stat-card"><el-statistic title="总用户数" :value="statistics.totalUsers"><template #suffix>人</template></el-statistic><div class="stat-detail">学生：{{ statistics.studentCount }}人</div></el-card></el-col>
      <el-col :span="6"><el-card class="stat-card"><el-statistic title="总项目数" :value="statistics.totalProjects"><template #suffix>个</template></el-statistic><div class="stat-detail">众筹中：{{ statistics.crowdfundingProjects }}个</div></el-card></el-col>
      <el-col :span="6"><el-card class="stat-card"><el-statistic title="平台总交易额" :value="statistics.totalAmount"><template #prefix>¥</template></el-statistic><div class="stat-detail success-text">成功率：{{ statistics.successRate }}%</div></el-card></el-col>
      <el-col :span="6"><el-card class="stat-card"><el-statistic title="总支持人次" :value="statistics.totalSupports"><template #suffix>次</template></el-statistic><div class="stat-detail">&nbsp;</div></el-card></el-col>
    </el-row>
    
    <el-row :gutter="20" class="chart-row">
      <el-col :span="12">
        <el-card class="chart-card"><template #header><div class="card-header"><span>📊 项目状态分布</span></div></template>
          <div ref="pieChartRef" style="width: 100%; height: 350px;"></div>
        </el-card>
      </el-col>
      
      <el-col :span="12">
        <el-card class="chart-card"><template #header><div class="card-header"><span>📈 众筹趋势（最近7天）</span></div></template>
          <div ref="lineChartRef" style="width: 100%; height: 350px;"></div>
        </el-card>
      </el-col>
    </el-row>
    
    <el-row :gutter="20" class="bottom-row">
      <el-col :span="16">
        <el-card class="bottom-card"><template #header><div class="card-header"><span>🔥 热门项目排行</span></div></template>
          <div v-loading="loading" class="hot-projects-list">
            <div v-for="(project, index) in hotProjects" :key="project.projectId" class="hot-project-item">
              <div class="project-rank"><el-tag :type="index < 3 ? 'danger' : 'info'" size="small">{{ index + 1 }}</el-tag></div>
              <div class="project-info">
                <div class="project-title">{{ project.projectTitle }}</div>
                <div class="project-detail"><span>{{ project.creatorName }}</span><span>{{ project.currentSupporters }}人支持</span></div>
              </div>
              <div class="project-amount">¥{{ project.currentAmount }}</div>
            </div>
            <el-empty v-if="!loading && hotProjects.length === 0" description="暂无数据" />
          </div>
        </el-card>
      </el-col>
      
      <el-col :span="8">
        <el-card class="bottom-card"><template #header>📅 今日数据</template>
          <div class="today-content">
            <div class="today-item"><div class="today-label">今日新增用户</div><div class="today-value">{{ statistics.todayUsers }}人</div></div>
            <div class="today-item"><div class="today-label">今日新增项目</div><div class="today-value">{{ statistics.todayProjects }}个</div></div>
            <div class="today-item"><div class="today-label">今日支持人次</div><div class="today-value">{{ statistics.todaySupports }}次</div></div>
          </div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, nextTick } from 'vue'
import { getPlatformStatistics, getHotProjects } from '../../api/statistics'
import * as echarts from 'echarts'

const loading = ref(false)
const hotProjects = ref([])
const statistics = reactive({ 
  totalUsers: 0, 
  studentCount: 0, 
  totalProjects: 0, 
  pendingProjects: 0,
  crowdfundingProjects: 0, 
  successProjects: 0, 
  producingProjects: 0,
  shippedProjects: 0,
  completedProjects: 0,
  failedProjects: 0,
  successRate: 0, 
  totalSupports: 0, 
  totalAmount: 0, 
  todayUsers: 0, 
  todayProjects: 0, 
  todaySupports: 0 
})
const pieChartRef = ref(null)
const lineChartRef = ref(null)
let pieChart = null
let lineChart = null

onMounted(() => { loadData() })

async function loadData() {
  loading.value = true
  try {
    const [statsRes, hotRes] = await Promise.all([getPlatformStatistics(), getHotProjects(10)])
    Object.assign(statistics, statsRes.data)
    hotProjects.value = hotRes.data || []
    await nextTick()
    initCharts()
  } catch (error) {
    console.error('加载失败:', error)
  } finally {
    loading.value = false
  }
}

function initCharts() {
  initPieChart()
  initLineChart()
}

function initPieChart() {
  if (pieChart) pieChart.dispose()
  pieChart = echarts.init(pieChartRef.value)
  
  // 准备饼图数据，过滤掉值为0的项
  const pieData = [
    { value: statistics.pendingProjects || 0, name: '待审核', itemStyle: { color: '#E6A23C' } },
    { value: statistics.crowdfundingProjects || 0, name: '众筹中', itemStyle: { color: '#409EFF' } },
    { value: statistics.successProjects || 0, name: '众筹成功', itemStyle: { color: '#67C23A' } },
    { value: statistics.producingProjects || 0, name: '制作中', itemStyle: { color: '#95D475' } },
    { value: statistics.shippedProjects || 0, name: '已发货', itemStyle: { color: '#85CE61' } },
    { value: statistics.completedProjects || 0, name: '已完成', itemStyle: { color: '#5CB87A' } },
    { value: statistics.failedProjects || 0, name: '众筹失败', itemStyle: { color: '#F56C6C' } }
  ].filter(item => item.value > 0) // 只显示有数据的状态
  
  const option = {
    tooltip: { 
      trigger: 'item', 
      formatter: '{a} <br/>{b}: {c}个 ({d}%)' 
    },
    legend: { 
      orient: 'vertical', 
      left: 'left',
      top: 'middle'
    },
    series: [{
      name: '项目状态',
      type: 'pie',
      radius: ['40%', '70%'],
      center: ['60%', '50%'], // 向右移动圆心，为左侧图例留空间
      avoidLabelOverlap: false,
      itemStyle: { 
        borderRadius: 10, 
        borderColor: '#fff', 
        borderWidth: 2 
      },
      label: { 
        show: true,
        formatter: '{b}: {c}个'
      },
      emphasis: { 
        label: { 
          show: true, 
          fontSize: 16, 
          fontWeight: 'bold' 
        } 
      },
      labelLine: { show: true },
      data: pieData
    }]
  }
  pieChart.setOption(option)
}

function initLineChart() {
  if (lineChart) lineChart.dispose()
  lineChart = echarts.init(lineChartRef.value)
  
  // 使用今日真实数据构建趋势图（展示最近7天，前6天为0，今天为实际数据）
  const days = ['6天前', '5天前', '4天前', '3天前', '2天前', '昨天', '今天']
  const projectData = [0, 0, 0, 0, 0, 0, statistics.todayProjects || 0]
  const supportData = [0, 0, 0, 0, 0, 0, statistics.todaySupports || 0]
  
  const option = {
    tooltip: { 
      trigger: 'axis',
      axisPointer: { type: 'cross', label: { backgroundColor: '#6a7985' } }
    },
    legend: { 
      data: ['新增项目', '新增支持'],
      top: 10
    },
    grid: { 
      left: '50px', 
      right: '50px', 
      bottom: '60px',
      top: '60px',
      containLabel: false
    },
    xAxis: { 
      type: 'category', 
      boundaryGap: false, 
      data: days,
      axisLabel: {
        margin: 15
      }
    },
    yAxis: { 
      type: 'value',
      axisLabel: {
        margin: 10
      }
    },
    series: [
      {
        name: '新增项目',
        type: 'line',
        smooth: true,
        data: projectData,
        itemStyle: { color: '#409EFF' },
        areaStyle: { color: 'rgba(64, 158, 255, 0.2)' }
      },
      {
        name: '新增支持',
        type: 'line',
        smooth: true,
        data: supportData,
        itemStyle: { color: '#67C23A' },
        areaStyle: { color: 'rgba(103, 194, 58, 0.2)' }
      }
    ]
  }
  lineChart.setOption(option)
}
</script>

<style scoped>
.dashboard-page { max-width: 1400px; margin: 0 auto; padding: 20px; }
.stats-row { margin-bottom: 20px; }
.stat-card { height: 140px; }
.stat-detail { margin-top: 10px; font-size: 12px; color: #909399; min-height: 20px; }
.success-text { color: #67c23a; font-weight: bold; }
.card-header { font-weight: 600; }
.chart-row { margin-bottom: 20px; }
.chart-card { height: 100%; }
.bottom-row { margin-top: 20px; }
.bottom-card { height: 100%; display: flex; flex-direction: column; }
.bottom-card :deep(.el-card__body) { flex: 1; display: flex; flex-direction: column; }
.hot-projects-list { min-height: 400px; flex: 1; }
.hot-project-item { display: flex; align-items: center; padding: 15px; border-bottom: 1px solid #f5f7fa; }
.hot-project-item:hover { background: #f5f7fa; }
.hot-project-item:last-child { border-bottom: none; }
.project-rank { margin-right: 15px; }
.project-info { flex: 1; }
.project-title { font-size: 14px; font-weight: 600; margin-bottom: 5px; }
.project-detail { font-size: 12px; color: #909399; display: flex; gap: 15px; }
.project-amount { font-size: 18px; font-weight: bold; color: #67c23a; }
.today-content { flex: 1; display: flex; flex-direction: column; justify-content: space-around; }
.today-item { padding: 20px; text-align: center; background: #f9fafc; border-radius: 8px; }
.today-label { font-size: 14px; color: #909399; margin-bottom: 10px; }
.today-value { font-size: 28px; font-weight: bold; color: #303133; }
</style>
