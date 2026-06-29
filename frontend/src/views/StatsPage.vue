<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { getGenderStats } from '../api/students'

interface StatRow {
  dept_name?: string
  major_name?: string
  gender?: string
  count?: number
}

const loading = ref(false)
const list = ref<StatRow[]>([])

const fetchData = async () => {
  loading.value = true
  try {
    list.value = await getGenderStats()
  } catch (e: any) {
    ElMessage.error(e?.message || '统计数据获取失败')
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
          <div class="page-title">性别统计</div>
          <div class="muted">调用存储过程 sp_count_student_gender（数据来源：已录入的学生）</div>
        </div>
        <el-button @click="fetchData">刷新</el-button>
      </div>
      <el-table :data="list" v-loading="loading" border>
        <el-table-column prop="dept_name" label="院系" />
        <el-table-column prop="major_name" label="专业" />
        <el-table-column prop="gender" label="性别" width="120" />
        <el-table-column prop="count" label="人数" width="120" />
      </el-table>
    </el-card>
  </div>
</template>
