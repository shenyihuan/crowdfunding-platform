<template>
  <div class="profile-page">
    <el-card>
      <template #header>
        <h2>个人资料</h2>
      </template>
      
      <div class="profile-content">
        <!-- 头像上传区域 -->
        <div class="avatar-section">
          <AvatarUpload
            v-model="userForm.avatar"
            :default-text="userForm.realName?.charAt(0) || '用'"
            :size="120"
            @success="handleAvatarSuccess"
          />
        </div>
        
        <!-- 基本信息表单 -->
        <el-form
          ref="formRef"
          :model="userForm"
          :rules="formRules"
          label-width="100px"
          class="user-form"
        >
          <el-form-item label="真实姓名" prop="realName">
            <el-input v-model="userForm.realName" placeholder="请输入真实姓名" />
          </el-form-item>
          
          <el-form-item label="学号/工号">
            <el-input v-model="userForm.username" disabled />
          </el-form-item>
          
          <el-form-item label="角色">
            <el-tag :type="getRoleType(userForm.role)">{{ getRoleText(userForm.role) }}</el-tag>
          </el-form-item>
          
          <el-form-item label="院系" prop="department">
            <el-input v-model="userForm.department" placeholder="请输入院系" />
          </el-form-item>
          
          <el-form-item label="年级" prop="grade">
            <el-input v-model="userForm.grade" placeholder="请输入年级，如：2021级" />
          </el-form-item>
          
          <el-form-item label="手机号" prop="phone">
            <el-input v-model="userForm.phone" placeholder="请输入手机号" />
          </el-form-item>
          
          <el-form-item label="收货地址" prop="address">
            <el-input
              v-model="userForm.address"
              type="textarea"
              :rows="3"
              placeholder="请输入详细的收货地址"
              maxlength="200"
              show-word-limit
            />
          </el-form-item>
          
          <el-form-item>
            <el-button type="primary" @click="handleSave" :loading="loading">
              保存修改
            </el-button>
            <el-button @click="handleReset">重置</el-button>
          </el-form-item>
        </el-form>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useUserStore } from '../../stores/user'
import { updateUserInfo, getUserInfo } from '../../api/user'
import { ElMessage } from 'element-plus'
import AvatarUpload from '../../components/AvatarUpload.vue'

const userStore = useUserStore()
const loading = ref(false)
const formRef = ref(null)

const userForm = reactive({
  avatar: '',
  realName: '',
  username: '',
  role: '',
  department: '',
  grade: '',
  phone: '',
  address: ''
})

const formRules = {
  realName: [
    { required: true, message: '请输入真实姓名', trigger: 'blur' }
  ],
  phone: [
    { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号', trigger: 'blur' }
  ]
}

onMounted(() => {
  loadUserInfo()
})

// 加载用户信息
const loadUserInfo = async () => {
  try {
    const res = await getUserInfo()
    const userInfo = res.data
    
    console.log('从API加载用户信息:', userInfo)
    console.log('用户头像:', userInfo.avatar)
    
    // 先更新store，确保localStorage也更新
    userStore.updateUserInfo(userInfo)
    
    // 然后更新表单
    Object.assign(userForm, {
      avatar: userInfo.avatar || '',
      realName: userInfo.realName || '',
      username: userInfo.username || '',
      role: userInfo.role || '',
      department: userInfo.department || '',
      grade: userInfo.grade || '',
      phone: userInfo.phone || '',
      address: userInfo.address || ''
    })
    
    console.log('表单头像字段:', userForm.avatar)
  } catch (error) {
    console.error('加载用户信息失败:', error)
    // 如果加载失败，使用store中的信息
    const userInfo = userStore.userInfo
    if (userInfo) {
      console.log('从store加载用户信息:', userInfo)
      Object.assign(userForm, {
        avatar: userInfo.avatar || '',
        realName: userInfo.realName || '',
        username: userInfo.username || '',
        role: userInfo.role || '',
        department: userInfo.department || '',
        grade: userInfo.grade || '',
        phone: userInfo.phone || '',
        address: userInfo.address || ''
      })
    }
  }
}

// 头像上传成功
const handleAvatarSuccess = async (avatarUrl) => {
  try {
    console.log('头像上传成功，URL:', avatarUrl)
    
    // 1. 立即保存头像到服务器
    await updateUserInfo({ avatar: avatarUrl })
    console.log('头像已保存到数据库')
    
    // 2. 重新从服务器获取最新用户信息，确保数据一致性
    const res = await getUserInfo()
    console.log('重新获取用户信息:', res.data)
    
    // 3. 更新store和localStorage（使用完整的用户信息）
    userStore.updateUserInfo(res.data)
    
    // 4. 更新表单显示
    userForm.avatar = res.data.avatar || avatarUrl
    
    ElMessage.success('头像更新成功')
  } catch (error) {
    console.error('保存头像失败:', error)
    ElMessage.error('保存头像失败：' + (error.message || '系统异常'))
  }
}

// 保存用户信息
const handleSave = async () => {
  try {
    await formRef.value.validate()
    
    loading.value = true
    
    await updateUserInfo({
      realName: userForm.realName,
      department: userForm.department,
      grade: userForm.grade,
      phone: userForm.phone,
      address: userForm.address
    })
    
    // 更新store中的用户信息
    userStore.updateUserInfo({
      realName: userForm.realName,
      department: userForm.department,
      grade: userForm.grade,
      phone: userForm.phone,
      address: userForm.address
    })
    
    ElMessage.success('保存成功')
  } catch (error) {
    if (error !== false) {
      console.error('保存失败:', error)
      ElMessage.error('保存失败：' + (error.message || '系统异常'))
    }
  } finally {
    loading.value = false
  }
}

// 重置表单
const handleReset = () => {
  loadUserInfo()
}

// 获取角色类型
const getRoleType = (role) => {
  const map = {
    'student': 'primary',
    'department': 'success',
    'admin': 'danger'
  }
  return map[role] || 'info'
}

// 获取角色文本
const getRoleText = (role) => {
  const map = {
    'student': '学生',
    'department': '院系代表',
    'admin': '管理员'
  }
  return map[role] || role
}
</script>

<style scoped>
.profile-page {
  max-width: 900px;
  margin: 0 auto;
}

h2 {
  margin: 0;
  font-size: 20px;
  font-weight: 600;
}

.profile-content {
  display: flex;
  gap: 40px;
}

.avatar-section {
  flex-shrink: 0;
  display: flex;
  flex-direction: column;
  align-items: center;
  padding-top: 20px;
}

.user-form {
  flex: 1;
  max-width: 500px;
}

@media (max-width: 768px) {
  .profile-content {
    flex-direction: column;
    align-items: center;
  }
  
  .user-form {
    width: 100%;
  }
}
</style>
