<template>
  <div class="dashboard">
    <!-- 统计卡片 -->
    <el-row :gutter="20" class="stat-row">
      <el-col :xs="24" :sm="12" :md="6">
        <div class="stat-card">
          <div class="stat-info">
            <div class="stat-title">图书总数</div>
            <div class="stat-value">{{ stats.totalBooks || 0 }}</div>
          </div>
          <el-icon class="stat-icon"><Reading /></el-icon>
        </div>
      </el-col>
      <el-col :xs="24" :sm="12" :md="6">
        <div class="stat-card success">
          <div class="stat-info">
            <div class="stat-title">可借图书</div>
            <div class="stat-value">{{ stats.availableBooks || 0 }}</div>
          </div>
          <el-icon class="stat-icon"><CollectionTag /></el-icon>
        </div>
      </el-col>
      <el-col :xs="24" :sm="12" :md="6">
        <div class="stat-card warning">
          <div class="stat-info">
            <div class="stat-title">借阅中</div>
            <div class="stat-value">{{ stats.activeBorrows || 0 }}</div>
          </div>
          <el-icon class="stat-icon"><Document /></el-icon>
        </div>
      </el-col>
      <el-col :xs="24" :sm="12" :md="6">
        <div class="stat-card danger">
          <div class="stat-info">
            <div class="stat-title">逾期未还</div>
            <div class="stat-value">{{ stats.overdueCount || 0 }}</div>
          </div>
          <el-icon class="stat-icon"><Warning /></el-icon>
        </div>
      </el-col>
    </el-row>
    
    <!-- 内容区域 -->
    <el-row :gutter="20" class="content-row">
      <!-- 热门图书 -->
      <el-col :xs="24" :lg="14">
        <div class="app-card">
          <div class="card-header">
            <h3 class="card-title">热门图书 TOP 10</h3>
            <router-link to="/books" class="view-more">查看更多</router-link>
          </div>
          <el-table :data="hotBooks" style="width: 100%">
            <el-table-column type="index" label="排名" width="60" />
            <el-table-column prop="title" label="书名" min-width="200" show-overflow-tooltip />
            <el-table-column prop="borrow_count" label="借阅次数" width="100" align="center">
              <template #default="{ row }">
                <el-tag type="primary">{{ row.borrow_count }}</el-tag>
              </template>
            </el-table-column>
          </el-table>
        </div>
      </el-col>
      
      <!-- 今日数据 -->
      <el-col :xs="24" :lg="10">
        <div class="app-card">
          <div class="card-header">
            <h3 class="card-title">今日数据</h3>
          </div>
          <div class="today-stats">
            <div class="today-item">
              <el-icon class="today-icon" style="background: linear-gradient(135deg, #67c23a 0%, #85ce61 100%)">
                <Upload />
              </el-icon>
              <div class="today-info">
                <div class="today-value">{{ stats.todayBorrows || 0 }}</div>
                <div class="today-label">今日借阅</div>
              </div>
            </div>
            <div class="today-item">
              <el-icon class="today-icon" style="background: linear-gradient(135deg, #409eff 0%, #66b1ff 100%)">
                <Download />
              </el-icon>
              <div class="today-info">
                <div class="today-value">{{ stats.todayReturns || 0 }}</div>
                <div class="today-label">今日归还</div>
              </div>
            </div>
            <div class="today-item">
              <el-icon class="today-icon" style="background: linear-gradient(135deg, #e6a23c 0%, #ebb563 100%)">
                <User />
              </el-icon>
              <div class="today-info">
                <div class="today-value">{{ stats.totalUsers || 0 }}</div>
                <div class="today-label">注册用户</div>
              </div>
            </div>
          </div>
        </div>
        
        <!-- 快捷操作 -->
        <div class="app-card" style="margin-top: 20px">
          <div class="card-header">
            <h3 class="card-title">快捷操作</h3>
          </div>
          <div class="quick-actions">
            <el-button type="primary" @click="$router.push('/books')">
              <el-icon><Search /></el-icon>
              搜索图书
            </el-button>
            <el-button @click="$router.push('/my-borrows')" v-if="userStore.isLoggedIn">
              <el-icon><Document /></el-icon>
              我的借阅
            </el-button>
            <el-button @click="$router.push('/admin/books')" v-if="userStore.isAdmin">
              <el-icon><Setting /></el-icon>
              图书管理
            </el-button>
          </div>
        </div>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getDashboardStats, getHotBooks } from '@/api/statistics'
import { useUserStore } from '@/stores/user'

const userStore = useUserStore()
const stats = ref({})
const hotBooks = ref([])

const loadData = async () => {
  try {
    const [statsRes, hotBooksRes] = await Promise.all([
      getDashboardStats(),
      getHotBooks()
    ])
    stats.value = statsRes.data
    hotBooks.value = hotBooksRes.data
  } catch (error) {
    console.error('加载数据失败:', error)
  }
}

onMounted(() => {
  loadData()
})
</script>

<style scoped>
.dashboard {
  max-width: 1400px;
  margin: 0 auto;
}

.stat-row {
  margin-bottom: 20px;
}

.stat-card {
  position: relative;
  overflow: hidden;
  padding: 24px;
  border-radius: 12px;
  background: linear-gradient(135deg, var(--primary-color) 0%, var(--secondary-color) 100%);
  color: #fff;
  margin-bottom: 20px;
}

.stat-card.success {
  background: linear-gradient(135deg, #67c23a 0%, #85ce61 100%);
}

.stat-card.warning {
  background: linear-gradient(135deg, #e6a23c 0%, #ebb563 100%);
}

.stat-card.danger {
  background: linear-gradient(135deg, #f56c6c 0%, #f78989 100%);
}

.stat-info {
  position: relative;
  z-index: 1;
}

.stat-title {
  font-size: 14px;
  opacity: 0.9;
  margin-bottom: 12px;
}

.stat-value {
  font-size: 36px;
  font-weight: 700;
}

.stat-icon {
  position: absolute;
  right: 20px;
  top: 50%;
  transform: translateY(-50%);
  font-size: 64px;
  opacity: 0.2;
}

.content-row {
  margin-top: 20px;
}

.app-card {
  background: #fff;
  border-radius: 12px;
  padding: 20px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.05);
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.card-title {
  font-size: 16px;
  font-weight: 600;
  color: var(--text-primary);
}

.view-more {
  font-size: 14px;
  color: var(--primary-color);
}

.today-stats {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.today-item {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 16px;
  background: var(--bg-color);
  border-radius: 12px;
}

.today-icon {
  width: 50px;
  height: 50px;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 12px;
  color: #fff;
  font-size: 24px;
}

.today-info {
  flex: 1;
}

.today-value {
  font-size: 24px;
  font-weight: 700;
  color: var(--text-primary);
}

.today-label {
  font-size: 14px;
  color: var(--text-secondary);
  margin-top: 4px;
}

.quick-actions {
  display: flex;
  flex-wrap: wrap;
  gap: 12px;
}

.quick-actions .el-button {
  display: flex;
  align-items: center;
  gap: 8px;
}
</style>
