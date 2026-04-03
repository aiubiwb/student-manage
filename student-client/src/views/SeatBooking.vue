<template>
  <div>
    <el-card>
      <template #header>
        <span>选择座位</span>
      </template>

      <el-row :gutter="20" style="margin-bottom: 20px">
        <el-col :span="24">
          <el-date-picker
            v-model="selectedDate"
            type="date"
            placeholder="选择预约日期"
            format="YYYY-MM-DD"
            value-format="YYYY-MM-DD"
            style="width: 200px"
            :disabled-date="disabledDate"
          />
          <el-select v-model="selectedFloor" placeholder="选择楼层" style="width: 120px; margin-left: 10px">
            <el-option label="全部楼层" :value="0" />
            <el-option label="1楼" :value="1" />
            <el-option label="2楼" :value="2" />
            <el-option label="3楼" :value="3" />
            <el-option label="4楼" :value="4" />
          </el-select>
          <el-select v-model="selectedZone" placeholder="选择区域" style="width: 120px; margin-left: 10px">
            <el-option label="全部区域" value="" />
            <el-option label="靠窗" value="靠窗" />
            <el-option label="独立" value="独立" />
            <el-option label="普通" value="普通" />
          </el-select>
          <el-button type="primary" style="margin-left: 10px" @click="loadSeats">查询座位</el-button>
        </el-col>
      </el-row>

      <div class="seat-grid">
        <div
          v-for="seat in filteredSeats"
          :key="seat.id"
          class="seat-item"
          :class="getSeatClass(seat)"
          @click="handleSeatClick(seat)"
        >
          <div class="seat-no">{{ seat.seatNo }}</div>
          <div class="seat-zone">{{ seat.zone }}</div>
          <div class="seat-floor">{{ seat.floor }}楼</div>
        </div>
      </div>

      <div style="margin-top: 20px; text-align: center">
        <el-tag type="success" style="margin-right: 20px">可用</el-tag>
        <el-tag type="danger" style="margin-right: 20px">已占</el-tag>
        <el-tag type="warning" style="margin-right: 20px">维护中</el-tag>
        <el-tag type="info">禁用</el-tag>
      </div>
    </el-card>

    <el-dialog v-model="bookingDialogVisible" title="预约座位" width="500px">
      <el-form :model="bookingForm" label-width="80px">
        <el-form-item label="座位编号">
          <el-input v-model="bookingForm.seatNo" disabled />
        </el-form-item>
        <el-form-item label="预约日期">
          <el-input v-model="bookingForm.date" disabled />
        </el-form-item>
        <el-form-item label="开始时间">
          <el-time-select
            v-model="bookingForm.startTime"
            placeholder="选择开始时间"
            :start="minStartTime"
            step="00:30"
            end="23:30"
          />
        </el-form-item>
        <el-form-item label="结束时间">
          <el-time-select
            v-model="bookingForm.endTime"
            placeholder="选择结束时间"
            :start="bookingForm.startTime"
            step="00:30"
            end="23:59"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="bookingDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleBooking">确认预约</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { seatApi, reservationApi } from '../api'

const props = defineProps({
  userId: {
    type: Number,
    required: true
  }
})

const emit = defineEmits(['booking-success'])

const seats = ref([])
const selectedDate = ref('')
const selectedFloor = ref(0)
const selectedZone = ref('')
const bookingDialogVisible = ref(false)

const bookingForm = ref({
  seatId: null,
  seatNo: '',
  date: '',
  startTime: '',
  endTime: ''
})

const getDefaultStartTime = () => {
  const now = new Date()
  const hours = now.getHours()
  const minutes = now.getMinutes()
  if (minutes > 0) {
    return String(hours + 1).padStart(2, '0') + ':00'
  }
  return String(hours).padStart(2, '0') + ':00'
}

const getDefaultEndTime = () => {
  return '23:59'
}

const filteredSeats = computed(() => {
  let result = seats.value
  if (selectedFloor.value !== 0) {
    result = result.filter(s => s.floor === selectedFloor.value)
  }
  if (selectedZone.value) {
    result = result.filter(s => s.zone === selectedZone.value)
  }
  return result
})

const minStartTime = computed(() => {
  if (!selectedDate.value) return '08:00'
  const today = new Date().toISOString().split('T')[0]
  if (selectedDate.value === today) {
    return getDefaultStartTime()
  }
  return '08:00'
})

const disabledDate = (date) => {
  const today = new Date()
  today.setHours(0, 0, 0, 0)
  return date < today
}

const loadSeats = async () => {
  try {
    const result = await seatApi.list()
    seats.value = result.data
    ElMessage.success('座位加载成功')
  } catch (error) {
    ElMessage.error('加载座位失败')
  }
}

const getSeatClass = (seat) => {
  if (seat.status === 0) return 'seat-available'
  if (seat.status === 1) return 'seat-occupied'
  if (seat.status === 2) return 'seat-maintenance'
  return 'seat-disabled'
}

const handleSeatClick = (seat) => {
  if (seat.status !== 0) {
    ElMessage.warning('该座位不可预约')
    return
  }
  bookingForm.value = {
    seatId: seat.id,
    seatNo: seat.seatNo,
    date: selectedDate.value,
    startTime: getDefaultStartTime(),
    endTime: getDefaultEndTime()
  }
  bookingDialogVisible.value = true
}

const handleBooking = async () => {
  if (!bookingForm.value.startTime || !bookingForm.value.endTime) {
    ElMessage.warning('请选择开始时间和结束时间')
    return
  }
  if (bookingForm.value.startTime >= bookingForm.value.endTime) {
    ElMessage.warning('结束时间必须晚于开始时间')
    return
  }
  try {
    const result = await reservationApi.create({
      userId: props.userId,
      seatId: bookingForm.value.seatId,
      reservationDate: bookingForm.value.date,
      startTime: bookingForm.value.startTime,
      endTime: bookingForm.value.endTime
    })
    if (result.data.success) {
      ElMessage.success(result.data.message)
      bookingDialogVisible.value = false
      loadSeats()
      emit('booking-success')
    } else {
      ElMessage.error(result.data.message)
    }
  } catch (error) {
    ElMessage.error('预约失败')
  }
}

onMounted(() => {
  const today = new Date()
  selectedDate.value = today.toISOString().split('T')[0]
  loadSeats()
})
</script>

<style scoped>
.seat-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(100px, 1fr));
  gap: 15px;
  margin-top: 20px;
}

.seat-item {
  padding: 15px;
  border-radius: 8px;
  text-align: center;
  cursor: pointer;
  transition: all 0.3s;
}

.seat-item:hover {
  transform: scale(1.05);
}

.seat-available {
  background-color: #f0f9eb;
  border: 2px solid #67c23a;
}

.seat-occupied {
  background-color: #fef0f0;
  border: 2px solid #f56c6c;
  cursor: not-allowed;
}

.seat-maintenance {
  background-color: #fdf6ec;
  border: 2px solid #e6a23c;
  cursor: not-allowed;
}

.seat-disabled {
  background-color: #f4f4f5;
  border: 2px solid #909399;
  cursor: not-allowed;
}

.seat-no {
  font-size: 16px;
  font-weight: bold;
  margin-bottom: 5px;
}

.seat-zone {
  font-size: 12px;
  color: #606266;
}

.seat-floor {
  font-size: 11px;
  color: #909399;
}
</style>
