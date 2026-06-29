<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { addClazz, deleteClazz, getClazzes, getMajors, type Clazz, type Major } from '../api/basic'

const loading = ref(false)
const submitting = ref(false)
const list = ref<Clazz[]>([])
const majors = ref<Major[]>([])
const form = reactive({ name: '', majorId: undefined as number | undefined })
const majorSelectAvailable = ref(true)

const fetchData = async () => {
  loading.value = true
  try {
    list.value = await getClazzes()
  } catch (e: any) {
    ElMessage.error(e?.message || '班级列表获取失败')
  }
  try {
    majors.value = await getMajors()
    majorSelectAvailable.value = true
  } catch (e: any) {
    ElMessage.warning(e?.message || '专业列表获取失败，请手动输入ID')
    majorSelectAvailable.value = false
  } finally {
    loading.value = false
  }
}

const submit = async () => {
  if (!form.name || !form.majorId) {
    ElMessage.warning('请输入班级名称并选择所属专业')
    return
  }
  submitting.value = true
  try {
    await addClazz({ name: form.name, majorId: form.majorId })
    ElMessage.success('班级添加成功')
    form.name = ''
    form.majorId = undefined
    await fetchData()
  } catch (e: any) {
    ElMessage.error(e?.message || '班级添加失败')
  } finally {
    submitting.value = false
  }
}

const removeRow = async (row: Clazz) => {
  if (!row.id) return
  try {
    await ElMessageBox.confirm(
      `确定要删除班级"${row.name}"吗？`,
      '确认删除',
      { type: 'warning', confirmButtonText: '确定', cancelButtonText: '取消' }
    )
  } catch {
    return
  }
  try {
    await deleteClazz(row.id)
    ElMessage.success('班级删除成功')
    await fetchData()
  } catch (e: any) {
    ElMessage.error(e?.message || '班级删除失败')
  }
}

const getMajorName = (majorId: number) => {
  return majors.value.find((item) => item.id === majorId)?.name ?? '-'
}

onMounted(fetchData)
</script>

<template>
  <div class="page">
    <el-card class="page-card">
      <div class="page-header">
        <div>
          <div class="page-title">班级管理</div>
          <div class="muted">支持查看触发器更新的学生人数</div>
        </div>
      </div>
      <el-form :inline="true" :model="form">
        <el-form-item label="班级名称">
          <el-input v-model="form.name" placeholder="请输入班级名称" maxlength="50" />
        </el-form-item>
        <el-form-item label="所属专业">
          <el-select v-if="majorSelectAvailable" v-model="form.majorId" placeholder="选择专业" style="width: 200px">
            <el-option v-for="major in majors" :key="major.id" :label="major.name" :value="major.id" />
          </el-select>
          <el-input-number v-else v-model="form.majorId" :min="1" placeholder="输入专业ID" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :loading="submitting" @click="submit">新增</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card class="page-card" style="margin-top: 16px">
      <el-table :data="list" v-loading="loading" border>
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="name" label="班级名称" />
        <el-table-column label="所属专业">
          <template #default="scope">
            {{ getMajorName(scope.row.majorId) }}
          </template>
        </el-table-column>
        <el-table-column prop="studentCount" label="学生人数" width="120" />
        <el-table-column label="操作" width="120">
          <template #default="scope">
            <el-button size="small" type="danger" @click="removeRow(scope.row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
  </div>
</template>
