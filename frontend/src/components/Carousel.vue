<template>
  <div class="carousel-container">
    <el-carousel height="500px" :interval="5000">
      <el-carousel-item v-for="(item, index) in carouselItems" :key="index">
        <div class="carousel-item" :style="{ backgroundImage: `url(${item.image})` }">
          <div class="carousel-content">
            <h2>{{ item.title }}</h2>
            <p>{{ item.description }}</p>
            <el-button v-if="item.link" type="primary" size="large" @click="goTo(item.link)">
              {{ item.buttonText || '了解更多' }}
            </el-button>
          </div>
        </div>
      </el-carousel-item>
    </el-carousel>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'

const router = useRouter()

// 导入轮播图图片
import bannerImage1 from '../assets/images/首页轮播图1.png'
import bannerImage2 from '../assets/images/首页轮播图2.png'

// 轮播图数据
const carouselItems = ref([
  {
    image: bannerImage1,
    title: '让创意成为现实',
    description: '毕业季文创众筹平台，为每一个创意梦想助力',
    link: '/projects',
    buttonText: '发现项目'
  },
  {
    image: 'https://images.unsplash.com/photo-1541339907198-e08756dedf3f?w=1600&h=400&fit=crop',
    title: '分享你的故事',
    description: '记录毕业时光，定制专属纪念品',
    link: '/create-project',
    buttonText: '发起项目'
  },
  {
    image: bannerImage2,
    title: '支持你喜欢的创意',
    description: '每一份支持都是对创作者最大的鼓励',
    link: '/projects',
    buttonText: '浏览项目'
  }
])

const goTo = (path) => {
  router.push(path)
}
</script>

<style scoped>
.carousel-container {
  width: 100%;
  margin-bottom: 40px;
  border-radius: 8px;
  overflow: hidden;
}

.carousel-item {
  width: 100%;
  height: 100%;
  background-size: cover;
  background-position: center;
  position: relative;
  display: flex;
  align-items: center;
  justify-content: center;
}

.carousel-item::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.3);
}

.carousel-content {
  position: relative;
  z-index: 1;
  text-align: center;
  color: #fff;
  padding: 20px;
}

.carousel-content h2 {
  font-size: 48px;
  font-weight: 700;
  margin-bottom: 20px;
  text-shadow: 2px 2px 4px rgba(0, 0, 0, 0.5);
}

.carousel-content p {
  font-size: 20px;
  margin-bottom: 30px;
  text-shadow: 1px 1px 2px rgba(0, 0, 0, 0.5);
}

/* 响应式调整 */
@media (max-width: 1200px) {
  .carousel-container :deep(.el-carousel) {
    height: 450px !important;
  }
}

@media (max-width: 768px) {
  .carousel-container :deep(.el-carousel) {
    height: 350px !important;
  }
  
  .carousel-content h2 {
    font-size: 32px;
  }
  
  .carousel-content p {
    font-size: 16px;
  }
}

@media (max-width: 480px) {
  .carousel-container :deep(.el-carousel) {
    height: 280px !important;
  }
  
  .carousel-content h2 {
    font-size: 24px;
  }
  
  .carousel-content p {
    font-size: 14px;
  }
}
</style>

