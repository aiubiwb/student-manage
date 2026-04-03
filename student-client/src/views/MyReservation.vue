<template>
  <div>
    <el-card>
      <template #header>
        <span>我的预约</span>
      </template>

      <el-tabs v-model="activeTab" @tab-change="handleTabChange">
        <el-tab-pane label="待签到" name="pending">
          <el-table v-loading="loading" :data="pendingReservations" border style="width: 100%; table-layout: fixed">
            <el-table-column prop="id" label="预约ID" width="80" />
            <el-table-column prop="seatNo" label="座位编号" width="80" />
            <el-table-column prop="reservationDate" label="日期" width="120" />
            <el-table-column label="时间段" width="150">
              <template #default="{ row }">
                {{ formatTime(row.startTime) }} - {{ formatTime(row.endTime) }}
              </template>
            </el-table-column>
            <el-table-column prop="status" label="状态" width="100">
              <template #default="{ row }">
                <el-tag type="info">待签到</el-tag>
              </template>
            </el-table-column>
            <el-table-column label="操作" width="200">
              <template #default="{ row }">
                <el-button size="small" type="success" @click="handleCheckin(row.id)">签到</el-button>
                <el-button size="small" type="warning" @click="handleCancel(row.id)">取消</el-button>
              </template>
            </el-table-column>
          </el-table>
          <div style="margin-top: 20px; display: flex; justify-content: flex-end">
            <el-pagination
              v-model:current-page="pendingPage"
              v-model:page-size="pageSize"
              :page-sizes="[5, 10, 20, 50]"
              :total="pendingTotal"
              layout="total, sizes, prev, pager, next, jumper"
              @size-change="loadPendingData"
              @current-change="loadPendingData"
            />
          </div>
        </el-tab-pane>

        <el-tab-pane label="进行中" name="active">
          <el-table v-loading="loading" :data="activeReservations" border style="width: 100%; table-layout: fixed">
            <el-table-column prop="id" label="预约ID" width="80" />
            <el-table-column prop="seatNo" label="座位编号" width="80" />
            <el-table-column prop="reservationDate" label="日期" width="120" />
            <el-table-column label="时间段" width="150">
              <template #default="{ row }">
                {{ row.startTime }} - {{ row.endTime }}
              </template>
            </el-table-column>
            <el-table-column prop="checkinTime" label="签到时间" width="160" />
            <el-table-column label="操作">
              <template #default="{ row }">
                <el-button size="small" type="primary" @click="handleCheckout(row.id)">签退</el-button>
              </template>
            </el-table-column>
          </el-table>
          <div style="margin-top: 20px; display: flex; justify-content: flex-end">
            <el-pagination
              v-model:current-page="activePage"
              v-model:page-size="pageSize"
              :page-sizes="[5, 10, 20, 50]"
              :total="activeTotal"
              layout="total, sizes, prev, pager, next, jumper"
              @size-change="loadActiveData"
              @current-change="loadActiveData"
            />
          </div>
        </el-tab-pane>

        <el-tab-pane label="已完成" name="completed">
          <el-table v-loading="loading" :data="completedReservations" border style="width: 100%; table-layout: fixed">
            <el-table-column prop="id" label="预约ID" width="80" />
            <el-table-column prop="seatNo" label="座位编号" width="80" />
            <el-table-column prop="reservationDate" label="日期" width="120" />
            <el-table-column label="时间段" width="150">
              <template #default="{ row }">
                {{ row.startTime }} - {{ row.endTime }}
              </template>
            </el-table-column>
            <el-table-column prop="status" label="状态">
              <template #default="{ row }">
                <el-tag>已完成</el-tag>
              </template>
            </el-table-column>
          </el-table>
          <div style="margin-top: 20px; display: flex; justify-content: flex-end">
            <el-pagination
              v-model:current-page="completedPage"
              v-model:page-size="pageSize"
              :page-sizes="[5, 10, 20]"
              :total="completedTotal"
              layout="total, prev, pager, next"
              @current-change="loadCompletedData"
            />
          </div>
        </el-tab-pane>

        <el-tab-pane label="已取消/违约" name="cancelled">
          <el-table v-loading="loading" :data="cancelledReservations" border style="width: 100%; table-layout: fixed">
            <el-table-column prop="id" label="预约ID" width="80" />
            <el-table-column prop="seatNo" label="座位编号" width="80" />
            <el-table-column prop="reservationDate" label="日期" width="120" />
            <el-table-column label="时间段" width="150">
              <template #default="{ row }">
                {{ row.startTime }} - {{ row.endTime }}
              </template>
            </el-table-column>
            <el-table-column prop="status" label="状态">
              <template #default="{ row }">
                <el-tag v-if="row.status === 3" type="warning">已取消</el-tag>
                <el-tag v-else-if="row.status === 4" type="danger">违约</el-tag>
              </template>
            </el-table-column>
          </el-table>
          <div style="margin-top: 20px; display: flex; justify-content: flex-end">
            <el-pagination
              v-model:current-page="cancelledPage"
              v-model:page-size="pageSize"
              :page-sizes="[5, 10, 20, 50]"
              :total="cancelledTotal"
              layout="total, sizes, prev, pager, next, jumper"
              @size-change="loadCancelledData"
              @current-change="loadCancelledData"
            />
          </div>
        </el-tab-pane>
      </el-tabs>
    </el-card>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { reservationApi } from '../api'

const props = defineProps({
  userId: {
    type: Number,
    required: true
  }
})

const loading = ref(false)
const allReservations = ref([])
const activeTab = ref('pending')
const pageSize = ref(10)

const pendingPage = ref(1)
const pendingTotal = ref(0)
const pendingReservations = computed(() => {
  const filtered = allReservations.value.filter(r => r.status === 0)
  pendingTotal.value = filtered.length
  const start = (pendingPage.value - 1) * pageSize.value
  return filtered.slice(start, start + pageSize.value)
})

const activePage = ref(1)
const activeTotal = ref(0)
const activeReservations = computed(() => {
  const filtered = allReservations.value.filter(r => r.status === 1)
  activeTotal.value = filtered.length
  const start = (activePage.value - 1) * pageSize.value
  return filtered.slice(start, start + pageSize.value)
})

const completedPage = ref(1)
const completedTotal = ref(0)
const completedReservations = computed(() => {
  const filtered = allReservations.value.filter(r => r.status === 2)
  completedTotal.value = filtered.length
  const start = (completedPage.value - 1) * pageSize.value
  return filtered.slice(start, start + pageSize.value)
})

const cancelledPage = ref(1)
const cancelledTotal = ref(0)
const cancelledReservations = computed(() => {
  const filtered = allReservations.value.filter(r => r.status === 3 || r.status === 4)
  cancelledTotal.value = filtered.length
  const start = (cancelledPage.value - 1) * pageSize.value
  return filtered.slice(start, start + pageSize.value)
})

const loadData = async () => {
  loading.value = true
  try {
    const result = await reservationApi.list()
    allReservations.value = result.data.filter(r => r.userId === props.userId)
  } catch (error) {
    ElMessage.error('加载预约记录失败')
  } finally {
    loading.value = false
  }
}

const loadPendingData = () => {
  pendingPage.value = 1
}
const loadActiveData = () => {
  activePage.value = 1
}
const loadCompletedData = () => {
  completedPage.value = 1
}
const loadCancelledData = () => {
  cancelledPage.value = 1
}

const handleTabChange = () => {
  pendingPage.value = 1
  activePage.value = 1
  completedPage.value = 1
  cancelledPage.value = 1
}

const emit = defineEmits(['refresh-user'])

const handleCheckin = async (id) => {
  try {
    const result = await reservationApi.checkin(id)
    if (result.data.success) {
      ElMessage.success(result.data.message)
      loadData()
    } else {
      ElMessage.error(result.data.message)
    }
  } catch (error) {
    ElMessage.error('签到失败')
  }
}

const handleCheckout = async (id) => {
  try {
    const result = await reservationApi.checkout(id)
    if (result.data.success) {
      ElMessage.success(result.data.message)
      loadData()
    } else {
      ElMessage.error(result.data.message)
    }
  } catch (error) {
    ElMessage.error('签退失败')
  }
}

const handleCancel = async (id) => {
  try {
    await ElMessageBox.confirm(
      '取消预约将扣除10分信用分，确认取消吗？',
      '取消预约',
      {
        confirmButtonText: '确认',
        cancelButtonText: '取消',
        type: 'warning',
      }
    )
    const result = await reservationApi.cancel(id)
    if (result.data.success) {
      ElMessage.success(result.data.message)
      loadData()
      emit('refresh-user', result.data.newCredit)
    } else {
      ElMessage.error(result.data.message)
    }
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('取消预约失败')
    }
  }
}

const formatTime = (time) => {
  if (!time) return ''
  if (typeof time === 'string') {
    return time.substring(0, 5)
  }
  return time
}

onMounted(() => {
  loadData()
})
</script>

<style scoped>
:deep(.el-table .cell) {
  display: flex;
  align-items: center;
  justify-content: center;
}
:deep(.el-tag) {
  display: inline-flex;
  align-items: center;
  height: 24px;
  line-height: 24px;
}
:deep(.el-button) {
  height: 28px;
  padding: 0 12px;
}
:deep(.el-table td.el-table__cell) {
  padding: 8px 0;
}
:deep(.el-table th.el-table__cell) {
  padding: 12px 0;
}
</style>
