<template>
  <div>
    <el-card>
      <template #header>
        <div style="display: flex; justify-content: space-between; align-items: center">
          <span>违规记录</span>
          <el-button type="primary" @click="loadData">刷新列表</el-button>
        </div>
      </template>

      <div style="margin-bottom: 15px; display: flex; gap: 10px">
        <el-input v-model="searchKeyword" placeholder="搜索用户或座位" style="width: 200px" clearable @clear="handleSearch" @keyup.enter="handleSearch" />
        <el-select v-model="searchViolationType" placeholder="违约类型" style="width: 150px" clearable @change="handleSearch">
          <el-option label="全部" value="" />
          <el-option label="未签到" value="1" />
          <el-option label="提前取消" value="2" />
          <el-option label="违规离场" value="3" />
        </el-select>
        <el-select v-model="searchHandleStatus" placeholder="处理状态" style="width: 150px" clearable @change="handleSearch">
          <el-option label="全部" value="" />
          <el-option label="待处理" value="0" />
          <el-option label="已处理" value="1" />
        </el-select>
        <el-button type="primary" @click="handleSearch">搜索</el-button>
        <el-button @click="handleReset">重置</el-button>
      </div>

      <el-table v-loading="loading" :data="violationList" border style="width: 100%; table-layout: fixed; height: 500px">
        <el-table-column prop="id" label="ID" width="60" />
        <el-table-column prop="userName" label="用户" width="150" />
        <el-table-column prop="seatNo" label="座位" width="100" />
        <el-table-column prop="reservationId" label="预约ID" width="80" />
        <el-table-column prop="violationType" label="违约类型" width="120">
          <template #default="{ row }">
            <el-tag v-if="row.violationType === 1" type="danger">未签到</el-tag>
            <el-tag v-else-if="row.violationType === 2" type="warning">提前取消</el-tag>
            <el-tag v-else-if="row.violationType === 3" type="danger">违规离场</el-tag>
            <el-tag v-else>其他</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="deductionScore" label="扣分" width="80">
          <template #default="{ row }">
            <span style="color: #F56C6C">-{{ row.deductionScore }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="description" label="说明" />
        <el-table-column prop="handleStatus" label="处理状态" width="100">
          <template #default="{ row }">
            <el-tag v-if="row.handleStatus === 0" type="warning">待处理</el-tag>
            <el-tag v-else type="success">已处理</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="160" />
        <el-table-column label="操作" width="100">
          <template #default="{ row }">
            <el-button v-if="row.handleStatus === 0" size="small" type="success" @click="handleViolation(row.id)">处理</el-button>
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
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import axios from 'axios'

const violationList = ref([])
const loading = ref(false)
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)
const searchKeyword = ref('')
const searchViolationType = ref('')
const searchHandleStatus = ref('')
const allViolationList = ref([])

const loadData = async () => {
  loading.value = true
  try {
    const res = await axios.get('http://localhost:8080/api/violation/list')
    allViolationList.value = res.data
    filterData()
  } catch (error) {
    ElMessage.error('加载违规记录失败')
  } finally {
    loading.value = false
  }
}

const filterData = () => {
  let filtered = allViolationList.value
  if (searchKeyword.value) {
    const keyword = searchKeyword.value.toLowerCase()
    filtered = filtered.filter(v =>
      v.userName.toLowerCase().includes(keyword) ||
      v.seatNo.toLowerCase().includes(keyword)
    )
  }
  if (searchViolationType.value !== '') {
    filtered = filtered.filter(v => v.violationType === parseInt(searchViolationType.value))
  }
  if (searchHandleStatus.value !== '') {
    filtered = filtered.filter(v => v.handleStatus === parseInt(searchHandleStatus.value))
  }
  total.value = filtered.length
  const start = (currentPage.value - 1) * pageSize.value
  const end = start + pageSize.value
  violationList.value = filtered.slice(start, end)
}

const handleSearch = () => {
  currentPage.value = 1
  filterData()
}

const handleReset = () => {
  searchKeyword.value = ''
  searchViolationType.value = ''
  searchHandleStatus.value = ''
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

const handleViolation = async (id) => {
  try {
    const result = await axios.put(`http://localhost:8080/api/violation/handle/${id}`)
    if (result.data.success) {
      ElMessage.success('处理成功')
      loadData()
    } else {
      ElMessage.error(result.data.message)
    }
  } catch (error) {
    ElMessage.error('处理失败')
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
