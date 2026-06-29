<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  addStudent,
  deleteStudent,
  getStudentById,
  getStudentDetails,
  updateStudent,
  type StudentVO,
  type Student,
} from '../api/students'
import { getClazzes, type Clazz } from '../api/basic'

const loading = ref(false)
const submitting = ref(false)
const editSubmitting = ref(false)
const list = ref<StudentVO[]>([])
const clazzes = ref<Clazz[]>([])
const form = reactive<Student>({
  id: '',
  name: '',
  gender: '男',
  birthday: '',
  classId: 0,
})
const editVisible = ref(false)
const editForm = reactive<Student>({
  id: '',
  name: '',
  gender: '男',
  birthday: '',
  classId: 0,
})

const fetchData = async () => {
  loading.value = true
  try {
    list.value = await getStudentDetails()
  } catch (e: any) {
    ElMessage.error(e?.message || '学生列表获取失败')
  }
  try {
    clazzes.value = await getClazzes()
  } catch (e: any) {
    ElMessage.warning(e?.message || '班级列表获取失败')
  } finally {
    loading.value = false
  }
}

const resetForm = () => {
  form.id = ''
  form.name = ''
  form.gender = '男'
  form.birthday = ''
  form.classId = 0
}

const submit = async () => {
  if (!form.id || !form.name || !form.classId) {
    ElMessage.warning('请完善学生信息（学号、姓名、班级为必填项）')
    return
  }
  if (!/^\d{6,20}$/.test(form.id)) {
    ElMessage.warning('学号格式不正确，请输入6-20位数字')
    return
  }
  submitting.value = true
  try {
    await addStudent(form)
    ElMessage.success('学生添加成功')
    resetForm()
    await fetchData()
  } catch (e: any) {
    ElMessage.error(e?.message || '学生添加失败')
  } finally {
    submitting.value = false
  }
}

const removeRow = async (row: StudentVO) => {
  try {
    await ElMessageBox.confirm(
      `确定要删除学生"${row.studentName}"（学号：${row.studentId}）吗？`,
      '确认删除',
      { type: 'warning', confirmButtonText: '确定', cancelButtonText: '取消' }
    )
  } catch {
    return
  }
  try {
    await deleteStudent(row.studentId)
    ElMessage.success('学生删除成功')
    await fetchData()
  } catch (e: any) {
    ElMessage.error(e?.message || '学生删除失败')
  }
}

const openEdit = async (row: StudentVO) => {
  try {
    const data = await getStudentById(row.studentId)
    editForm.id = data.id
    editForm.name = data.name
    editForm.gender = data.gender
    editForm.birthday = data.birthday ?? ''
    editForm.classId = data.classId
    editVisible.value = true
  } catch (e: any) {
    ElMessage.error(e?.message || '学生详情获取失败')
  }
}

const submitEdit = async () => {
  if (!editForm.id || !editForm.name || !editForm.classId) {
    ElMessage.warning('请完善学生信息')
    return
  }
  editSubmitting.value = true
  try {
    await updateStudent(editForm)
    ElMessage.success('学生更新成功')
    editVisible.value = false
    await fetchData()
  } catch (e: any) {
    ElMessage.error(e?.message || '学生更新失败')
  } finally {
    editSubmitting.value = false
  }
}

onMounted(fetchData)
</script>

<template>
  <div class="page">
    <el-card class="page-card">
      <div class="page-header">
        <div>
          <div class="page-title">学生管理</div>
          <div class="muted">支持新增、删除与编辑（请先确保院系→专业→班级已建立）</div>
        </div>
      </div>
      <el-form :inline="true" :model="form">
        <el-form-item label="学号">
          <el-input v-model="form.id" placeholder="请输入学号（6-20位数字）" maxlength="20" />
        </el-form-item>
        <el-form-item label="姓名">
          <el-input v-model="form.name" placeholder="请输入姓名" maxlength="50" />
        </el-form-item>
        <el-form-item label="性别">
          <el-select v-model="form.gender" style="width: 120px">
            <el-option label="男" value="男" />
            <el-option label="女" value="女" />
          </el-select>
        </el-form-item>
        <el-form-item label="出生日期">
          <el-date-picker v-model="form.birthday" type="date" value-format="YYYY-MM-DD" placeholder="选择日期" />
        </el-form-item>
        <el-form-item label="班级">
          <el-select v-model="form.classId" placeholder="选择班级" style="width: 160px">
            <el-option v-for="clazz in clazzes" :key="clazz.id" :label="clazz.name" :value="clazz.id" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :loading="submitting" @click="submit">新增</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card class="page-card" style="margin-top: 16px">
      <el-table :data="list" v-loading="loading" border>
        <el-table-column prop="studentId" label="学号" width="120" />
        <el-table-column prop="studentName" label="姓名" />
        <el-table-column prop="gender" label="性别" width="80" />
        <el-table-column prop="deptName" label="院系" />
        <el-table-column prop="majorName" label="专业" />
        <el-table-column prop="className" label="班级" />
        <el-table-column label="操作" width="180">
          <template #default="scope">
            <el-button size="small" @click="openEdit(scope.row)">编辑</el-button>
            <el-button size="small" type="danger" @click="removeRow(scope.row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-dialog v-model="editVisible" title="编辑学生" width="520px">
      <el-form :model="editForm" label-width="80px">
        <el-form-item label="学号">
          <el-input v-model="editForm.id" disabled />
        </el-form-item>
        <el-form-item label="姓名">
          <el-input v-model="editForm.name" maxlength="50" />
        </el-form-item>
        <el-form-item label="性别">
          <el-select v-model="editForm.gender" style="width: 140px">
            <el-option label="男" value="男" />
            <el-option label="女" value="女" />
          </el-select>
        </el-form-item>
        <el-form-item label="出生日期">
          <el-date-picker v-model="editForm.birthday" type="date" value-format="YYYY-MM-DD" />
        </el-form-item>
        <el-form-item label="班级">
          <el-select v-model="editForm.classId" placeholder="选择班级" style="width: 200px">
            <el-option v-for="clazz in clazzes" :key="clazz.id" :label="clazz.name" :value="clazz.id" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="editVisible = false">取消</el-button>
        <el-button type="primary" :loading="editSubmitting" @click="submitEdit">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>
