<template>
  <div class="my-orders-page">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>我的订单</span>
          <el-radio-group v-model="statusFilter" size="small" @change="loadOrders">
            <el-radio-button label="">全部</el-radio-button>
            <el-radio-button label="paid">已支付</el-radio-button>
            <el-radio-button label="shipping">待收货</el-radio-button>
            <el-radio-button label="completed">已完成</el-radio-button>
            <el-radio-button label="refunded">已退款</el-radio-button>
          </el-radio-group>
        </div>
      </template>
      
      <el-table :data="orderList" v-loading="loading" stripe>
        <el-table-column prop="orderNo" label="订单号" width="200" />
        <el-table-column prop="projectTitle" label="项目名称" min-width="180" show-overflow-tooltip />
        <el-table-column prop="quantity" label="数量" width="70" align="center">
          <template #default="scope">{{ scope.row.quantity }}件</template>
        </el-table-column>
        <el-table-column prop="totalAmount" label="订单金额" width="100" align="center">
          <template #default="scope">¥{{ scope.row.totalAmount.toFixed(2) }}</template>
        </el-table-column>
        <el-table-column prop="status" label="订单状态" width="100" align="center">
          <template #default="scope">
            <el-tag :type="getStatusType(scope.row.status)">{{ getStatusText(scope.row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="物流状态" width="100" align="center">
          <template #default="scope">
            <el-tag v-if="scope.row.status === 'shipping'" type="warning" size="small">
              <el-icon><Van /></el-icon> 运输中
            </el-tag>
            <el-tag v-else-if="scope.row.status === 'completed'" type="success" size="small">
              <el-icon><CircleCheck /></el-icon> 已完成
            </el-tag>
            <span v-else style="color: #909399;">-</span>
          </template>
        </el-table-column>
        <el-table-column prop="paymentTime" label="支付时间" width="160" align="center">
          <template #default="scope">{{ formatDateTime(scope.row.paymentTime) }}</template>
        </el-table-column>
        <el-table-column label="操作" min-width="320" align="center" fixed="right">
          <template #default="scope">
            <el-button type="primary" size="small" @click="viewDetail(scope.row.id)">查看详情</el-button>
            <el-button 
              v-if="scope.row.status === 'shipping'"
              type="success" 
              size="small" 
              @click="viewLogistics(scope.row)"
            >
              查看物流
            </el-button>
            <el-button 
              v-if="scope.row.status === 'shipping'"
              type="warning" 
              size="small" 
              @click="handleConfirmReceipt(scope.row)"
            >
              <el-icon><CircleCheck /></el-icon>
              确认收货
            </el-button>
            <el-button 
              v-if="canRefund(scope.row)"
              type="danger" 
              size="small" 
              @click="handleRefund(scope.row)"
            >
              申请退款
            </el-button>
          </template>
        </el-table-column>
      </el-table>
      
      <div class="pagination" v-if="orderList.length > 0">
        <el-pagination
          v-model:current-page="pagination.page"
          v-model:page-size="pagination.size"
          :page-sizes="[10, 20, 50]"
          :total="pagination.total"
          layout="total, sizes, prev, pager, next"
          @size-change="loadOrders"
          @current-change="loadOrders"
        />
      </div>
      
      <el-empty v-if="orderList.length === 0 && !loading" description="暂无订单" />
    </el-card>
    
    <!-- 订单详情对话框 -->
    <el-dialog v-model="detailVisible" title="订单详情" width="700px">
      <el-descriptions :column="2" border v-if="currentOrder">
        <el-descriptions-item label="订单号" :span="2">{{ currentOrder.orderNo }}</el-descriptions-item>
        <el-descriptions-item label="项目名称" :span="2">{{ currentOrder.projectTitle }}</el-descriptions-item>
        <el-descriptions-item label="单价">¥{{ currentOrder.unitPrice }}</el-descriptions-item>
        <el-descriptions-item label="数量">{{ currentOrder.quantity }}件</el-descriptions-item>
        <el-descriptions-item label="订单金额" :span="2">
          <span style="color: #f56c6c; font-weight: bold; font-size: 18px;">¥{{ currentOrder.totalAmount }}</span>
        </el-descriptions-item>
        <el-descriptions-item label="订单状态">
          <el-tag :type="getStatusType(currentOrder.status)">{{ getStatusText(currentOrder.status) }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="支付方式">{{ currentOrder.paymentMethod }}</el-descriptions-item>
        <el-descriptions-item label="支付时间" :span="2">{{ formatDateTime(currentOrder.paymentTime) }}</el-descriptions-item>
        <el-descriptions-item label="收货人">{{ currentOrder.userName }}</el-descriptions-item>
        <el-descriptions-item label="联系电话">{{ currentOrder.userPhone }}</el-descriptions-item>
        <el-descriptions-item label="收货地址" :span="2">{{ currentOrder.userAddress || '未填写' }}</el-descriptions-item>
        
        <!-- 物流信息 -->
        <template v-if="currentOrder.status === 'shipping' || currentOrder.status === 'completed'">
          <el-descriptions-item label="物流公司" :span="2">
            <span style="color: #409eff; font-weight: 500;">{{ currentOrder.logisticsCompany }}</span>
          </el-descriptions-item>
          <el-descriptions-item label="物流单号" :span="2">
            <span style="color: #409eff; font-weight: 500;">{{ currentOrder.logisticsNo }}</span>
          </el-descriptions-item>
          <el-descriptions-item label="发货时间" :span="2">
            {{ formatDateTime(currentOrder.shipTime) }}
          </el-descriptions-item>
        </template>
        
        <el-descriptions-item label="创建时间" :span="2">{{ formatDateTime(currentOrder.createTime) }}</el-descriptions-item>
        
        <el-descriptions-item label="退款原因" :span="2" v-if="currentOrder.refundReason">
          <el-alert :title="currentOrder.refundReason" type="warning" :closable="false" />
        </el-descriptions-item>
        <el-descriptions-item label="退款时间" :span="2" v-if="currentOrder.refundTime">
          {{ formatDateTime(currentOrder.refundTime) }}
        </el-descriptions-item>
      </el-descriptions>
      
      <template #footer>
        <el-button @click="detailVisible = false">关闭</el-button>
        <el-button type="primary" @click="viewProject(currentOrder.projectId)">查看项目</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '../../stores/user'
import { getMyOrders, getOrderDetail, applyOrderRefund, confirmOrderReceipt } from '../../api/order'
import { ElMessage, ElMessageBox } from 'element-plus'
import { formatDateTime } from '../../utils/date'
import { Van, CircleCheck } from '@element-plus/icons-vue'

const router = useRouter()

const loading = ref(false)
const detailVisible = ref(false)
const orderList = ref([])
const currentOrder = ref(null)
const statusFilter = ref('')

const pagination = reactive({
  page: 1,
  size: 10,
  total: 0
})

onMounted(() => {
  loadOrders()
})

async function loadOrders() {
  loading.value = true
  try {
    const res = await getMyOrders({
      page: pagination.page,
      size: pagination.size,
      status: statusFilter.value
    })
    orderList.value = res.data.list || []
    pagination.total = res.data.total || 0
  } catch (error) {
    console.error('加载失败:', error)
    ElMessage.error('加载订单列表失败')
  } finally {
    loading.value = false
  }
}

async function viewDetail(orderId) {
  try {
    const res = await getOrderDetail(orderId)
    currentOrder.value = res.data
    detailVisible.value = true
  } catch (error) {
    console.error('加载失败:', error)
    ElMessage.error('加载订单详情失败')
  }
}

function viewProject(projectId) {
  const userStore = useUserStore()
  if (userStore.userInfo?.role === 'admin') {
    // 管理员后台保持当前页跳转
    router.push(`/admin/project/${projectId}`)
  } else {
    // 前台用户新标签页打开
    const route = router.resolve(`/project/${projectId}`)
    window.open(route.href, '_blank')
  }
  detailVisible.value = false
}

function viewLogistics(order) {
  ElMessageBox.alert(
    `<div style="padding: 10px;">
      <p style="margin: 10px 0;"><strong>物流公司：</strong><span style="color: #409eff;">${order.logisticsCompany}</span></p>
      <p style="margin: 10px 0;"><strong>物流单号：</strong><span style="color: #409eff;">${order.logisticsNo}</span></p>
      <p style="margin: 10px 0;"><strong>发货时间：</strong>${formatDateTime(order.shipTime)}</p>
      <p style="margin: 10px 0; color: #909399;">请凭物流单号前往相应物流公司官网查询详细信息</p>
    </div>`,
    '物流信息',
    {
      dangerouslyUseHTMLString: true,
      confirmButtonText: '关闭'
    }
  )
}

function canRefund(order) {
  // 只有已支付且项目仍在众筹中的订单才能退款
  return order.status === 'paid'
}

async function handleRefund(order) {
  try {
    await ElMessageBox.confirm(
      `<div>
        <p><strong>订单号：</strong>${order.orderNo}</p>
        <p><strong>退款金额：</strong><span style="color: #f56c6c; font-size: 18px; font-weight: bold;">¥${order.totalAmount}</span></p>
        <p style="color: #e6a23c; margin-top: 10px;">⚠️ 退款后将减少项目众筹进度，请谨慎操作</p>
      </div>`,
      '确认退款',
      {
        dangerouslyUseHTMLString: true,
        confirmButtonText: '确认退款',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )
    
    // 调用退款API
    await applyOrderRefund(order.id)
    ElMessage.success('退款成功，已极速到账')
    await loadOrders()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('退款失败:', error)
      ElMessage.error('退款失败: ' + (error.message || '系统异常'))
    }
  }
}

async function handleConfirmReceipt(order) {
  try {
    await ElMessageBox.confirm(
      `<div>
        <p><strong>订单号：</strong>${order.orderNo}</p>
        <p><strong>项目名称：</strong>${order.projectTitle}</p>
        <p style="color: #67c23a; margin-top: 10px;">✓ 确认收到商品后，订单将标记为已完成</p>
      </div>`,
      '确认收货',
      {
        dangerouslyUseHTMLString: true,
        confirmButtonText: '确认收货',
        cancelButtonText: '取消',
        type: 'success'
      }
    )
    
    // 调用确认收货API
    await confirmOrderReceipt(order.id)
    ElMessage.success('确认收货成功，感谢您的支持！')
    await loadOrders()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('确认收货失败:', error)
      ElMessage.error('确认收货失败: ' + (error.message || '系统异常'))
    }
  }
}

function getStatusType(status) {
  const map = {
    'unpaid': 'info',
    'paid': 'success',
    'shipping': 'warning',
    'completed': 'success',
    'refunding': 'warning',
    'refunded': 'danger'
  }
  return map[status] || 'info'
}

function getStatusText(status) {
  const map = {
    'unpaid': '待支付',
    'paid': '已支付',
    'shipping': '待收货',
    'completed': '已完成',
    'refunding': '退款中',
    'refunded': '已退款'
  }
  return map[status] || status
}
</script>

<style scoped>
.my-orders-page { max-width: 1400px; margin: 0 auto; }
.card-header { display: flex; justify-content: space-between; align-items: center; }
.pagination { display: flex; justify-content: center; margin-top: 20px; }
</style>

