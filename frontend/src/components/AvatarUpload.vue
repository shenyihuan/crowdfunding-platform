<template>
  <div class="avatar-upload">
    <el-upload
      class="avatar-uploader"
      :show-file-list="false"
      :before-upload="beforeUpload"
      :http-request="handleUpload"
      accept="image/*"
    >
      <el-avatar :size="size" :src="displayAvatar" class="avatar-image">
        <template v-if="!displayAvatar">
          {{ defaultText }}
        </template>
      </el-avatar>
      <div class="avatar-overlay">
        <el-icon class="avatar-icon"><Camera /></el-icon>
        <span>更换头像</span>
      </div>
    </el-upload>
    <p v-if="showTip" class="avatar-tip">点击头像上传新头像（支持jpg/png，不超过2MB）</p>
  </div>
</template>

<script setup>
import { ref, computed } from 'vue'
import { ElMessage } from 'element-plus'
import { Camera } from '@element-plus/icons-vue'
import { uploadAvatar } from '../api/file'
import { getFileURL } from '../config'

const props = defineProps({
  modelValue: {
    type: String,
    default: ''
  },
  defaultText: {
    type: String,
    default: '头像'
  },
  size: {
    type: Number,
    default: 120
  },
  showTip: {
    type: Boolean,
    default: true
  }
})

const emit = defineEmits(['update:modelValue', 'success'])

// 显示的头像URL
const displayAvatar = computed(() => {
  if (props.modelValue) {
    return getFileURL(props.modelValue)
  }
  return ''
})

// 上传前验证
const beforeUpload = (file) => {
  const isImage = file.type.startsWith('image/')
  const isLt2M = file.size / 1024 / 1024 < 2

  if (!isImage) {
    ElMessage.error('只能上传图片文件！')
    return false
  }
  if (!isLt2M) {
    ElMessage.error('图片大小不能超过 2MB！')
    return false
  }
  return true
}

// 自定义上传
const handleUpload = async (options) => {
  try {
    const res = await uploadAvatar(options.file)
    
    if (res.code === 200) {
      // 参考项目图片上传逻辑，获取真实的URL路径
      const avatarUrl = res.data?.fileUrl || res.data?.url || res.data
      console.log('上传返回的数据:', res.data)
      console.log('解析出的URL:', avatarUrl)
      
      emit('update:modelValue', avatarUrl)
      emit('success', avatarUrl)
      ElMessage.success('头像上传成功')
    } else {
      ElMessage.error(res.message || '上传失败')
    }
  } catch (error) {
    console.error('上传头像失败:', error)
    ElMessage.error('上传失败：' + (error.message || '系统异常'))
  }
}
</script>

<style scoped>
.avatar-upload {
  display: inline-block;
}

.avatar-uploader {
  position: relative;
  display: inline-block;
  cursor: pointer;
}

.avatar-image {
  display: block;
  border: 2px solid #dcdfe6;
  transition: all 0.3s;
}

.avatar-uploader:hover .avatar-image {
  border-color: #409eff;
}

.avatar-overlay {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  background-color: rgba(0, 0, 0, 0.6);
  border-radius: 50%;
  opacity: 0;
  transition: opacity 0.3s;
  color: #fff;
  font-size: 14px;
}

.avatar-uploader:hover .avatar-overlay {
  opacity: 1;
}

.avatar-icon {
  font-size: 24px;
  margin-bottom: 5px;
}

.avatar-tip {
  margin-top: 10px;
  font-size: 12px;
  color: #909399;
  text-align: center;
}
</style>

