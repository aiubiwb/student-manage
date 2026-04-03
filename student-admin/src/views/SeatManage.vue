<template>
  <div>
    <el-card>
      <template #header>
        <div style="display: flex; justify-content: space-between; align-items: center">
          <span>座位列表</span>
          <el-button type="primary" @click="showAddDialog">添加座位</el-button>
        </div>
      </template>

      <el-table v-loading="loading" :data="seatList" border style="width: 100%; table-layout: fixed; height: 500px">
        <el-table-column prop="id" label="ID" width="60" />
        <el-table-column prop="seatNo" label="座位编号" width="120" />
        <el-table-column prop="floor" label="楼层" width="80" />
        <el-table-column prop="zone" label="区域" width="100">
          <template #default="{ row }">
            <el-tag v-if="row.zone === '靠窗'" type="success">靠窗</el-tag>
            <el-tag v-else-if="row.zone === '独立'" type="warning">独立</el-tag>
            <el-tag v-else>普通</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag v-if="row.status === 0" type="success">可用</el-tag>
            <el-tag v-else-if="row.status === 1" type="danger">已占</el-tag>
            <el-tag v-else-if="row.status === 2" type="warning">维护中</el-tag>
            <el-tag v-else type="info">禁用</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" />
        <el-table-column label="操作" width="150">
          <template #default="{ row }">
            <el-button size="small" @click="handleEdit(row)">编辑</el-button>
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

    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="500px">
      <el-form :model="seatForm" label-width="80px">
        <el-form-item label="座位编号">
          <el-input v-model="seatForm.seatNo" placeholder="如 A-01" />
        </el-form-item>
        <el-form-item label="楼层">
          <el-input-number v-model="seatForm.floor" :min="1" :max="10" />
        </el-form-item>
        <el-form-item label="区域">
          <el-select v-model="seatForm.zone" placeholder="选择区域">
            <el-option label="靠窗" value="靠窗" />
            <el-option label="独立" value="独立" />
            <el-option label="普通" value="普通" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="seatForm.status">
            <el-option label="可用" :value="0" />
            <el-option label="维护中" :value="2" />
            <el-option label="禁用" :value="3" />
          </el-select>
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
import { ElMessage, ElMessageBox } from 'element-plus'
import { seatApi } from '../api'

const seatList = ref([])
const loading = ref(false)
const dialogVisible = ref(false)
const dialogTitle = ref('添加座位')
const isEdit = ref(false)
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)

const seatForm = ref({
  id: null,
  seatNo: '',
  floor: 1,
  zone: '普通',
  status: 0
})

const loadData = async () => {
  loading.value = true
  try {
    const allData = await seatApi.list()
    total.value = allData.length
    const start = (currentPage.value - 1) * pageSize.value
    const end = start + pageSize.value
    seatList.value = allData.slice(start, end)
  } catch (error) {
    ElMessage.error('加载座位列表失败')
  } finally {
    loading.value = false
  }
}

const handleSizeChange = (val) => {
  pageSize.value = val
  loadData()
}

const handleCurrentChange = (val) => {
  currentPage.value = val
  loadData()
}

const showAddDialog = () => {
  dialogTitle.value = '添加座位'
  isEdit.value = false
  seatForm.value = { id: null, seatNo: '', floor: 1, zone: '普通', status: 0 }
  dialogVisible.value = true
}

const handleEdit = (row) => {
  dialogTitle.value = '编辑座位'
  isEdit.value = true
  seatForm.value = { ...row }
  dialogVisible.value = true
}

const handleSave = async () => {
  try {
    if (isEdit.value) {
      await seatApi.update(seatForm.value)
      ElMessage.success('更新成功')
    } else {
      await seatApi.add(seatForm.value)
      ElMessage.success('添加成功')
    }
    dialogVisible.value = false
    loadData()
  } catch (error) {
    ElMessage.error('操作失败')
  }
}

const handleDelete = async (id) => {
  try {
    await ElMessageBox.confirm('确定删除这个座位吗?', '提示', { type: 'warning' })
    await seatApi.delete(id)
    ElMessage.success('删除成功')
    loadData()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('删除失败')
    }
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
