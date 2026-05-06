<template>
  <div class="login-container">
    <div class="login-bg">
      <div class="login-box">
        <div class="login-header">
          <el-icon class="login-logo"><Reading /></el-icon>
          <h1 class="login-title">图书管理系统</h1>
          <p class="login-subtitle">欢迎回来，请登录您的账号</p>
        </div>
        
        <el-form 
          ref="formRef" 
          :model="form" 
          :rules="rules" 
          class="login-form"
        >
          <el-form-item prop="username">
            <el-input
              v-model="form.username"
              placeholder="请输入用户名"
              prefix-icon="User"
              size="large"
            />
          </el-form-item>
          
          <el-form-item prop="password">
            <el-input
              v-model="form.password"
              type="password"
              placeholder="请输入密码"
              prefix-icon="Lock"
              size="large"
              show-password
              @keyup.enter="handleLogin"
            />
          </el-form-item>
          
          <el-form-item>
            <el-button 
              type="primary" 
              size="large" 
              class="login-btn" 
              :loading="loading"
              @click="handleLogin"
            >
              登 录
            </el-button>
          </el-form-item>
        </el-form>
        
        <div class="login-footer">
          <span>还没有账号？</span>
          <router-link to="/register" class="register-link">立即注册</router-link>
        </div>
      </div>
    </div>
    
    <div class="login-side">
      <div class="side-content">
        <h2 class="side-title">智能图书管理平台</h2>
        <p class="side-desc">高效便捷的图书借阅管理系统</p>
        <ul class="side-features">
          <li><el-icon><Check /></el-icon> 丰富的图书资源</li>
          <li><el-icon><Check /></el-icon> 便捷的借阅流程</li>
          <li><el-icon><Check /></el-icon> 智能的推荐系统</li>
          <li><el-icon><Check /></el-icon> 完善的管理功能</li>
        </ul>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useUserStore } from '@/stores/user'

const userStore = useUserStore()
const formRef = ref(null)
const loading = ref(false)

const form = reactive({
  username: '',
  password: ''
})

const rules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' }
  ]
}

const handleLogin = async () => {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  
  loading.value = true
  try {
    await userStore.doLogin(form)
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.login-container {
  display: flex;
  min-height: 100vh;
}

.login-bg {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 40px;
  background: linear-gradient(135deg, #f5f7fa 0%, #e4e8eb 100%);
}

.login-box {
  width: 100%;
  max-width: 400px;
  padding: 40px;
  background: #fff;
  border-radius: 16px;
  box-shadow: 0 10px 40px rgba(0, 0, 0, 0.1);
}

.login-header {
  text-align: center;
  margin-bottom: 32px;
}

.login-logo {
  font-size: 48px;
  color: var(--primary-color);
  margin-bottom: 16px;
}

.login-title {
  font-size: 24px;
  font-weight: 700;
  color: var(--text-primary);
  margin-bottom: 8px;
}

.login-subtitle {
  color: var(--text-secondary);
  font-size: 14px;
}

.login-form :deep(.el-input__wrapper) {
  padding: 8px 15px;
}

.login-btn {
  width: 100%;
  height: 48px;
  font-size: 16px;
  font-weight: 600;
  background: linear-gradient(135deg, var(--primary-color) 0%, var(--secondary-color) 100%);
  border: none;
}

.login-btn:hover {
  background: linear-gradient(135deg, #5a6fd6 0%, #6a4190 100%);
}

.login-footer {
  text-align: center;
  margin-top: 24px;
  color: var(--text-secondary);
}

.register-link {
  color: var(--primary-color);
  font-weight: 500;
  margin-left: 8px;
}

.login-side {
  width: 45%;
  background: linear-gradient(135deg, var(--primary-color) 0%, var(--secondary-color) 100%);
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 40px;
}

.side-content {
  color: #fff;
  max-width: 400px;
}

.side-title {
  font-size: 32px;
  font-weight: 700;
  margin-bottom: 16px;
}

.side-desc {
  font-size: 16px;
  opacity: 0.9;
  margin-bottom: 32px;
}

.side-features {
  list-style: none;
}

.side-features li {
  display: flex;
  align-items: center;
  gap: 12px;
  font-size: 16px;
  margin-bottom: 16px;
  opacity: 0.9;
}

.side-features li .el-icon {
  font-size: 20px;
  padding: 4px;
  background: rgba(255, 255, 255, 0.2);
  border-radius: 50%;
}

@media (max-width: 768px) {
  .login-side {
    display: none;
  }
  
  .login-bg {
    padding: 20px;
  }
}
</style>
