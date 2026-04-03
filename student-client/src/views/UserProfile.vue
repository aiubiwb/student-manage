<template>
  <div>
    <el-card>
      <template #header>
        <span>个人中心</span>
      </template>

      <el-descriptions :column="2" border>
        <el-descriptions-item label="学号">{{ user.studentNo || '未设置' }}</el-descriptions-item>
        <el-descriptions-item label="姓名">{{ user.realName || '未设置' }}</el-descriptions-item>
        <el-descriptions-item label="手机号">{{ user.phone || '未设置' }}</el-descriptions-item>
        <el-descriptions-item label="信用分">
          <el-tag :type="getCreditTagType(user.creditScore)">
            {{ user.creditScore }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="账号状态">
          <el-tag v-if="user.status === 0" type="success">正常</el-tag>
          <el-tag v-else type="danger">拉黑</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="注册时间">{{ user.createTime || '未知' }}</el-descriptions-item>
      </el-descriptions>

      <el-divider />

      <div class="credit-tips">
        <h4>信用分说明</h4>
        <ul>
          <li>初始信用分为 100 分</li>
          <li>违约一次扣 10 分</li>
          <li>信用分低于 60 分将无法预约座位</li>
        </ul>
        <h4 style="margin-top: 15px">信用分恢复方法</h4>
        <ul>
          <li>每天凌晨12点检查前一天记录</li>
          <li>前一天无取消预约、无违约记录，恢复 10 分</li>
          <li>信用分上限为 100 分</li>
        </ul>
      </div>

      <el-divider />

      <div class="violation-info">
        <h4>违约类型</h4>
        <ul>
          <li><el-tag type="danger">未签到</el-tag> - 预约后未在规定时间内签到，扣10分</li>
          <li><el-tag type="warning">提前取消</el-tag> - 距预约开始不足2小时取消，扣5分</li>
          <li><el-tag type="danger">违规离场</el-tag> - 预约时间内提前离开，扣5分</li>
        </ul>
      </div>
    </el-card>
  </div>
</template>

<script setup>
const props = defineProps({
  user: {
    type: Object,
    required: true
  }
})

const getCreditTagType = (score) => {
  if (score >= 90) return 'success'
  if (score >= 70) return 'primary'
  if (score >= 50) return 'warning'
  return 'danger'
}
</script>

<style scoped>
.credit-tips, .violation-info {
  background-color: #f5f7fa;
  padding: 20px;
  border-radius: 4px;
}

.credit-tips h4, .violation-info h4 {
  margin-bottom: 10px;
}

.credit-tips ul, .violation-info ul {
  list-style-type: disc;
  padding-left: 20px;
}

.credit-tips li, .violation-info li {
  margin: 8px 0;
  color: #606266;
}
</style>
