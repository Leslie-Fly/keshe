<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { getStudentDetails, type StudentVO } from '../api/students'

const loading = ref(false)
const list = ref<StudentVO[]>([])

const fetchData = async () => {
  loading.value = true
  try {
    list.value = await getStudentDetails()
  } catch (e: any) {
    ElMessage.error(e?.message || '学生视图数据获取失败')
  } finally {
    loading.value = false
  }
}

onMounted(fetchData)
</script>

<template>
  <div class="page">
    <el-card class="page-card">
      <div class="page-header">
        <div>
          <div class="page-title">学生视图查询</div>
          <div class="muted">对应 v_student_info 视图（数据来源：已录入的学生、班级、专业、院系）</div>
        </div>
        <el-button @click="fetchData">刷新</el-button>
      </div>
      <el-table :data="list" v-loading="loading" border>
        <el-table-column prop="studentId" label="学号" width="120" />
        <el-table-column prop="studentName" label="姓名" />
        <el-table-column prop="gender" label="性别" width="80" />
        <el-table-column prop="deptName" label="院系" />
        <el-table-column prop="majorName" label="专业" />
        <el-table-column prop="className" label="班级" />
      </el-table>
    </el-card>
  </div>
</template>
