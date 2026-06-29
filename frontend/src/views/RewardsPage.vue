<script setup lang="ts">
import { reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { addReward, getRewardsByStudent, type RewardPunishVO } from '../api/rewards'

const loading = ref(false)
const submitting = ref(false)
const list = ref<RewardPunishVO[]>([])

// 统一的学号（查询后自动用于录入）
const studentId = ref('')
const studentName = ref('')
const className = ref('')

// 录入表单
const form = reactive({
  type: '奖励' as '奖励' | '惩罚',
  content: '',
  recordDate: '',
})

const fetchRewards = async () => {
  if (!studentId.value) {
    ElMessage.warning('请输入学号')
    return
  }
  loading.value = true
  studentName.value = ''
  className.value = ''
  list.value = []
  try {
    const data = await getRewardsByStudent(studentId.value)
    list.value = data
    if (data.length > 0) {
      studentName.value = data[0].studentName
      className.value = data[0].className
    }
  } catch (e: any) {
    ElMessage.warning(e?.message || '奖惩记录获取失败')
  } finally {
    loading.value = false
  }
}

const resetForm = () => {
  form.type = '奖励'
  form.content = ''
  form.recordDate = ''
}

const submit = async () => {
  if (!form.content) {
    ElMessage.warning('请输入奖惩内容')
    return
  }
  submitting.value = true
  try {
    await addReward({ studentId: studentId.value, type: form.type, content: form.content, recordDate: form.recordDate || undefined })
    ElMessage.success('奖惩记录添加成功')
    resetForm()
    await fetchRewards()
  } catch (e: any) {
    ElMessage.error(e?.message || '奖惩记录添加失败')
  } finally {
    submitting.value = false
  }
}
</script>

<template>
  <div class="page">
    <el-card class="page-card">
      <div class="page-header">
        <div>
          <div class="page-title">奖惩管理</div>
          <div class="muted">查询学号后录入奖惩记录</div>
        </div>
      </div>

      <!-- 查询学号 -->
      <el-form :inline="true">
        <el-form-item label="学号">
          <el-input v-model="studentId" placeholder="输入学号" maxlength="20" style="width: 180px" @keyup.enter="fetchRewards" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="fetchRewards">查询</el-button>
        </el-form-item>
      </el-form>

      <!-- 学生信息（查询成功后显示） -->
      <div v-if="studentName" style="margin-bottom: 12px; color: #606266; font-size: 14px">
        学生：<strong>{{ studentName }}</strong>　班级：<strong>{{ className }}</strong>
      </div>

      <el-divider />

      <!-- 新增奖惩 -->
      <el-form :inline="true" :model="form">
        <el-form-item label="类型">
          <el-select v-model="form.type" style="width: 140px">
            <el-option label="奖励" value="奖励" />
            <el-option label="惩罚" value="惩罚" />
          </el-select>
        </el-form-item>
        <el-form-item label="内容">
          <el-input v-model="form.content" placeholder="奖惩内容（必填）" maxlength="500" />
        </el-form-item>
        <el-form-item label="日期">
          <el-date-picker v-model="form.recordDate" type="date" value-format="YYYY-MM-DD" placeholder="选择日期" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :loading="submitting" @click="submit">新增</el-button>
        </el-form-item>
      </el-form>

      <!-- 记录表格 -->
      <el-table :data="list" v-loading="loading" border style="margin-top: 16px">
        <el-table-column prop="studentId" label="学号" width="120" />
        <el-table-column prop="studentName" label="姓名" width="100" />
        <el-table-column prop="className" label="班级" width="140" />
        <el-table-column prop="type" label="类型" width="100" />
        <el-table-column prop="content" label="内容" />
        <el-table-column prop="recordDate" label="日期" width="140" />
      </el-table>
    </el-card>
  </div>
</template>
