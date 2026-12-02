<template>
  <div class="create-project-page">
    <el-row :gutter="20">
      <el-col :span="24">
        <el-card class="form-card">
          <template #header>
            <div class="card-header">
              <span>📝 发起项目</span>
              <el-tag type="warning">提交后等待管理员审核</el-tag>
            </div>
          </template>
          
          <el-form
            ref="projectFormRef"
            :model="projectForm"
            :rules="projectRules"
            label-width="120px"
            class="project-form"
          >
            <el-form-item label="项目名称" prop="title">
              <el-input
                v-model="projectForm.title"
                placeholder="请输入项目名称（例如：2025届信息学院毕业T恤）"
                maxlength="50"
                show-word-limit
                clearable
              />
            </el-form-item>
            
            <el-form-item label="项目描述" prop="description">
              <el-input
                v-model="projectForm.description"
                type="textarea"
                :rows="4"
                placeholder="请详细描述您的项目创意、产品特色、使用场景等"
                maxlength="500"
                show-word-limit
              />
            </el-form-item>
            
            <el-form-item label="设计图" prop="designImg">
              <el-upload
                ref="uploadRef"
                class="design-uploader"
                :action="uploadUrl"
                :headers="uploadHeaders"
                :show-file-list="false"
                :auto-upload="false"
                :on-change="handleFileChange"
                accept="image/*"
              >
                <img v-if="previewUrl" :src="previewUrl" class="design-image" />
                <div v-else class="upload-placeholder">
                  <el-icon class="upload-icon"><Plus /></el-icon>
                  <div class="upload-text">点击选择设计图</div>
                  <div class="upload-tip">支持jpg、png格式，大小不超过5MB</div>
                </div>
              </el-upload>
            </el-form-item>
            
            <el-row :gutter="20">
              <el-col :span="12">
                <el-form-item label="单价" prop="unitPrice">
                  <el-input-number
                    v-model="projectForm.unitPrice"
                    :min="1"
                    :max="10000"
                    :precision="2"
                    :step="10"
                    style="width: 100%"
                  />
                  <span class="unit-text">元/件</span>
                </el-form-item>
              </el-col>
              
              <el-col :span="12">
                <el-form-item label="最低成团人数" prop="minSupporters">
                  <el-input-number
                    v-model="projectForm.minSupporters"
                    :min="10"
                    :max="1000"
                    :step="10"
                    style="width: 100%"
                  />
                  <span class="unit-text">人</span>
                </el-form-item>
              </el-col>
            </el-row>
            
            <el-form-item label="众筹周期" prop="crowdfundingDays">
              <el-select
                v-model="projectForm.crowdfundingDays"
                placeholder="请选择众筹周期"
                style="width: 100%"
              >
                <el-option label="15天" :value="15" />
                <el-option label="20天" :value="20" />
                <el-option label="25天" :value="25" />
                <el-option label="30天" :value="30" />
              </el-select>
            </el-form-item>
            
            <el-form-item label="目标金额">
              <el-input
                :value="targetAmount"
                disabled
                style="width: 100%"
              >
                <template #append>元</template>
              </el-input>
              <div class="calc-tip">
                目标金额 = 单价 × 最低成团人数 = {{ projectForm.unitPrice }} × {{ projectForm.minSupporters }} = {{ targetAmount }} 元
              </div>
            </el-form-item>
            
            <el-divider />
            
            <el-form-item>
              <el-button type="primary" size="large" @click="handleSubmit" :loading="submitLoading">
                提交审核
              </el-button>
              <el-button size="large" @click="handleReset">重置</el-button>
              <el-button size="large" @click="goBack">取消</el-button>
            </el-form-item>
          </el-form>
        </el-card>
      </el-col>
    </el-row>
    
    <el-row :gutter="20" style="margin-top: 20px;">
      <el-col :span="24">
        <!-- 提示信息 -->
        <el-card class="tips-card">
          <template #header>
            <span>💡 发起项目须知</span>
          </template>
          <ul class="tips-list">
            <li>项目提交后需要管理员审核，审核通过后才会开始众筹</li>
            <li>请确保设计图清晰，文字描述详细准确</li>
            <li>单价需要合理，建议参考市场定制价格</li>
            <li>最低成团人数应根据实际产能设置，建议10-100人</li>
            <li>众筹周期为15-30天，到期后系统自动判定成功或失败</li>
            <li>众筹成功后，请及时更新项目进度</li>
          </ul>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, reactive, computed } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '../../stores/user'
import { createProject } from '../../api/project'
import { ElMessage } from 'element-plus'
import { API_BASE_URL, getFileURL } from '../../config'

const router = useRouter()
const userStore = useUserStore()

const projectFormRef = ref(null)
const uploadRef = ref(null)
const submitLoading = ref(false)
const uploadedFile = ref(null)
const previewUrl = ref('')

// 上传配置
const uploadUrl = '/api/file/upload'
const uploadHeaders = computed(() => {
  const token = localStorage.getItem('token')
  return {
    'Authorization': token ? `Bearer ${token}` : ''
  }
})

// 表单数据
const projectForm = reactive({
  title: '',
  description: '',
  designImg: '',
  unitPrice: 50,
  minSupporters: 50,
  crowdfundingDays: 20
})

// 计算目标金额
const targetAmount = computed(() => {
  return (projectForm.unitPrice * projectForm.minSupporters).toFixed(2)
})

// 表单验证规则
const projectRules = {
  title: [
    { required: true, message: '请输入项目名称', trigger: 'blur' },
    { min: 5, max: 50, message: '项目名称长度在5-50个字符', trigger: 'blur' }
  ],
  description: [
    { required: true, message: '请输入项目描述', trigger: 'blur' },
    { min: 20, max: 500, message: '项目描述长度在20-500个字符', trigger: 'blur' }
  ],
  designImg: [
    { required: true, message: '请上传设计图', trigger: 'change' }
  ],
  unitPrice: [
    { required: true, message: '请输入单价', trigger: 'change' },
    { type: 'number', min: 1, max: 10000, message: '单价范围1-10000元', trigger: 'change' }
  ],
  minSupporters: [
    { required: true, message: '请输入最低成团人数', trigger: 'change' },
    { type: 'number', min: 10, max: 1000, message: '最低成团人数范围10-1000人', trigger: 'change' }
  ],
  crowdfundingDays: [
    { required: true, message: '请选择众筹周期', trigger: 'change' }
  ]
}

// 文件选择改变（预览图片，不上传）
function handleFileChange(file) {
  const isImage = file.raw.type.startsWith('image/')
  const isLt5M = file.raw.size / 1024 / 1024 < 5

  if (!isImage) {
    ElMessage.error('只能上传图片文件')
    uploadRef.value.clearFiles()
    return
  }
  if (!isLt5M) {
    ElMessage.error('图片大小不能超过5MB')
    uploadRef.value.clearFiles()
    return
  }
  
  // 保存文件对象
  uploadedFile.value = file.raw
  
  // 生成预览URL
  previewUrl.value = URL.createObjectURL(file.raw)
  
  // 标记表单已有图片
  projectForm.designImg = 'pending_upload'
  
  ElMessage.success('图片已选择，提交时将上传')
}

// 实际上传文件
async function uploadFile() {
  if (!uploadedFile.value) {
    return null
  }
  
  const formData = new FormData()
  formData.append('file', uploadedFile.value)
  
  try {
    const token = localStorage.getItem('token')
    const response = await fetch(`${API_BASE_URL}/file/upload`, {
      method: 'POST',
      headers: {
        'Authorization': `Bearer ${token}`
      },
      body: formData
    })
    
    const result = await response.json()
    
    if (result.code === 200) {
      const fileUrl = result.data.fileUrl || result.data.url || result.data
      return fileUrl
    } else {
      throw new Error(result.message || '上传失败')
    }
  } catch (error) {
    console.error('上传文件失败:', error)
    throw error
  }
}

// 获取图片完整URL
function getImageUrl(url) {
  if (!url) return ''
  return getFileURL(url)
}

// 提交表单
async function handleSubmit() {
  if (!projectFormRef.value) return
  
  await projectFormRef.value.validate(async (valid) => {
    if (valid) {
      submitLoading.value = true
      try {
        // 先上传图片
        let imageUrl = projectForm.designImg
        if (uploadedFile.value) {
          ElMessage.info('正在上传图片...')
          imageUrl = await uploadFile()
          if (!imageUrl) {
            throw new Error('图片上传失败')
          }
          ElMessage.success('图片上传成功')
        }
        
        // 计算开始和结束时间
        const startTime = new Date()
        const endTime = new Date(startTime.getTime() + projectForm.crowdfundingDays * 24 * 60 * 60 * 1000)
        
        const data = {
          title: projectForm.title,
          description: projectForm.description,
          designImg: String(imageUrl),  // 使用上传后的URL
          unitPrice: projectForm.unitPrice,
          minSupporters: projectForm.minSupporters,
          crowdfundingDays: projectForm.crowdfundingDays,
          targetAmount: parseFloat(targetAmount.value),
          startTime: startTime.toISOString(),
          endTime: endTime.toISOString()
        }
        
        console.log('提交的数据:', data)
        
        await createProject(data)
        ElMessage.success('提交成功，请等待管理员审核')
        
        // 跳转到我的项目页（根据用户角色判断）
        setTimeout(() => {
          const userStore = useUserStore()
          if (userStore.userInfo?.role === 'admin') {
            router.push('/admin/my-projects')
          } else {
            router.push('/user/projects')
          }
        }, 1500)
      } catch (error) {
        console.error('提交失败:', error)
        console.error('错误详情:', error.response)
        ElMessage.error(error.message || '提交失败，请稍后重试')
      } finally {
        submitLoading.value = false
      }
    } else {
      ElMessage.warning('请完整填写表单')
    }
  })
}

// 重置表单
function handleReset() {
  if (projectFormRef.value) {
    projectFormRef.value.resetFields()
  }
  // 清理上传相关数据
  uploadedFile.value = null
  previewUrl.value = ''
  projectForm.designImg = ''
  if (uploadRef.value) {
    uploadRef.value.clearFiles()
  }
}

// 返回
function goBack() {
  router.back()
}
</script>

<style scoped>
.create-project-page {
  max-width: 1400px;
  margin: 0 auto;
}

.form-card {
  margin-bottom: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-size: 16px;
  font-weight: 600;
}

.project-form {
  padding: 20px 0;
}

.unit-text {
  margin-left: 10px;
  color: #909399;
  font-size: 14px;
}

.calc-tip {
  margin-top: 8px;
  font-size: 12px;
  color: #909399;
}

.design-uploader {
  width: 100%;
}

.design-uploader :deep(.el-upload) {
  width: 100%;
  border: 1px dashed #d9d9d9;
  border-radius: 6px;
  cursor: pointer;
  position: relative;
  overflow: hidden;
  transition: all 0.3s;
}

.design-uploader :deep(.el-upload:hover) {
  border-color: #409eff;
}

.design-image {
  width: 100%;
  max-height: 400px;
  object-fit: contain;
  display: block;
}

.upload-placeholder {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 60px 20px;
  background: #fafafa;
}

.upload-icon {
  font-size: 48px;
  color: #8c939d;
  margin-bottom: 16px;
}

.upload-text {
  font-size: 16px;
  color: #606266;
  margin-bottom: 8px;
}

.upload-tip {
  font-size: 12px;
  color: #909399;
}

.tips-card {
  background: #f0f9ff;
  border-color: #91d5ff;
  position: sticky;
  top: 20px;
}

.tips-list {
  margin: 0;
  padding-left: 20px;
  line-height: 1.8;
  color: #606266;
}

.tips-list li {
  margin-bottom: 8px;
}
</style>
