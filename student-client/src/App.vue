<template>
  <div class="student-app">
    <div v-if="!isLoggedIn" class="auth-container">
      <el-card class="auth-card">
        <template #header>
          <div style="text-align: center">
            <h2>校园自习室预约</h2>
          </div>
        </template>

        <el-tabs v-model="activeTab">
          <el-tab-pane label="登录" name="login">
            <el-form :model="loginForm" label-width="80px">
              <el-form-item label="学号/手机">
                <el-input v-model="loginForm.studentNoOrPhone" placeholder="请输入学号或手机号" />
              </el-form-item>
              <el-form-item label="密码">
                <el-input v-model="loginForm.password" type="password" placeholder="请输入密码" />
              </el-form-item>
              <el-form-item>
                <el-button type="text" @click="activeTab = 'reset'" style="float: right">忘记密码？</el-button>
              </el-form-item>
              <el-form-item>
                <el-button type="primary" style="width: 100%" @click="handleLogin">登录</el-button>
              </el-form-item>
            </el-form>
          </el-tab-pane>

          <el-tab-pane label="注册" name="register">
            <el-form :model="registerForm" label-width="80px">
              <el-form-item label="学号" required>
                <el-input v-model="registerForm.studentNo" placeholder="请输入学号" />
              </el-form-item>
              <el-form-item label="姓名" required>
                <el-input v-model="registerForm.realName" placeholder="请输入真实姓名" />
              </el-form-item>
              <el-form-item label="手机号" required>
                <el-input v-model="registerForm.phone" placeholder="请输入手机号" />
              </el-form-item>
              <el-form-item label="密码" required>
                <el-input v-model="registerForm.password" type="password" placeholder="请输入密码" />
              </el-form-item>
              <el-form-item>
                <el-button type="primary" style="width: 100%" @click="handleRegister">注册</el-button>
              </el-form-item>
            </el-form>
          </el-tab-pane>

          <el-tab-pane label="忘记密码" name="reset">
            <el-form :model="resetForm" label-width="80px">
              <el-form-item label="手机号">
                <el-input v-model="resetForm.phone" placeholder="请输入注册时的手机号" />
              </el-form-item>
              <el-form-item label="验证码">
                <div style="display: flex; gap: 10px">
                  <el-input v-model="resetForm.code" placeholder="请输入验证码" style="flex: 1" />
                  <el-button @click="handleSendCode" :disabled="cooldown > 0">
                    {{ cooldown > 0 ? cooldown + 's' : '获取验证码' }}
                  </el-button>
                </div>
              </el-form-item>
              <el-form-item label="新密码">
                <el-input v-model="resetForm.newPassword" type="password" placeholder="请输入新密码" />
              </el-form-item>
              <el-form-item>
                <el-button type="primary" style="width: 100%" @click="handleResetPassword">重置密码</el-button>
              </el-form-item>
              <el-form-item>
                <el-button type="text" @click="activeTab = 'login'" style="float: right">返回登录</el-button>
              </el-form-item>
            </el-form>
          </el-tab-pane>
        </el-tabs>
      </el-card>
    </div>

    <div v-if="isLoggedIn" class="main-container">
      <el-container>
        <el-header style="background-color: #409EFF; color: white; display: flex; align-items: center; justify-content: space-between">
          <h3>校园自习室预约 - 学生端</h3>
          <div style="display: flex; align-items: center; gap: 15px">
            <span>{{ currentUser.realName }} ({{ currentUser.studentNo }})</span>
            <el-tag :type="getCreditTagType(currentUser.creditScore)">
              信用分: {{ currentUser.creditScore }}
            </el-tag>
            <el-button size="small" @click="handleLogout">退出</el-button>
          </div>
        </el-header>

        <el-container>
          <el-aside width="200px" style="background-color: #f5f5f5; padding: 10px">
            <el-menu :default-active="activeMenu" @select="handleMenuSelect">
              <el-menu-item index="seat">
                <span>座位预约</span>
              </el-menu-item>
              <el-menu-item index="my-reservation">
                <span>我的预约</span>
              </el-menu-item>
              <el-menu-item index="profile">
                <span>个人中心</span>
              </el-menu-item>
            </el-menu>
          </el-aside>

          <el-main style="background-color: #f0f2f5">
            <SeatBooking v-if="activeMenu === 'seat'" :user-id="currentUser.id" @booking-success="handleBookingSuccess" />
            <MyReservation v-if="activeMenu === 'my-reservation'" :user-id="currentUser.id" @refresh-user="handleRefreshUser" />
            <UserProfile v-if="activeMenu === 'profile'" :user="currentUser" />
          </el-main>
        </el-container>
      </el-container>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted } from 'vue'
import { ElMessage } from 'element-plus'
import axios from 'axios'
import SeatBooking from './views/SeatBooking.vue'
import MyReservation from './views/MyReservation.vue'
import UserProfile from './views/UserProfile.vue'

const activeTab = ref('login')
const isLoggedIn = ref(false)
const currentUser = ref({ id: null, realName: '', studentNo: '', creditScore: 100 })
const activeMenu = ref('seat')
const cooldown = ref(0)
let cooldownTimer = null

onMounted(async () => {
  const savedUser = localStorage.getItem('currentUser')
  if (savedUser) {
    currentUser.value = JSON.parse(savedUser)
    isLoggedIn.value = true
    activeMenu.value = 'seat'

    try {
      const result = await axios.get(`http://localhost:8080/api/student/info/${currentUser.value.id}`)
      if (result.data && result.data.user) {
        currentUser.value = result.data.user
        localStorage.setItem('currentUser', JSON.stringify(result.data.user))
      }
    } catch (error) {
      console.error('刷新用户信息失败', error)
    }
  }

  document.addEventListener('visibilitychange', handleVisibilityChange)
})

onUnmounted(() => {
  document.removeEventListener('visibilitychange', handleVisibilityChange)
  if (cooldownTimer) {
    clearInterval(cooldownTimer)
  }
})

const handleVisibilityChange = async () => {
  if (document.visibilityState === 'visible' && isLoggedIn.value && currentUser.value.id) {
    try {
      const result = await axios.get(`http://localhost:8080/api/student/info/${currentUser.value.id}`)
      if (result.data && result.data.user) {
        currentUser.value = result.data.user
        localStorage.setItem('currentUser', JSON.stringify(result.data.user))
      }
    } catch (error) {
      console.error('刷新用户信息失败', error)
    }
  }
}

const handleRefreshUser = (newCredit) => {
  if (newCredit !== undefined) {
    currentUser.value.creditScore = newCredit
    localStorage.setItem('currentUser', JSON.stringify(currentUser.value))
  }
}

const handleBookingSuccess = async () => {
  try {
    const result = await axios.get(`http://localhost:8080/api/student/info/${currentUser.value.id}`)
    if (result.data && result.data.user) {
      currentUser.value = result.data.user
      localStorage.setItem('currentUser', JSON.stringify(result.data.user))
    }
  } catch (error) {
    console.error('刷新用户信息失败', error)
  }
}

const loginForm = ref({
  studentNoOrPhone: '',
  password: ''
})

const registerForm = ref({
  studentNo: '',
  realName: '',
  phone: '',
  password: ''
})

const resetForm = ref({
  phone: '',
  code: '',
  newPassword: ''
})

const handleLogin = async () => {
  if (!loginForm.value.studentNoOrPhone || !loginForm.value.password) {
    ElMessage.warning('请填写学号/手机号和密码')
    return
  }
  try {
    const result = await axios.post('http://localhost:8080/api/student/login', loginForm.value)
    if (result.data.success) {
      currentUser.value = result.data.user
      localStorage.setItem('currentUser', JSON.stringify(result.data.user))
      isLoggedIn.value = true
      ElMessage.success(result.data.message)
    } else {
      ElMessage.error(result.data.message)
    }
  } catch (error) {
    ElMessage.error('登录失败')
  }
}

const handleRegister = async () => {
  if (!registerForm.value.studentNo || !registerForm.value.realName ||
      !registerForm.value.phone || !registerForm.value.password) {
    ElMessage.warning('请填写完整信息')
    return
  }

  const studentNo = registerForm.value.studentNo.trim()
  const phone = registerForm.value.phone.trim()

  if (!/^\d{7}$/.test(studentNo)) {
    ElMessage.error('学号必须为7位数字')
    return
  }

  if (!/^1\d{10}$/.test(phone)) {
    ElMessage.error('手机号必须为11位数字，以1开头')
    return
  }

  if (/\s/.test(studentNo) || /\s/.test(phone)) {
    ElMessage.error('学号和手机号不能包含空格')
    return
  }

  try {
    const result = await axios.post('http://localhost:8080/api/student/register', {
      ...registerForm.value,
      studentNo,
      phone
    })
    if (result.data.success) {
      ElMessage.success('注册成功，请登录')
      activeTab.value = 'login'
      loginForm.value.studentNoOrPhone = studentNo
    } else {
      ElMessage.error(result.data.message)
    }
  } catch (error) {
    ElMessage.error('注册失败')
  }
}

const handleSendCode = async () => {
  if (!resetForm.value.phone) {
    ElMessage.warning('请输入手机号')
    return
  }
  if (cooldown.value > 0) {
    return
  }
  try {
    const result = await axios.post('http://localhost:8080/api/student/send-code', {
      phone: resetForm.value.phone
    })
    if (result.data.success) {
      ElMessage.success('验证码已发送')
      cooldown.value = 60
      cooldownTimer = setInterval(() => {
        cooldown.value--
        if (cooldown.value <= 0) {
          clearInterval(cooldownTimer)
          cooldownTimer = null
        }
      }, 1000)
    } else {
      ElMessage.error(result.data.message || '发送失败')
    }
  } catch (error) {
    console.error('发送验证码失败:', error)
    ElMessage.error('发送验证码失败，请检查网络')
  }
}

const handleResetPassword = async () => {
  if (!resetForm.value.phone || !resetForm.value.code || !resetForm.value.newPassword) {
    ElMessage.warning('请填写完整信息')
    return
  }
  try {
    const result = await axios.post('http://localhost:8080/api/student/reset-password', resetForm.value)
    if (result.data.success) {
      ElMessage.success('密码重置成功，请登录')
      activeTab.value = 'login'
      loginForm.value.studentNoOrPhone = resetForm.value.phone
    } else {
      ElMessage.error(result.data.message)
    }
  } catch (error) {
    ElMessage.error('重置密码失败')
  }
}

const handleLogout = () => {
  isLoggedIn.value = false
  currentUser.value = { id: null, realName: '', studentNo: '', creditScore: 100 }
  localStorage.removeItem('currentUser')
  ElMessage.success('已退出登录')
}

const handleMenuSelect = (index) => {
  activeMenu.value = index
}

const getCreditTagType = (score) => {
  if (score >= 90) return 'success'
  if (score >= 70) return 'primary'
  if (score >= 50) return 'warning'
  return 'danger'
}

onUnmounted(() => {
  if (cooldownTimer) {
    clearInterval(cooldownTimer)
  }
})
</script>

<style>
* {
  margin: 0;
  padding: 0;
  box-sizing: border-box;
}

body {
  font-family: 'Helvetica Neue', Helvetica, 'PingFang SC', 'Hiragino Sans GB', 'Microsoft YaHei', Arial, sans-serif;
}

.student-app {
  min-height: 100vh;
}

.auth-container {
  display: flex;
  justify-content: center;
  align-items: center;
  min-height: 100vh;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
}

.auth-card {
  width: 400px;
}

.el-aside {
  background-color: #f5f5f5;
}
</style>
