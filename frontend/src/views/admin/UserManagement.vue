<template>
  <div class="user-management-page">
    <el-card class="search-card" shadow="never">
      <el-form :inline="true" :model="searchForm">
        <el-form-item label="关键词"><el-input v-model="searchForm.keyword" placeholder="搜索用户名/姓名" clearable style="width: 200px" @clear="handleSearch" /></el-form-item>
        <el-form-item label="角色">
          <el-select v-model="searchForm.role" placeholder="请选择角色" clearable style="width: 150px" @change="handleSearch">
            <el-option label="学生" value="student" /><el-option label="院系代表" value="department" /><el-option label="管理员" value="admin" />
          </el-select>
        </el-form-item>
        <el-form-item label="院系">
          <el-select v-model="searchForm.department" placeholder="请选择院系" clearable style="width: 180px" @change="handleSearch">
            <el-option label="信息技术与工程学院" value="信息技术与工程学院" /><el-option label="商学院" value="商学院" /><el-option label="外国语学院" value="外国语学院" /><el-option label="艺术学院" value="艺术学院" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" icon="Search" @click="handleSearch">搜索</el-button>
          <el-button icon="Refresh" @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>
    
    <el-card>
      <template #header><div class="card-header"><span>用户列表（共{{ pagination.total }}人）</span></div></template>
      
      <el-table :data="userList" v-loading="loading">
        <el-table-column type="index" label="#" width="60" />
        <el-table-column prop="username" label="用户名" width="150" />
        <el-table-column prop="realName" label="真实姓名" width="120" />
        <el-table-column prop="role" label="角色" width="120" align="center">
          <template #default="scope"><el-tag :type="getRoleType(scope.row.role)">{{ getRoleText(scope.row.role) }}</el-tag></template>
        </el-table-column>
        <el-table-column prop="department" label="院系" width="180" />
        <el-table-column prop="grade" label="年级" width="100" align="center">
          <template #default="scope">{{ scope.row.grade ? scope.row.grade + '级' : '-' }}</template>
        </el-table-column>
        <el-table-column prop="phone" label="手机号" width="130" />
        <el-table-column prop="createTime" label="注册时间" width="180" align="center">
          <template #default="scope">{{ formatDateTime(scope.row.createTime) }}</template>
        </el-table-column>
        <el-table-column label="操作" min-width="240" fixed="right">
          <template #default="scope">
            <el-button type="primary" size="small" @click="viewUser(scope.row)">查看</el-button>
            <el-button type="warning" size="small" @click="showResetPasswordDialog(scope.row)">重置密码</el-button>
            <el-button v-if="scope.row.role !== 'admin'" type="danger" size="small" @click="deleteUser(scope.row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
      
      <el-empty v-if="!loading && userList.length === 0" description="暂无用户" />
      
      <div class="pagination" v-if="userList.length > 0">
        <el-pagination v-model:current-page="pagination.page" v-model:page-size="pagination.size" :page-sizes="[10, 20, 50, 100]" :total="pagination.total" layout="total, sizes, prev, pager, next" @size-change="loadUsers" @current-change="loadUsers" />
      </div>
    </el-card>
    
    <el-dialog v-model="detailDialogVisible" title="用户详情" width="600px">
      <el-descriptions v-if="currentUser" :column="2" border>
        <el-descriptions-item label="用户名">{{ currentUser.username }}</el-descriptions-item>
        <el-descriptions-item label="真实姓名">{{ currentUser.realName }}</el-descriptions-item>
        <el-descriptions-item label="角色"><el-tag :type="getRoleType(currentUser.role)">{{ getRoleText(currentUser.role) }}</el-tag></el-descriptions-item>
        <el-descriptions-item label="年级">{{ currentUser.grade ? currentUser.grade + '级' : '-' }}</el-descriptions-item>
        <el-descriptions-item label="院系" :span="2">{{ currentUser.department }}</el-descriptions-item>
        <el-descriptions-item label="手机号" :span="2">{{ currentUser.phone }}</el-descriptions-item>
        <el-descriptions-item label="注册时间" :span="2">{{ formatDateTime(currentUser.createTime) }}</el-descriptions-item>
      </el-descriptions>
    </el-dialog>
    
    <!-- 重置密码对话框 -->
    <el-dialog v-model="resetPasswordDialogVisible" title="重置用户密码" width="500px">
      <el-alert type="warning" :closable="false" style="margin-bottom: 20px">
        <template #default>
          <div>将为用户 <strong>{{ resetPasswordUser?.realName }}({{ resetPasswordUser?.username }})</strong> 重置密码</div>
        </template>
      </el-alert>
      <el-form :model="resetPasswordForm" :rules="resetPasswordRules" ref="resetPasswordFormRef" label-width="100px">
        <el-form-item label="新密码" prop="newPassword">
          <el-input v-model="resetPasswordForm.newPassword" type="password" show-password placeholder="请输入新密码（至少6位）" />
        </el-form-item>
        <el-form-item label="确认密码" prop="confirmPassword">
          <el-input v-model="resetPasswordForm.confirmPassword" type="password" show-password placeholder="请再次输入新密码" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="resetPasswordDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleResetPassword" :loading="resetPasswordLoading">确认重置</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { getUserList, resetUserPassword } from '../../api/user'
import { ElMessage, ElMessageBox } from 'element-plus'
import { formatDateTime } from '../../utils/date'

const loading = ref(false)
const userList = ref([])
const detailDialogVisible = ref(false)
const currentUser = ref(null)
const searchForm = reactive({ keyword: '', role: '', department: '' })
const pagination = reactive({ page: 1, size: 10, total: 0 })

// 重置密码相关
const resetPasswordDialogVisible = ref(false)
const resetPasswordFormRef = ref(null)
const resetPasswordLoading = ref(false)
const resetPasswordUser = ref(null)
const resetPasswordForm = reactive({
  newPassword: '',
  confirmPassword: ''
})

const resetPasswordRules = {
  newPassword: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    { min: 6, message: '密码长度至少6位', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请确认新密码', trigger: 'blur' },
    { validator: (rule, value, callback) => {
      if (value !== resetPasswordForm.newPassword) {
        callback(new Error('两次密码不一致'))
      } else {
        callback()
      }
    }, trigger: 'blur' }
  ]
}

onMounted(() => { loadUsers() })

async function loadUsers() {
  loading.value = true
  try {
    const res = await getUserList({ page: pagination.page, size: pagination.size, ...searchForm })
    userList.value = res.data.list || []
    pagination.total = res.data.total || 0
  } catch (error) {
    console.error('加载失败:', error)
    ElMessage.error('加载失败')
  } finally {
    loading.value = false
  }
}

function handleSearch() { pagination.page = 1; loadUsers() }
function handleReset() { searchForm.keyword = ''; searchForm.role = ''; searchForm.department = ''; pagination.page = 1; loadUsers() }
function viewUser(user) { currentUser.value = user; detailDialogVisible.value = true }

// 显示重置密码对话框
function showResetPasswordDialog(user) {
  resetPasswordUser.value = user
  resetPasswordForm.newPassword = ''
  resetPasswordForm.confirmPassword = ''
  resetPasswordDialogVisible.value = true
}

// 处理重置密码
async function handleResetPassword() {
  if (!resetPasswordFormRef.value) return
  
  await resetPasswordFormRef.value.validate(async (valid) => {
    if (!valid) return
    
    resetPasswordLoading.value = true
    try {
      await resetUserPassword(resetPasswordUser.value.id, resetPasswordForm.newPassword)
      ElMessage.success('密码重置成功')
      resetPasswordDialogVisible.value = false
    } catch (error) {
      console.error('重置密码失败:', error)
    } finally {
      resetPasswordLoading.value = false
    }
  })
}

async function deleteUser(user) {
  try {
    await ElMessageBox.confirm(`确定删除用户"${user.realName}(${user.username})"吗？`, '确认删除', { type: 'warning' })
    ElMessage.success('删除成功')
    loadUsers()
  } catch (error) {
    if (error !== 'cancel') console.error('删除失败:', error)
  }
}

function getRoleType(role) {
  const map = { 'admin': 'danger', 'department': 'warning', 'student': 'primary' }
  return map[role] || 'info'
}

function getRoleText(role) {
  const map = { 'admin': '管理员', 'department': '院系代表', 'student': '学生' }
  return map[role] || role
}
</script>

<style scoped>
.user-management-page { max-width: 1400px; margin: 0 auto; }
.search-card { margin-bottom: 20px; }
.card-header { display: flex; justify-content: space-between; align-items: center; }
.user-cell { display: flex; align-items: center; gap: 10px; }
.pagination { display: flex; justify-content: center; margin-top: 20px; }
</style>
