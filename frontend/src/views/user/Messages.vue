<template>
  <div class="messages-page">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>📬 消息中心</span>
          <el-button type="primary" size="small" @click="markAllRead" :disabled="unreadCount === 0">
            全部标记为已读 ({{ unreadCount }})
          </el-button>
        </div>
      </template>
      
      <el-tabs v-model="activeTab" @tab-change="loadMessages">
        <el-tab-pane label="全部" name="all" />
        <el-tab-pane label="未读" name="unread" />
        <el-tab-pane label="已读" name="read" />
      </el-tabs>
      
      <el-table :data="messageList" v-loading="loading" @row-click="handleRowClick">
        <el-table-column width="60" align="center">
          <template #default="scope">
            <el-badge is-dot v-if="!scope.row.isRead" />
          </template>
        </el-table-column>
        <el-table-column label="类型" width="120">
          <template #default="scope">
            <el-tag :type="getMessageTypeTag(scope.row.type)" size="small">
              {{ getMessageTypeText(scope.row.type) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="title" label="标题" min-width="200" />
        <el-table-column prop="content" label="内容" min-width="300" show-overflow-tooltip />
        <el-table-column prop="createTime" label="时间" width="180" align="center">
          <template #default="scope">{{ formatDateTime(scope.row.createTime) }}</template>
        </el-table-column>
        <el-table-column label="操作" width="200" align="center">
          <template #default="scope">
            <div class="action-buttons">
              <el-button v-if="!scope.row.isRead" type="primary" size="small" @click.stop="markAsRead(scope.row.id)">
                标记已读
              </el-button>
              <el-button type="danger" size="small" @click.stop="deleteMessage(scope.row.id)">删除</el-button>
            </div>
          </template>
        </el-table-column>
      </el-table>
      
      <el-empty v-if="!loading && messageList.length === 0" description="暂无消息" />
      
      <div class="pagination" v-if="messageList.length > 0">
        <el-pagination
          v-model:current-page="pagination.page"
          v-model:page-size="pagination.size"
          :page-sizes="[10, 20, 50]"
          :total="pagination.total"
          layout="total, sizes, prev, pager, next"
          @size-change="loadMessages"
          @current-change="loadMessages"
        />
      </div>
    </el-card>
    
    <!-- 消息详情对话框 -->
    <el-dialog v-model="detailDialogVisible" :title="currentMessage?.title" width="600px">
      <div class="message-detail">
        <el-descriptions :column="1" border>
          <el-descriptions-item label="类型">
            <el-tag :type="getMessageTypeTag(currentMessage?.type)">
              {{ getMessageTypeText(currentMessage?.type) }}
            </el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="时间">{{ currentMessage?.createTime }}</el-descriptions-item>
          <el-descriptions-item label="内容">
            <div style="white-space: pre-wrap;">{{ currentMessage?.content }}</div>
          </el-descriptions-item>
        </el-descriptions>
      </div>
      <template #footer>
        <el-button type="primary" @click="detailDialogVisible = false">关闭</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed } from 'vue'
import { getMyMessages, markMessageAsRead, markAllMessagesAsRead, deleteMessage as deleteMessageApi } from '../../api/message'
import { ElMessage, ElMessageBox } from 'element-plus'
import { formatDateTime } from '../../utils/date'

const loading = ref(false)
const messageList = ref([])
const activeTab = ref('all')
const detailDialogVisible = ref(false)
const currentMessage = ref(null)

const pagination = reactive({
  page: 1,
  size: 10,
  total: 0
})

// 计算未读消息数量
const unreadCount = computed(() => {
  return messageList.value.filter(m => !m.isRead).length
})

onMounted(() => {
  loadMessages()
})

// 加载消息列表
async function loadMessages() {
  loading.value = true
  try {
    const params = {
      page: pagination.page,
      size: pagination.size
    }
    
    // 根据选项卡过滤
    if (activeTab.value === 'unread') {
      params.isRead = false
    } else if (activeTab.value === 'read') {
      params.isRead = true
    }
    
    const res = await getMyMessages(params)
    messageList.value = res.data.list || []
    pagination.total = res.data.total || 0
  } catch (error) {
    console.error('加载消息失败:', error)
    ElMessage.error('加载失败')
  } finally {
    loading.value = false
  }
}

// 点击行查看详情
function handleRowClick(row) {
  currentMessage.value = row
  detailDialogVisible.value = true
  // 如果是未读消息，自动标记为已读
  if (!row.isRead) {
    markAsRead(row.id, false)
  }
}

// 标记单个消息为已读
async function markAsRead(id, showMessage = true) {
  try {
    await markMessageAsRead(id)
    if (showMessage) {
      ElMessage.success('已标记为已读')
    }
    loadMessages()
  } catch (error) {
    console.error('标记失败:', error)
  }
}

// 标记已读并关闭对话框
async function markAsReadAndClose(id) {
  await markAsRead(id)
  detailDialogVisible.value = false
}

// 全部标记为已读
async function markAllRead() {
  try {
    await ElMessageBox.confirm('确定将所有未读消息标记为已读吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    await markAllMessagesAsRead()
    ElMessage.success('已全部标记为已读')
    loadMessages()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('操作失败:', error)
    }
  }
}

// 删除消息
async function deleteMessage(id) {
  try {
    await ElMessageBox.confirm('确定删除这条消息吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    await deleteMessageApi(id)
    ElMessage.success('删除成功')
    loadMessages()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('删除失败:', error)
    }
  }
}

// 获取消息类型文本
function getMessageTypeText(type) {
  const map = {
    'audit': '审核通知',
    'crowdfunding': '众筹通知',
    'progress': '进度更新',
    'system': '系统通知'
  }
  return map[type] || '通知'
}

// 获取消息类型标签颜色
function getMessageTypeTag(type) {
  const map = {
    'audit': 'warning',
    'crowdfunding': 'success',
    'progress': 'primary',
    'system': 'info'
  }
  return map[type] || 'info'
}
</script>

<style scoped>
.messages-page {
  max-width: 1200px;
  margin: 0 auto;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.pagination {
  display: flex;
  justify-content: center;
  margin-top: 20px;
}

.action-buttons {
  display: flex;
  gap: 8px;
  justify-content: center;
  align-items: center;
}

.message-detail {
  padding: 10px 0;
}

:deep(.el-table__row) {
  cursor: pointer;
}

:deep(.el-table__row:hover) {
  background-color: #f5f7fa;
}
</style>
