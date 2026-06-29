<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { addDepartment, deleteDepartment, getDepartments, type Department } from '../api/basic'

const loading = ref(false)
const submitting = ref(false)
const list = ref<Department[]>([])
const form = reactive<Department>({ name: '', description: '' })

const fetchList = async () => {
  loading.value = true
  try {
    list.value = await getDepartments()
  } catch (e: any) {
    ElMessage.error(e?.message || '院系列表获取失败')
  } finally {
    loading.value = false
  }
}

const submit = async () => {
  if (!form.name) {
    ElMessage.warning('请输入院系名称')
    return
  }
  submitting.value = true
  try {
    await addDepartment(form)
    ElMessage.success('院系添加成功')
    form.name = ''
    form.description = ''
    await fetchList()
  } catch (e: any) {
    ElMessage.error(e?.message || '院系添加失败')
  } finally {
    submitting.value = false
  }
}

const removeRow = async (row: Department) => {
  if (!row.id) return
  try {
    await ElMessageBox.confirm(
      `确定要删除院系"${row.name}"吗？`,
      '确认删除',
      { type: 'warning', confirmButtonText: '确定', cancelButtonText: '取消' }
    )
  } catch {
    return // 用户取消
  }
  try {
    await deleteDepartment(row.id)
    ElMessage.success('院系删除成功')
    await fetchList()
  } catch (e: any) {
    ElMessage.error(e?.message || '院系删除失败')
  }
}

onMounted(fetchList)
</script>

<template>
  <div class="page">
    <el-card class="page-card">
      <div class="page-header">
        <div>
          <div class="page-title">院系管理</div>
          <div class="muted">维护院系基础信息</div>
        </div>
      </div>
      <el-form :inline="true" :model="form">
        <el-form-item label="院系名称">
          <el-input v-model="form.name" placeholder="请输入院系名称" maxlength="50" />
        </el-form-item>
        <el-form-item label="描述">
          <el-input v-model="form.description" placeholder="可选" maxlength="255" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :loading="submitting" @click="submit">新增</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card class="page-card" style="margin-top: 16px">
      <el-table :data="list" v-loading="loading" border>
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="name" label="院系名称" />
        <el-table-column prop="description" label="描述" />
        <el-table-column label="操作" width="120">
          <template #default="scope">
            <el-button size="small" type="danger" @click="removeRow(scope.row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
  </div>
</template>
