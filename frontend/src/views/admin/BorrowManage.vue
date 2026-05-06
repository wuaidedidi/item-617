<template>
  <div class="borrow-manage">
    <div class="page-header">
      <h2 class="page-title">借阅管理</h2>
    </div>
    
    <div class="app-card" style="margin-bottom: 20px">
      <el-form :inline="true" :model="searchForm">
        <el-form-item label="用户名">
          <el-input v-model="searchForm.username" placeholder="请输入用户名" clearable />
        </el-form-item>
        <el-form-item label="图书">
          <el-input v-model="searchForm.bookTitle" placeholder="请输入书名" clearable />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="searchForm.status" placeholder="请选择状态" clearable style="width: 120px">
            <el-option label="借阅中" :value="1" />
            <el-option label="已归还" :value="2" />
            <el-option label="已逾期" :value="3" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">搜索</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
    </div>
    
    <div class="app-card">
      <el-table :data="records" style="width: 100%" v-loading="loading">
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="username" label="借阅人" width="120" />
        <el-table-column prop="bookTitle" label="图书名称" min-width="200" show-overflow-tooltip />
        <el-table-column prop="borrowDate" label="借阅日期" width="160">
          <template #default="{ row }">{{ formatDate(row.borrowDate) }}</template>
        </el-table-column>
        <el-table-column prop="dueDate" label="应还日期" width="160">
          <template #default="{ row }">{{ formatDate(row.dueDate) }}</template>
        </el-table-column>
        <el-table-column prop="returnDate" label="归还日期" width="160">
          <template #default="{ row }">{{ row.returnDate ? formatDate(row.returnDate) : '-' }}</template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)">{{ getStatusText(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="120" fixed="right">
          <template #default="{ row }">
            <el-button v-if="row.status === 1 || row.status === 3" type="primary" size="small" @click="handleReturn(row)">确认归还</el-button>
            <el-tag v-else type="success">已完成</el-tag>
          </template>
        </el-table-column>
      </el-table>
      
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
import { getBorrows, adminReturnBook } from '@/api/borrow'
import { ElMessage, ElMessageBox } from 'element-plus'

const loading = ref(false)
const records = ref([])
const searchForm = reactive({ username: '', bookTitle: '', status: null })
const pagination = reactive({ page: 1, size: 10, total: 0 })

const loadRecords = async () => {
  loading.value = true
  try {
    const res = await getBorrows({ page: pagination.page, size: pagination.size, ...searchForm })
    records.value = res.data.records
    pagination.total = res.data.total
  } finally { loading.value = false }
}

const handleSearch = () => { pagination.page = 1; loadRecords() }
const handleReset = () => {
  searchForm.username = ''; searchForm.bookTitle = ''; searchForm.status = null
  pagination.page = 1; loadRecords()
}

const formatDate = (dateStr) => {
  if (!dateStr) return ''
  return new Date(dateStr).toLocaleString('zh-CN', { year: 'numeric', month: '2-digit', day: '2-digit', hour: '2-digit', minute: '2-digit' })
}

const getStatusType = (s) => ({ 1: 'primary', 2: 'success', 3: 'danger' }[s] || 'info')
const getStatusText = (s) => ({ 1: '借阅中', 2: '已归还', 3: '已逾期' }[s] || '未知')

const handleReturn = async (row) => {
  await ElMessageBox.confirm(`确定要归还《${row.bookTitle}》吗？`, '确认归还', { type: 'info' })
  await adminReturnBook(row.id)
  ElMessage.success('归还成功')
  loadRecords()
}

onMounted(() => loadRecords())
</script>
