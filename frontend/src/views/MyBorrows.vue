<template>
  <div class="my-borrows">
    <div class="page-header">
      <h2 class="page-title">我的借阅</h2>
    </div>
    
    <!-- 筛选 -->
    <div class="app-card" style="margin-bottom: 20px">
      <el-radio-group v-model="statusFilter" @change="handleFilterChange">
        <el-radio-button :label="null">全部</el-radio-button>
        <el-radio-button :label="1">借阅中</el-radio-button>
        <el-radio-button :label="2">已归还</el-radio-button>
        <el-radio-button :label="3">已逾期</el-radio-button>
      </el-radio-group>
    </div>
    
    <!-- 借阅列表 -->
    <div class="app-card">
      <el-table :data="records" style="width: 100%" v-loading="loading">
        <el-table-column prop="bookTitle" label="图书名称" min-width="200" show-overflow-tooltip />
        <el-table-column prop="bookIsbn" label="ISBN" width="150" />
        <el-table-column prop="borrowDate" label="借阅日期" width="180">
          <template #default="{ row }">
            {{ formatDate(row.borrowDate) }}
          </template>
        </el-table-column>
        <el-table-column prop="dueDate" label="应还日期" width="180">
          <template #default="{ row }">
            {{ formatDate(row.dueDate) }}
          </template>
        </el-table-column>
        <el-table-column prop="returnDate" label="归还日期" width="180">
          <template #default="{ row }">
            {{ row.returnDate ? formatDate(row.returnDate) : '-' }}
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)">
              {{ getStatusText(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="150" fixed="right">
          <template #default="{ row }">
            <template v-if="row.status === 1">
              <el-button type="primary" size="small" @click="handleReturn(row)">归还</el-button>
              <el-button size="small" @click="handleRenew(row)">续借</el-button>
            </template>
            <el-tag v-else type="info">已完成</el-tag>
          </template>
        </el-table-column>
      </el-table>
      
      <!-- 分页 -->
      <div class="pagination-container">
        <el-pagination
          v-model:current-page="pagination.page"
          v-model:page-size="pagination.size"
          :total="pagination.total"
          :page-sizes="[10, 20, 50]"
          layout="total, sizes, prev, pager, next"
          @size-change="loadRecords"
          @current-change="loadRecords"
        />
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { getMyBorrows, returnBook, renewBook } from '@/api/borrow'
import { ElMessage, ElMessageBox } from 'element-plus'

const loading = ref(false)
const records = ref([])
const statusFilter = ref(null)

const pagination = reactive({
  page: 1,
  size: 10,
  total: 0
})

const loadRecords = async () => {
  loading.value = true
  try {
    const res = await getMyBorrows({
      page: pagination.page,
      size: pagination.size,
      status: statusFilter.value
    })
    records.value = res.data.records
    pagination.total = res.data.total
  } catch (error) {
    console.error('加载借阅记录失败:', error)
  } finally {
    loading.value = false
  }
}

const handleFilterChange = () => {
  pagination.page = 1
  loadRecords()
}

const formatDate = (dateStr) => {
  if (!dateStr) return ''
  const date = new Date(dateStr)
  return date.toLocaleString('zh-CN', {
    year: 'numeric',
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit'
  })
}

const getStatusType = (status) => {
  const types = { 1: 'primary', 2: 'success', 3: 'danger' }
  return types[status] || 'info'
}

const getStatusText = (status) => {
  const texts = { 1: '借阅中', 2: '已归还', 3: '已逾期' }
  return texts[status] || '未知'
}

const handleReturn = async (row) => {
  try {
    await ElMessageBox.confirm(`确定要归还《${row.bookTitle}》吗？`, '确认归还', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'info'
    })
    
    await returnBook(row.id)
    ElMessage.success('归还成功')
    loadRecords()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('归还失败:', error)
    }
  }
}

const handleRenew = async (row) => {
  try {
    await ElMessageBox.confirm(`确定要续借《${row.bookTitle}》吗？续借后可延长15天借阅期限。`, '确认续借', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'info'
    })
    
    await renewBook(row.id)
    ElMessage.success('续借成功')
    loadRecords()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('续借失败:', error)
    }
  }
}

onMounted(() => {
  loadRecords()
})
</script>

<style scoped>
.my-borrows {
  max-width: 1400px;
  margin: 0 auto;
}
</style>
