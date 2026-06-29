<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { addMajor, deleteMajor, getDepartments, getMajors, type Department, type Major } from '../api/basic'

const loading = ref(false)
const submitting = ref(false)
const majors = ref<Major[]>([])
const departments = ref<Department[]>([])
const form = reactive({ name: '', deptId: undefined as number | undefined })

const fetchData = async () => {
  loading.value = true
  try {
    departments.value = await getDepartments()
  } catch (e: any) {
    ElMessage.warning(e?.message || '院系列表获取失败')
  }
  try {
    majors.value = await getMajors()
  } catch (e: any) {
    ElMessage.error(e?.message || '专业列表获取失败')
  } finally {
    loading.value = false
  }
}

const submit = async () => {
  if (!form.name || !form.deptId) {
    ElMessage.warning('请输入专业名称并选择所属院系')
    return
  }
  submitting.value = true
  try {
    await addMajor({ name: form.name, deptId: form.deptId })
    ElMessage.success('专业添加成功')
    form.name = ''
    form.deptId = undefined
    await fetchData()
  } catch (e: any) {
    ElMessage.error(e?.message || '专业添加失败')
  } finally {
    submitting.value = false
  }
}

const removeRow = async (row: Major) => {
  try {
    await ElMessageBox.confirm(
      `确定要删除专业"${row.name}"吗？`,
      '确认删除',
      { type: 'warning', confirmButtonText: '确定', cancelButtonText: '取消' }
    )
  } catch {
    return
  }
  try {
    await deleteMajor(row.id)
    ElMessage.success('专业删除成功')
    await fetchData()
  } catch (e: any) {
    ElMessage.error(e?.message || '专业删除失败')
  }
}

const getDeptName = (deptId: number) => {
  return departments.value.find((item) => item.id === deptId)?.name ?? '-'
}

onMounted(fetchData)
</script>

<template>
  <div class="page">
    <el-card class="page-card">
      <div class="page-header">
        <div>
          <div class="page-title">专业管理</div>
          <div class="muted">维护专业基础信息</div>
        </div>
      </div>
      <el-form :inline="true" :model="form">
        <el-form-item label="专业名称">
          <el-input v-model="form.name" placeholder="请输入专业名称" maxlength="50" />
        </el-form-item>
        <el-form-item label="所属院系">
          <el-select v-model="form.deptId" placeholder="选择院系" style="width: 200px">
            <el-option v-for="dept in departments" :key="dept.id" :label="dept.name" :value="dept.id" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :loading="submitting" @click="submit">新增</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card class="page-card" style="margin-top: 16px">
      <el-table :data="majors" v-loading="loading" border>
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="name" label="专业名称" />
        <el-table-column label="所属院系">
          <template #default="scope">
            {{ getDeptName(scope.row.deptId) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="120">
          <template #default="scope">
            <el-button size="small" type="danger" @click="removeRow(scope.row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
  </div>
</template>
