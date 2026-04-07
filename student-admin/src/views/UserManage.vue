<template>
  <div>
    <el-card>
      <template #header>
        <div style="display: flex; justify-content: space-between; align-items: center">
          <span>用户列表</span>
          <el-button type="primary" @click="showAddDialog">添加用户</el-button>
        </div>
      </template>

      <div style="margin-bottom: 15px; display: flex; gap: 10px">
        <el-input v-model="searchKeyword" placeholder="搜索昵称或手机号" style="width: 200px" clearable @clear="handleSearch" @keyup.enter="handleSearch" />
        <el-button type="primary" @click="handleSearch">搜索</el-button>
        <el-button @click="handleReset">重置</el-button>
      </div>

      <el-table v-loading="loading" :data="userList" border style="width: 100%; table-layout: fixed; height: 500px">
        <el-table-column prop="id" label="ID" width="60" />
        <el-table-column prop="nickname" label="昵称" width="120" />
        <el-table-column prop="phone" label="手机号" width="120" />
        <el-table-column prop="creditScore" label="信用分" width="80">
          <template #default="{ row }">
            <el-tag v-if="row.creditScore >= 80" type="success">{{ row.creditScore }}</el-tag>
            <el-tag v-else-if="row.creditScore >= 60" type="warning">{{ row.creditScore }}</el-tag>
            <el-tag v-else type="danger">{{ row.creditScore }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="80">
          <template #default="{ row }">
            <el-tag v-if="row.status === 0" type="success">正常</el-tag>
            <el-tag v-else type="danger">拉黑</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="role" label="角色" width="80">
          <template #default="{ row }">
            <el-tag v-if="row.role === 'admin'" type="danger">管理员</el-tag>
            <el-tag v-else type="info">学生</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="注册时间" />
        <el-table-column label="操作" width="250">
          <template #default="{ row }">
            <el-button size="small" @click="handleEdit(row)">编辑</el-button>
            <el-button size="small" type="warning" @click="handleResetPassword(row)">重置密码</el-button>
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
      <el-form :model="userForm" label-width="80px">
        <el-form-item label="昵称">
          <el-input v-model="userForm.nickname" placeholder="请输入昵称" />
        </el-form-item>
        <el-form-item label="手机号">
          <el-input v-model="userForm.phone" placeholder="请输入手机号" />
        </el-form-item>
        <el-form-item label="信用分">
          <el-input-number v-model="userForm.creditScore" :min="0" :max="100" />
        </el-form-item>
        <el-form-item label="角色">
          <el-select v-model="userForm.role">
            <el-option label="学生" value="student" />
            <el-option label="管理员" value="admin" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="userForm.status">
            <el-option label="正常" :value="0" />
            <el-option label="拉黑" :value="1" />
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
import { userApi } from '../api'

const userList = ref([])
const loading = ref(false)
const dialogVisible = ref(false)
const dialogTitle = ref('添加用户')
const isEdit = ref(false)
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)
const searchKeyword = ref('')
const allUserList = ref([])

const userForm = ref({
  id: null,
  nickname: '',
  phone: '',
  creditScore: 100,
  role: 'student',
  status: 0
})

const loadData = async () => {
  loading.value = true
  try {
    allUserList.value = await userApi.list()
    filterData()
  } catch (error) {
    ElMessage.error('加载用户列表失败')
  } finally {
    loading.value = false
  }
}

const filterData = () => {
  const keyword = searchKeyword.value.toLowerCase()
  const filtered = allUserList.value.filter(user =>
    user.nickname.toLowerCase().includes(keyword) ||
    user.phone.toLowerCase().includes(keyword)
  )
  total.value = filtered.length
  const start = (currentPage.value - 1) * pageSize.value
  const end = start + pageSize.value
  userList.value = filtered.slice(start, end)
}

const handleSearch = () => {
  currentPage.value = 1
  filterData()
}

const handleReset = () => {
  searchKeyword.value = ''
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
  dialogTitle.value = '添加用户'
  isEdit.value = false
  userForm.value = { id: null, nickname: '', phone: '', creditScore: 100, role: 'student', status: 0 }
  dialogVisible.value = true
}

const handleEdit = (row) => {
  dialogTitle.value = '编辑用户'
  isEdit.value = true
  userForm.value = { ...row }
  dialogVisible.value = true
}

const handleSave = async () => {
  try {
    if (isEdit.value) {
      await userApi.update(userForm.value)
      ElMessage.success('更新成功')
    } else {
      await userApi.add(userForm.value)
      ElMessage.success('添加成功')
    }
    dialogVisible.value = false
    loadData()
  } catch (error) {
    ElMessage.error('操作失败')
  }
}

const handleResetPassword = async (row) => {
  try {
    await ElMessageBox.confirm(`确定重置用户"${row.nickname}"的密码吗？重置后密码为：123456`, '提示', { type: 'warning' })
    await userApi.resetPassword(row.id)
    ElMessage.success('密码已重置为：123456')
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('重置失败')
    }
  }
}

const handleDelete = async (id) => {
  try {
    await ElMessageBox.confirm('确定删除这个用户吗?', '提示', { type: 'warning' })
    await userApi.delete(id)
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
