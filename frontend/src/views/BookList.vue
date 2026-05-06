<template>
  <div class="book-list">
    <!-- 搜索区域 -->
    <div class="search-box app-card">
      <el-form :inline="true" :model="searchForm" class="search-form">
        <el-form-item label="书名">
          <el-input v-model="searchForm.title" placeholder="请输入书名" clearable />
        </el-form-item>
        <el-form-item label="作者">
          <el-input v-model="searchForm.author" placeholder="请输入作者" clearable />
        </el-form-item>
        <el-form-item label="分类">
          <el-select v-model="searchForm.categoryId" placeholder="请选择分类" clearable style="width: 150px">
            <el-option
              v-for="cat in categories"
              :key="cat.id"
              :label="cat.name"
              :value="cat.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">
            <el-icon><Search /></el-icon>搜索
          </el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
    </div>
    
    <!-- 图书列表 -->
    <div class="book-grid">
      <el-row :gutter="20">
        <el-col 
          v-for="book in books" 
          :key="book.id" 
          :xs="24" :sm="12" :md="8" :lg="6"
        >
          <div class="book-card" @click="viewBook(book.id)">
            <div class="book-cover">
              <el-image
                :src="book.coverImage"
                fit="cover"
                class="cover-img"
                referrer-policy="no-referrer"
              >
                <template #error>
                  <div class="cover-placeholder">
                    <el-icon size="48"><Reading /></el-icon>
                  </div>
                </template>
              </el-image>
              <el-tag 
                :type="book.availableStock > 0 ? 'success' : 'danger'" 
                class="stock-tag"
              >
                {{ book.availableStock > 0 ? `可借 ${book.availableStock}` : '暂无库存' }}
              </el-tag>
            </div>
            <div class="book-info">
              <h3 class="book-title">{{ book.title }}</h3>
              <p class="book-author">{{ book.author || '未知作者' }}</p>
              <p class="book-category">
                <el-tag size="small" type="info">{{ book.categoryName || '未分类' }}</el-tag>
              </p>
              <div class="book-actions" @click.stop>
                <el-button 
                  type="primary" 
                  size="small" 
                  @click="handleBorrow(book)"
                  :disabled="book.availableStock <= 0 || !userStore.isLoggedIn"
                >
                  {{ book.availableStock > 0 ? '借阅' : '无库存' }}
                </el-button>
              </div>
            </div>
          </div>
        </el-col>
      </el-row>
      
      <el-empty v-if="books.length === 0" description="暂无图书" />
    </div>
    
    <!-- 分页 -->
    <div class="pagination-container">
      <el-pagination
        v-model:current-page="pagination.page"
        v-model:page-size="pagination.size"
        :total="pagination.total"
        :page-sizes="[12, 24, 36, 48]"
        layout="total, sizes, prev, pager, next, jumper"
        @size-change="loadBooks"
        @current-change="loadBooks"
      />
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { getBooks } from '@/api/book'
import { getCategories } from '@/api/category'
import { borrowBook } from '@/api/borrow'
import { useUserStore } from '@/stores/user'
import { ElMessage, ElMessageBox } from 'element-plus'

const router = useRouter()
const userStore = useUserStore()

const books = ref([])
const categories = ref([])

const searchForm = reactive({
  title: '',
  author: '',
  categoryId: null
})

const pagination = reactive({
  page: 1,
  size: 12,
  total: 0
})

const loadBooks = async () => {
  try {
    const res = await getBooks({
      page: pagination.page,
      size: pagination.size,
      title: searchForm.title,
      author: searchForm.author,
      categoryId: searchForm.categoryId,
      status: 1
    })
    books.value = res.data.records
    pagination.total = res.data.total
  } catch (error) {
    console.error('加载图书失败:', error)
  }
}

const loadCategories = async () => {
  try {
    const res = await getCategories()
    categories.value = res.data
  } catch (error) {
    console.error('加载分类失败:', error)
  }
}

const handleSearch = () => {
  pagination.page = 1
  loadBooks()
}

const handleReset = () => {
  searchForm.title = ''
  searchForm.author = ''
  searchForm.categoryId = null
  pagination.page = 1
  loadBooks()
}

const viewBook = (id) => {
  router.push(`/books/${id}`)
}

const handleBorrow = async (book) => {
  if (!userStore.isLoggedIn) {
    ElMessage.warning('请先登录')
    router.push('/login')
    return
  }
  
  try {
    await ElMessageBox.confirm(`确定要借阅《${book.title}》吗？`, '确认借阅', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'info'
    })
    
    await borrowBook(book.id)
    ElMessage.success('借阅成功')
    loadBooks()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('借阅失败:', error)
    }
  }
}

onMounted(() => {
  loadBooks()
  loadCategories()
})
</script>

<style scoped>
.book-list {
  max-width: 1400px;
  margin: 0 auto;
}

.search-box {
  margin-bottom: 20px;
}

.search-form {
  display: flex;
  flex-wrap: wrap;
  gap: 16px;
}

.search-form .el-form-item {
  margin-bottom: 0;
}

.book-grid {
  min-height: 400px;
}

.book-card {
  background: #fff;
  border-radius: 12px;
  overflow: hidden;
  transition: all 0.3s;
  cursor: pointer;
  margin-bottom: 20px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.05);
}

.book-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.12);
}

.book-cover {
  position: relative;
  height: 200px;
  background: linear-gradient(135deg, #f5f7fa 0%, #e4e8eb 100%);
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

.stock-tag {
  position: absolute;
  top: 10px;
  right: 10px;
}

.book-info {
  padding: 16px;
}

.book-title {
  font-size: 16px;
  font-weight: 600;
  color: var(--text-primary);
  margin-bottom: 8px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.book-author {
  font-size: 14px;
  color: var(--text-secondary);
  margin-bottom: 8px;
}

.book-category {
  margin-bottom: 12px;
}

.book-actions {
  display: flex;
  justify-content: flex-end;
}
</style>
