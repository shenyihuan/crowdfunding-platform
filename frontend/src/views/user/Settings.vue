<template>
  <div class="settings-page">
    <el-card>
      <template #header>
        <h2>账户设置</h2>
      </template>
      
      <el-tabs v-model="activeTab">
        <!-- 修改密码 -->
        <el-tab-pane label="修改密码" name="password">
          <el-form
            ref="passwordFormRef"
            :model="passwordForm"
            :rules="passwordRules"
            label-width="120px"
            class="password-form"
          >
            <el-form-item label="当前密码" prop="oldPassword">
              <el-input
                v-model="passwordForm.oldPassword"
                type="password"
                placeholder="请输入当前密码"
                show-password
              />
            </el-form-item>
            
            <el-form-item label="新密码" prop="newPassword">
              <el-input
                v-model="passwordForm.newPassword"
                type="password"
                placeholder="请输入新密码（6-20位）"
                show-password
              />
            </el-form-item>
            
            <el-form-item label="确认新密码" prop="confirmPassword">
              <el-input
                v-model="passwordForm.confirmPassword"
                type="password"
                placeholder="请再次输入新密码"
                show-password
              />
            </el-form-item>
            
            <el-form-item>
              <el-button type="primary" @click="handleChangePassword" :loading="loading">
                修改密码
              </el-button>
              <el-button @click="resetPasswordForm">重置</el-button>
            </el-form-item>
          </el-form>
        </el-tab-pane>
        
        <!-- 地址管理 -->
        <el-tab-pane label="地址管理" name="address">
          <el-form
            ref="addressFormRef"
            :model="addressForm"
            label-width="120px"
            class="address-form"
          >
            <el-form-item label="收货地址">
              <el-input
                v-model="addressForm.address"
                type="textarea"
                :rows="4"
                placeholder="请输入详细的收货地址"
                maxlength="200"
                show-word-limit
              />
            </el-form-item>
            
            <el-form-item>
              <el-button type="primary" @click="handleSaveAddress" :loading="loading">
                保存地址
              </el-button>
            </el-form-item>
          </el-form>
        </el-tab-pane>
      </el-tabs>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useUserStore } from '../../stores/user'
import { updateUserInfo } from '../../api/user'
import { ElMessage } from 'element-plus'

const userStore = useUserStore()

const activeTab = ref('password')
const loading = ref(false)
const passwordFormRef = ref(null)
const addressFormRef = ref(null)

const passwordForm = reactive({
  oldPassword: '',
  newPassword: '',
  confirmPassword: ''
})

const addressForm = reactive({
  address: ''
})

// 密码验证规则
const passwordRules = {
  oldPassword: [
    { required: true, message: '请输入当前密码', trigger: 'blur' }
  ],
  newPassword: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    { min: 6, max: 20, message: '密码长度为6-20位', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请再次输入新密码', trigger: 'blur' },
    {
      validator: (rule, value, callback) => {
        if (value !== passwordForm.newPassword) {
          callback(new Error('两次输入的密码不一致'))
        } else {
          callback()
        }
      },
      trigger: 'blur'
    }
  ]
}

onMounted(() => {
  // 加载用户地址信息
  addressForm.address = userStore.userInfo?.address || ''
})

// 修改密码
const handleChangePassword = async () => {
  try {
    await passwordFormRef.value.validate()
    
    loading.value = true
    
    // 这里应该调用修改密码的API
    // 目前简化处理，直接更新用户信息
    await updateUserInfo({
      password: passwordForm.newPassword
    })
    
    ElMessage.success('密码修改成功，请重新登录')
    
    // 重置表单
    resetPasswordForm()
    
    // 退出登录
    setTimeout(() => {
      userStore.logout()
      window.location.href = '/login'
    }, 1500)
    
  } catch (error) {
    if (error !== false) {
      console.error('修改密码失败:', error)
      ElMessage.error('修改密码失败：' + (error.message || '系统异常'))
    }
  } finally {
    loading.value = false
  }
}

// 重置密码表单
const resetPasswordForm = () => {
  passwordForm.oldPassword = ''
  passwordForm.newPassword = ''
  passwordForm.confirmPassword = ''
  passwordFormRef.value?.clearValidate()
}

// 保存地址
const handleSaveAddress = async () => {
  loading.value = true
  try {
    await updateUserInfo({
      address: addressForm.address
    })
    
    // 更新store中的用户信息
    userStore.updateUserInfo({
      address: addressForm.address
    })
    
    ElMessage.success('地址保存成功')
  } catch (error) {
    console.error('保存地址失败:', error)
    ElMessage.error('保存地址失败：' + (error.message || '系统异常'))
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.settings-page {
  max-width: 800px;
  margin: 0 auto;
}

.password-form,
.address-form {
  max-width: 500px;
  margin-top: 20px;
}

h2 {
  margin: 0;
  font-size: 20px;
  font-weight: 600;
}
</style>

