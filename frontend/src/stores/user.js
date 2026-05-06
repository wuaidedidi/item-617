import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { login, register, getProfile, updateProfile, updatePassword } from '@/api/auth'
import { ElMessage } from 'element-plus'
import router from '@/router'

export const useUserStore = defineStore('user', () => {
  const token = ref(localStorage.getItem('token') || '')
  const user = ref(JSON.parse(localStorage.getItem('user') || 'null'))
  
  const isLoggedIn = computed(() => !!token.value)
  const isAdmin = computed(() => user.value?.roleId === 1)
  
  // 登录
  async function doLogin(loginData) {
    try {
      const res = await login(loginData)
      token.value = res.data.token
      user.value = res.data.user
      localStorage.setItem('token', res.data.token)
      localStorage.setItem('user', JSON.stringify(res.data.user))
      ElMessage.success('登录成功')
      router.push('/dashboard')
      return true
    } catch (error) {
      ElMessage.error(error.response?.data?.message || '登录失败')
      return false
    }
  }
  
  // 注册
  async function doRegister(registerData) {
    try {
      await register(registerData)
      ElMessage.success('注册成功，请登录')
      router.push('/login')
      return true
    } catch (error) {
      ElMessage.error(error.response?.data?.message || '注册失败')
      return false
    }
  }
  
  // 登出
  function doLogout() {
    token.value = ''
    user.value = null
    localStorage.removeItem('token')
    localStorage.removeItem('user')
    router.push('/login')
    ElMessage.success('已退出登录')
  }
  
  // 获取用户信息
  async function fetchProfile() {
    try {
      const res = await getProfile()
      user.value = res.data
      localStorage.setItem('user', JSON.stringify(res.data))
      return res.data
    } catch (error) {
      console.error('获取用户信息失败:', error)
      return null
    }
  }
  
  // 更新个人信息
  async function doUpdateProfile(profileData) {
    try {
      await updateProfile(profileData)
      // 更新本地存储
      user.value = { ...user.value, ...profileData }
      localStorage.setItem('user', JSON.stringify(user.value))
      ElMessage.success('更新成功')
      return true
    } catch (error) {
      ElMessage.error(error.response?.data?.message || '更新失败')
      return false
    }
  }
  
  // 修改密码
  async function doUpdatePassword(passwordData) {
    try {
      await updatePassword(passwordData)
      ElMessage.success('密码修改成功，请重新登录')
      doLogout()
      return true
    } catch (error) {
      ElMessage.error(error.response?.data?.message || '修改失败')
      return false
    }
  }
  
  return {
    token,
    user,
    isLoggedIn,
    isAdmin,
    doLogin,
    doRegister,
    doLogout,
    fetchProfile,
    doUpdateProfile,
    doUpdatePassword
  }
})
