<template>
  <div>
    <el-card>
      <template #header>
        <div style="display: flex; justify-content: space-between; align-items: center">
          <span>预约列表</span>
          <el-button type="primary" @click="showAddDialog">创建预约</el-button>
        </div>
      </template>

      <div style="margin-bottom: 15px; display: flex; gap: 10px">
        <el-input v-model="searchKeyword" placeholder="搜索用户或座位" style="width: 200px" clearable @clear="handleSearch" @keyup.enter="handleSearch" />
        <el-select v-model="searchStatus" placeholder="选择状态" style="width: 150px" clearable @change="handleSearch">
          <el-option label="全部" value="" />
          <el-option label="待签到" value="0" />
          <el-option label="进行中" value="1" />
          <el-option label="已完成" value="2" />
          <el-option label="已取消" value="3" />
          <el-option label="违约" value="4" />
        </el-select>
        <el-date-picker v-model="searchDate" placeholder="选择日期" format="YYYY-MM-DD" value-format="YYYY-MM-DD" style="width: 150px" clearable @change="handleSearch" />
        <el-button type="primary" @click="handleSearch">搜索</el-button>
        <el-button @click="handleReset">重置</el-button>
      </div>

      <el-table v-loading="loading" :data="reservationList" border style="width: 100%; table-layout: fixed; height: 500px">
        <el-table-column prop="id" label="ID" width="60" />
        <el-table-column prop="userName" label="用户" width="150" />
        <el-table-column prop="seatNo" label="座位" width="100" />
        <el-table-column prop="reservationDate" label="预约日期" width="120" />
        <el-table-column label="时间段" width="150">
          <template #default="{ row }">
            {{ row.startTime }} - {{ row.endTime }}
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag v-if="row.status === 0" type="info">待签到</el-tag>
            <el-tag v-else-if="row.status === 1" type="success">进行中</el-tag>
            <el-tag v-else-if="row.status === 2" type="">已完成</el-tag>
            <el-tag v-else-if="row.status === 3" type="warning">已取消</el-tag>
            <el-tag v-else-if="row.status === 4" type="danger">违约</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="checkinTime" label="签到时间" width="160" />
        <el-table-column prop="checkoutTime" label="签退时间" width="160" />
        <el-table-column label="操作" width="200">
          <template #default="{ row }">
            <el-button v-if="row.status === 0" size="small" type="success" @click="handleCheckin(row.id)">签到</el-button>
            <el-button v-if="row.status === 1" size="small" type="primary" @click="handleCheckout(row.id)">签退</el-button>
            <el-button v-if="row.status === 0 || row.status === 1" size="small" type="warning" @click="handleCancel(row.id)">取消</el-button>
            <el-button size="small" type="danger" @click="handleDelete(row.id)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <div style="margin-top: 20px; display: flex; justify-content: flex-end">
        <el-pagination
          v-model:current-page="currentPage"
          v-model:page-size="pageSize"
          :page-sizes="[10, 20, 50, 100]"
          :total="total"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
        />
      </div>
    </el-card>

    <el-dialog v-model="dialogVisible" title="创建预约" width="500px">
      <el-form :model="reservationForm" label-width="80px">
        <el-form-item label="用户ID">
          <el-input-number v-model="reservationForm.userId" :min="1" />
        </el-form-item>
        <el-form-item label="座位ID">
          <el-input-number v-model="reservationForm.seatId" :min="1" />
        </el-form-item>
        <el-form-item label="预约日期">
          <el-date-picker v-model="reservationForm.reservationDate" type="date" placeholder="选择日期" format="YYYY-MM-DD" value-format="YYYY-MM-DD" />
        </el-form-item>
        <el-form-item label="开始时间">
          <el-time-select v-model="reservationForm.startTime" placeholder="选择时间" start="08:00" step="01:00" end="20:00" />
        </el-form-item>
        <el-form-item label="结束时间">
          <el-time-select v-model="reservationForm.endTime" placeholder="选择时间" start="08:00" step="01:00" end="21:00" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSave">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { reservationApi } from '../api'

const reservationList = ref([])
const dialogVisible = ref(false)
const loading = ref(false)
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)
const searchKeyword = ref('')
const searchStatus = ref('')
const searchDate = ref('')
const allReservationList = ref([])

const reservationForm = ref({
  userId: 1,
  seatId: 1,
  reservationDate: '',
  startTime: '08:00',
  endTime: '12:00',
  status: 0
})

const loadData = async () => {
  loading.value = true
  try {
    allReservationList.value = await reservationApi.list()
    filterData()
  } catch (error) {
    ElMessage.error('加载预约列表失败')
  } finally {
    loading.value = false
  }
}

const filterData = () => {
  let filtered = allReservationList.value
  if (searchKeyword.value) {
    const keyword = searchKeyword.value.toLowerCase()
    filtered = filtered.filter(res =>
      res.userName.toLowerCase().includes(keyword) ||
      res.seatNo.toLowerCase().includes(keyword)
    )
  }
  if (searchStatus.value !== '') {
    filtered = filtered.filter(res => res.status === parseInt(searchStatus.value))
  }
  if (searchDate.value) {
    filtered = filtered.filter(res => res.reservationDate === searchDate.value)
  }
  total.value = filtered.length
  const start = (currentPage.value - 1) * pageSize.value
  const end = start + pageSize.value
  reservationList.value = filtered.slice(start, end)
}

const handleSearch = () => {
  currentPage.value = 1
  filterData()
}

const handleReset = () => {
  searchKeyword.value = ''
  searchStatus.value = ''
  searchDate.value = ''
  currentPage.value = 1
  filterData()
}

const handleSizeChange = (val) => {
  pageSize.value = val
  filterData()
}

const handleCurrentChange = (val) => {
  currentPage.value = val
  filterData()
}

const showAddDialog = () => {
  reservationForm.value = {
    userId: 1,
    seatId: 1,
    reservationDate: '',
    startTime: '08:00',
    endTime: '12:00',
    status: 0
  }
  dialogVisible.value = true
}

const handleSave = async () => {
  try {
    const result = await reservationApi.create(reservationForm.value)
    if (result.success) {
      ElMessage.success(result.message)
      dialogVisible.value = false
      loadData()
    } else {
      ElMessage.error(result.message)
    }
  } catch (error) {
    ElMessage.error('创建预约失败')
  }
}

const handleCheckin = async (id) => {
  try {
    const result = await reservationApi.checkin(id)
    if (result.success) {
      ElMessage.success(result.message)
      loadData()
    } else {
      ElMessage.error(result.message)
    }
  } catch (error) {
    ElMessage.error('签到失败')
  }
}

const handleCheckout = async (id) => {
  try {
    const result = await reservationApi.checkout(id)
    if (result.success) {
      ElMessage.success(result.message)
      loadData()
    } else {
      ElMessage.error(result.message)
    }
  } catch (error) {
    ElMessage.error('签退失败')
  }
}

const handleCancel = async (id) => {
  try {
    const result = await reservationApi.adminCancel(id)
    if (result.success) {
      ElMessage.success(result.message)
      loadData()
    } else {
      ElMessage.error(result.message)
    }
  } catch (error) {
    ElMessage.error('取消预约失败')
  }
}

const handleDelete = async (id) => {
  try {
    await reservationApi.delete(id)
    ElMessage.success('删除成功')
    loadData()
  } catch (error) {
    ElMessage.error('删除失败')
  }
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
