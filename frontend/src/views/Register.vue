<template>
  <div class="register-container">
    <div class="register-side">
      <div class="side-content">
        <h2 class="side-title">加入我们</h2>
        <p class="side-desc">注册成为会员，享受便捷的图书借阅服务</p>
        <ul class="side-features">
          <li><el-icon><Check /></el-icon> 免费注册会员</li>
          <li><el-icon><Check /></el-icon> 快速借阅服务</li>
          <li><el-icon><Check /></el-icon> 个性化推荐</li>
          <li><el-icon><Check /></el-icon> 借阅历史记录</li>
        </ul>
      </div>
    </div>
    
    <div class="register-bg">
      <div class="register-box">
        <div class="register-header">
          <el-icon class="register-logo"><Reading /></el-icon>
          <h1 class="register-title">注册账号</h1>
          <p class="register-subtitle">创建您的图书馆会员账号</p>
        </div>
        
        <el-form 
          ref="formRef" 
          :model="form" 
          :rules="rules" 
          class="register-form"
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
            />
          </el-form-item>
          
          <el-form-item prop="confirmPassword">
            <el-input
              v-model="form.confirmPassword"
              type="password"
              placeholder="请确认密码"
              prefix-icon="Lock"
              size="large"
              show-password
            />
          </el-form-item>
          
          <el-form-item prop="email">
            <el-input
              v-model="form.email"
              placeholder="请输入邮箱（选填）"
              prefix-icon="Message"
              size="large"
            />
          </el-form-item>
          
          <el-form-item prop="phone">
            <el-input
              v-model="form.phone"
              placeholder="请输入手机号（选填）"
              prefix-icon="Phone"
              size="large"
            />
          </el-form-item>
          
          <el-form-item>
            <el-button 
              type="primary" 
              size="large" 
              class="register-btn" 
              :loading="loading"
              @click="handleRegister"
            >
              注 册
            </el-button>
          </el-form-item>
        </el-form>
        
        <div class="register-footer">
          <span>已有账号？</span>
          <router-link to="/login" class="login-link">立即登录</router-link>
        </div>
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
  password: '',
  confirmPassword: '',
  email: '',
  phone: ''
})

const validateConfirmPassword = (rule, value, callback) => {
  if (value !== form.password) {
    callback(new Error('两次输入的密码不一致'))
  } else {
    callback()
  }
}

const rules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 3, max: 20, message: '用户名长度应在3-20个字符之间', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, max: 20, message: '密码长度应在6-20个字符之间', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请确认密码', trigger: 'blur' },
    { validator: validateConfirmPassword, trigger: 'blur' }
  ],
  email: [
    { type: 'email', message: '请输入正确的邮箱格式', trigger: 'blur' }
  ]
}

const handleRegister = async () => {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  
  loading.value = true
  try {
    await userStore.doRegister({
      username: form.username,
      password: form.password,
      email: form.email,
      phone: form.phone
    })
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.register-container {
  display: flex;
  min-height: 100vh;
}

.register-side {
  width: 45%;
  background: linear-gradient(135deg, var(--secondary-color) 0%, var(--primary-color) 100%);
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

.register-bg {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 40px;
  background: linear-gradient(135deg, #f5f7fa 0%, #e4e8eb 100%);
}

.register-box {
  width: 100%;
  max-width: 420px;
  padding: 40px;
  background: #fff;
  border-radius: 16px;
  box-shadow: 0 10px 40px rgba(0, 0, 0, 0.1);
}

.register-header {
  text-align: center;
  margin-bottom: 24px;
}

.register-logo {
  font-size: 48px;
  color: var(--primary-color);
  margin-bottom: 16px;
}

.register-title {
  font-size: 24px;
  font-weight: 700;
  color: var(--text-primary);
  margin-bottom: 8px;
}

.register-subtitle {
  color: var(--text-secondary);
  font-size: 14px;
}

.register-form :deep(.el-input__wrapper) {
  padding: 8px 15px;
}

.register-btn {
  width: 100%;
  height: 48px;
  font-size: 16px;
  font-weight: 600;
  background: linear-gradient(135deg, var(--primary-color) 0%, var(--secondary-color) 100%);
  border: none;
}

.register-footer {
  text-align: center;
  margin-top: 20px;
  color: var(--text-secondary);
}

.login-link {
  color: var(--primary-color);
  font-weight: 500;
  margin-left: 8px;
}

@media (max-width: 768px) {
  .register-side {
    display: none;
  }
}
</style>
