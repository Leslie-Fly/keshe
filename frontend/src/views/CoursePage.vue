<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { addCourse, deleteCourse, getCourses, updateCourse, type Course } from '../api/courses'

const loading = ref(false)
const submitting = ref(false)
const editSubmitting = ref(false)
const list = ref<Course[]>([])
const form = reactive({ name: '', credit: undefined as number | undefined })
const editVisible = ref(false)
const editForm = reactive({ id: 0, name: '', credit: undefined as number | undefined })

const fetchList = async () => {
  loading.value = true
  try {
    list.value = await getCourses()
  } catch (e: any) {
    ElMessage.error(e?.message || '课程列表获取失败')
  } finally {
    loading.value = false
  }
}

const submit = async () => {
  if (!form.name) {
    ElMessage.warning('请输入课程名称')
    return
  }
  submitting.value = true
  try {
    await addCourse({ name: form.name, credit: form.credit })
    ElMessage.success('课程添加成功')
    form.name = ''
    form.credit = undefined
    await fetchList()
  } catch (e: any) {
    ElMessage.error(e?.message || '课程添加失败')
  } finally {
    submitting.value = false
  }
}

const removeRow = async (row: Course) => {
  if (!row.id) return
  try {
    await ElMessageBox.confirm(
      `确定要删除课程"${row.name}"吗？`,
      '确认删除',
      { type: 'warning', confirmButtonText: '确定', cancelButtonText: '取消' }
    )
  } catch {
    return
  }
  try {
    await deleteCourse(row.id)
    ElMessage.success('课程删除成功')
    await fetchList()
  } catch (e: any) {
    ElMessage.error(e?.message || '课程删除失败')
  }
}

const openEdit = (row: Course) => {
  editForm.id = row.id!
  editForm.name = row.name
  editForm.credit = row.credit
  editVisible.value = true
}

const submitEdit = async () => {
  if (!editForm.name) {
    ElMessage.warning('请输入课程名称')
    return
  }
  editSubmitting.value = true
  try {
    await updateCourse(editForm.id, { name: editForm.name, credit: editForm.credit })
    ElMessage.success('课程更新成功')
    editVisible.value = false
    await fetchList()
  } catch (e: any) {
    ElMessage.error(e?.message || '课程更新失败')
  } finally {
    editSubmitting.value = false
  }
}

onMounted(fetchList)
</script>

<template>
  <div class="page">
    <el-card class="page-card">
      <div class="page-header">
        <div>
          <div class="page-title">课程管理</div>
          <div class="muted">维护课程信息（成绩录入前需先添加课程）</div>
        </div>
      </div>
      <el-form :inline="true" :model="form">
        <el-form-item label="课程名称">
          <el-input v-model="form.name" placeholder="请输入课程名称" maxlength="50" />
        </el-form-item>
        <el-form-item label="学分">
          <el-input-number v-model="form.credit" :min="1" :max="10" placeholder="学分" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :loading="submitting" @click="submit">新增</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card class="page-card" style="margin-top: 16px">
      <el-table :data="list" v-loading="loading" border>
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="name" label="课程名称" />
        <el-table-column prop="credit" label="学分" width="100" />
        <el-table-column label="操作" width="180">
          <template #default="scope">
            <el-button size="small" @click="openEdit(scope.row)">编辑</el-button>
            <el-button size="small" type="danger" @click="removeRow(scope.row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-dialog v-model="editVisible" title="编辑课程" width="480px">
      <el-form :model="editForm" label-width="80px">
        <el-form-item label="课程名称">
          <el-input v-model="editForm.name" maxlength="50" />
        </el-form-item>
        <el-form-item label="学分">
          <el-input-number v-model="editForm.credit" :min="1" :max="10" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="editVisible = false">取消</el-button>
        <el-button type="primary" :loading="editSubmitting" @click="submitEdit">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>
