<template>
  <div>
    <Login v-if="!isLoggedIn" @login-success="handleLoginSuccess" />
    <el-container v-else style="height: 100vh">
      <el-aside width="200px" style="background-color: #545c64">
        <el-menu
          :default-active="activeMenu"
          class="el-menu-vertical"
          background-color="#545c64"
          text-color="#fff"
          active-text-color="#ffd04b"
          @select="handleMenuSelect"
        >
          <div class="logo">自习室管理</div>
          <el-menu-item index="seat">
            <span>座位管理</span>
          </el-menu-item>
          <el-menu-item index="reservation">
            <span>预约管理</span>
          </el-menu-item>
          <el-menu-item index="user">
            <span>用户管理</span>
          </el-menu-item>
          <el-menu-item index="violation">
            <span>违规管理</span>
          </el-menu-item>
          <el-menu-item index="statistics">
            <span>数据统计</span>
          </el-menu-item>
          <el-menu-item index="logout" @click="handleLogout">
            <span style="color: #f56c6c">退出登录</span>
          </el-menu-item>
        </el-menu>
      </el-aside>

      <el-container>
        <el-header style="background-color: #fff; border-bottom: 1px solid #e6e6e6; display: flex; align-items: center; justify-content: space-between">
          <h3>校园自习室预约系统 - 管理端</h3>
          <span style="color: #666">欢迎，{{ adminUsername }}</span>
        </el-header>
        <el-main style="background-color: #f0f2f5">
          <SeatManage v-if="activeMenu === 'seat'" />
          <ReservationManage v-if="activeMenu === 'reservation'" />
          <UserManage v-if="activeMenu === 'user'" />
          <ViolationManage v-if="activeMenu === 'violation'" />
          <StatisticsView v-if="activeMenu === 'statistics'" />
        </el-main>
      </el-container>
    </el-container>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import Login from './views/Login.vue'
import SeatManage from './views/SeatManage.vue'
import ReservationManage from './views/ReservationManage.vue'
import UserManage from './views/UserManage.vue'
import ViolationManage from './views/ViolationManage.vue'
import StatisticsView from './views/StatisticsView.vue'

const isLoggedIn = ref(false)
const activeMenu = ref('seat')
const adminUsername = ref('')

const handleLoginSuccess = () => {
  isLoggedIn.value = true
  const adminInfo = JSON.parse(localStorage.getItem('adminInfo') || '{}')
  adminUsername.value = adminInfo.username || '管理员'
}

const handleLogout = () => {
  localStorage.removeItem('adminToken')
  localStorage.removeItem('adminInfo')
  isLoggedIn.value = false
  ElMessage.success('已退出登录')
}

const handleMenuSelect = (index) => {
  if (index === 'logout') {
    handleLogout()
  } else {
    activeMenu.value = index
  }
}

onMounted(() => {
  const token = localStorage.getItem('adminToken')
  if (token) {
    isLoggedIn.value = true
    const adminInfo = JSON.parse(localStorage.getItem('adminInfo') || '{}')
    adminUsername.value = adminInfo.username || '管理员'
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

.logo {
  color: #fff;
  font-size: 18px;
  font-weight: bold;
  text-align: center;
  padding: 20px 0;
  border-bottom: 1px solid #666;
  margin-bottom: 10px;
}

.el-menu-item {
  font-size: 14px;
}
</style>
