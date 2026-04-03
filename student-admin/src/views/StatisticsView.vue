<template>
  <div>
    <el-row :gutter="20" style="margin-bottom: 20px">
      <el-col :span="6">
        <el-card shadow="hover">
          <div class="stat-card">
            <div class="stat-value">{{ stats.totalSeats }}</div>
            <div class="stat-label">总座位数</div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover">
          <div class="stat-card">
            <div class="stat-value">{{ stats.todayReservations }}</div>
            <div class="stat-label">今日预约</div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover">
          <div class="stat-card">
            <div class="stat-value">{{ stats.totalStudents }}</div>
            <div class="stat-label">学生总数</div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover">
          <div class="stat-card">
            <div class="stat-value">{{ stats.occupancyRate }}%</div>
            <div class="stat-label">今日上座率</div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" style="margin-bottom: 20px">
      <el-col :span="12">
        <el-card>
          <template #header>
            <span>时段分布</span>
          </template>
          <div class="chart-container">
            <div v-for="item in hourlyData" :key="item.hour" class="hour-bar">
              <div class="hour-label">{{ item.hour }}</div>
              <div class="hour-count" :style="{ width: getBarWidth(item.count) + '%' }">{{ item.count }}</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card>
          <template #header>
            <span>信用等级分布</span>
          </template>
          <div class="credit-distribution">
            <div class="credit-item">
              <el-tag type="success" size="large">优秀 (≥90分)</el-tag>
              <span class="credit-count">{{ creditData.excellent || 0 }}人</span>
            </div>
            <div class="credit-item">
              <el-tag type="primary" size="large">良好 (70-89分)</el-tag>
              <span class="credit-count">{{ creditData.good || 0 }}人</span>
            </div>
            <div class="credit-item">
              <el-tag type="warning" size="large">一般 (50-69分)</el-tag>
              <span class="credit-count">{{ creditData.fair || 0 }}人</span>
            </div>
            <div class="credit-item">
              <el-tag type="danger" size="large">较差 (&lt;50分)</el-tag>
              <span class="credit-count">{{ creditData.poor || 0 }}人</span>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20">
      <el-col :span="24">
        <el-card>
          <template #header>
            <span>最近预约记录</span>
          </template>
          <el-table :data="recentReservations" border style="width: 100%">
            <el-table-column prop="id" label="ID" width="60" />
            <el-table-column prop="userName" label="用户" width="150" />
            <el-table-column prop="seatNo" label="座位" width="100" />
            <el-table-column prop="date" label="日期" width="120" />
            <el-table-column prop="time" label="时间段" width="150" />
            <el-table-column prop="status" label="状态" width="100">
              <template #default="{ row }">
                <el-tag v-if="row.status === 0" type="info">待签到</el-tag>
                <el-tag v-else-if="row.status === 1" type="success">进行中</el-tag>
                <el-tag v-else-if="row.status === 2">已完成</el-tag>
                <el-tag v-else-if="row.status === 3" type="warning">已取消</el-tag>
                <el-tag v-else-if="row.status === 4" type="danger">违约</el-tag>
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import axios from 'axios'

const stats = ref({
  totalSeats: 0,
  todayReservations: 0,
  totalStudents: 0,
  totalViolations: 0,
  occupancyRate: 0
})

const hourlyData = ref([])
const creditData = ref({})
const recentReservations = ref([])
const maxHourlyCount = ref(1)

const loadOverview = async () => {
  try {
    const result = await axios.get('http://localhost:8080/api/statistics/overview')
    stats.value = result.data
  } catch (error) {
    console.error('加载概览失败', error)
  }
}

const loadHourlyStats = async () => {
  try {
    const result = await axios.get('http://localhost:8080/api/statistics/hourly')
    hourlyData.value = result.data.data
    maxHourlyCount.value = Math.max(...hourlyData.value.map(item => item.count), 1)
  } catch (error) {
    console.error('加载时段统计失败', error)
  }
}

const loadCreditDistribution = async () => {
  try {
    const result = await axios.get('http://localhost:8080/api/statistics/credit-distribution')
    creditData.value = result.data.distribution
  } catch (error) {
    console.error('加载信用分布失败', error)
  }
}

const loadRecentReservations = async () => {
  try {
    const result = await axios.get('http://localhost:8080/api/statistics/recent-reservations')
    recentReservations.value = result.data.data
  } catch (error) {
    console.error('加载最近预约失败', error)
  }
}

const getBarWidth = (count) => {
  return (count / maxHourlyCount.value) * 100
}

onMounted(() => {
  loadOverview()
  loadHourlyStats()
  loadCreditDistribution()
  loadRecentReservations()
})
</script>

<style scoped>
.stat-card {
  text-align: center;
  padding: 10px;
}

.stat-value {
  font-size: 32px;
  font-weight: bold;
  color: #409EFF;
  margin-bottom: 10px;
}

.stat-label {
  font-size: 14px;
  color: #909399;
}

.chart-container {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.hour-bar {
  display: flex;
  align-items: center;
  gap: 10px;
}

.hour-label {
  width: 50px;
  font-size: 12px;
  color: #606266;
}

.hour-count {
  height: 24px;
  background-color: #409EFF;
  color: white;
  display: flex;
  align-items: center;
  justify-content: flex-end;
  padding-right: 8px;
  font-size: 12px;
  border-radius: 4px;
  min-width: 30px;
}

.credit-distribution {
  display: flex;
  flex-direction: column;
  gap: 15px;
}

.credit-item {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.credit-count {
  font-size: 18px;
  font-weight: bold;
  color: #303133;
}
</style>
