<template>
  <div class="book-detail" v-if="book">
    <div class="app-card">
      <el-row :gutter="40">
        <el-col :xs="24" :md="8">
          <div class="book-cover">
            <el-image
              :src="book.coverImage"
              fit="cover"
              class="cover-img"
              referrer-policy="no-referrer"
            >
              <template #error>
                <div class="cover-placeholder">
                  <el-icon size="64"><Reading /></el-icon>
                </div>
              </template>
            </el-image>
          </div>
        </el-col>
        <el-col :xs="24" :md="16">
          <div class="book-info">
            <h1 class="book-title">{{ book.title }}</h1>
            <div class="book-meta">
              <div class="meta-item">
                <span class="meta-label">作者：</span>
                <span class="meta-value">{{ book.author || '未知' }}</span>
              </div>
              <div class="meta-item">
                <span class="meta-label">出版社：</span>
                <span class="meta-value">{{ book.publisher || '未知' }}</span>
              </div>
              <div class="meta-item">
                <span class="meta-label">ISBN：</span>
                <span class="meta-value">{{ book.isbn || '未知' }}</span>
              </div>
              <div class="meta-item">
                <span class="meta-label">分类：</span>
                <el-tag>{{ book.categoryName || '未分类' }}</el-tag>
              </div>
              <div class="meta-item">
                <span class="meta-label">出版日期：</span>
                <span class="meta-value">{{ book.publishDate || '未知' }}</span>
              </div>
              <div class="meta-item">
                <span class="meta-label">定价：</span>
                <span class="meta-value price">¥{{ book.price || 0 }}</span>
              </div>
            </div>
            
            <el-divider />
            
            <div class="stock-info">
              <div class="stock-item">
                <span class="stock-label">总库存</span>
                <span class="stock-value">{{ book.totalStock }}</span>
              </div>
              <div class="stock-item available">
                <span class="stock-label">可借数量</span>
                <span class="stock-value">{{ book.availableStock }}</span>
              </div>
              <div class="stock-item borrowed">
                <span class="stock-label">已借出</span>
                <span class="stock-value">{{ book.totalStock - book.availableStock }}</span>
              </div>
            </div>
            
            <div class="book-actions">
              <el-button type="primary" size="large" @click="handleBorrow" :disabled="book.availableStock <= 0 || !userStore.isLoggedIn">
                <el-icon><Reading /></el-icon>
                {{ book.availableStock > 0 ? '立即借阅' : '暂无库存' }}
              </el-button>
              <el-button size="large" @click="$router.back()">
                <el-icon><Back /></el-icon>
                返回列表
              </el-button>
            </div>
          </div>
        </el-col>
      </el-row>
      
      <el-divider />
      
      <div class="book-description">
        <h3 class="section-title">图书简介</h3>
        <p class="description-text">{{ book.description || '暂无简介' }}</p>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { getBook } from '@/api/book'
import { borrowBook } from '@/api/borrow'
import { useUserStore } from '@/stores/user'
import { ElMessage, ElMessageBox } from 'element-plus'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const book = ref(null)

const loadBook = async () => {
  try {
    const res = await getBook(route.params.id)
    book.value = res.data
  } catch (error) {
    console.error('加载图书详情失败:', error)
  }
}

const handleBorrow = async () => {
  if (!userStore.isLoggedIn) {
    ElMessage.warning('请先登录')
    router.push('/login')
    return
  }
  
  try {
    await ElMessageBox.confirm(`确定要借阅《${book.value.title}》吗？`, '确认借阅', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'info'
    })
    
    await borrowBook(book.value.id)
    ElMessage.success('借阅成功')
    loadBook()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('借阅失败:', error)
    }
  }
}

onMounted(() => {
  loadBook()
})
</script>

<style scoped>
.book-detail {
  max-width: 1200px;
  margin: 0 auto;
}

.book-cover {
  background: linear-gradient(135deg, #f5f7fa 0%, #e4e8eb 100%);
  border-radius: 12px;
  overflow: hidden;
  aspect-ratio: 3/4;
}

.cover-img {
  width: 100%;
  height: 100%;
}

.cover-placeholder {
  width: 100%;
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  color: var(--text-secondary);
}

.book-title {
  font-size: 28px;
  font-weight: 700;
  color: var(--text-primary);
  margin-bottom: 24px;
}

.book-meta {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 16px;
}

.meta-item {
  display: flex;
  align-items: center;
}

.meta-label {
  color: var(--text-secondary);
  width: 80px;
  flex-shrink: 0;
}

.meta-value {
  color: var(--text-primary);
  font-weight: 500;
}

.meta-value.price {
  color: #f56c6c;
  font-size: 18px;
  font-weight: 700;
}

.stock-info {
  display: flex;
  gap: 40px;
  margin-bottom: 24px;
}

.stock-item {
  text-align: center;
}

.stock-label {
  display: block;
  color: var(--text-secondary);
  font-size: 14px;
  margin-bottom: 8px;
}

.stock-value {
  font-size: 28px;
  font-weight: 700;
  color: var(--text-primary);
}

.stock-item.available .stock-value {
  color: #67c23a;
}

.stock-item.borrowed .stock-value {
  color: #e6a23c;
}

.book-actions {
  display: flex;
  gap: 16px;
}

.section-title {
  font-size: 18px;
  font-weight: 600;
  color: var(--text-primary);
  margin-bottom: 16px;
}

.description-text {
  color: var(--text-regular);
  line-height: 1.8;
  white-space: pre-wrap;
}
</style>
