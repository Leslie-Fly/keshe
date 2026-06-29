<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { addGrade, getCourses, getGradesByStudent, updateGrade, type Course, type GradeVO } from '../api/grades'

const loading = ref(false)
const submitting = ref(false)
const editSubmitting = ref(false)
const list = ref<GradeVO[]>([])
const courses = ref<Course[]>([])

// 学生信息（查询后带出）
const studentId = ref('')
const studentName = ref('')
const className = ref('')

// 录入表单
const form = reactive<{ courseId: number | undefined; score: number | undefined }>({
  courseId: undefined,
  score: undefined,
})

// 编辑弹窗
const editVisible = ref(false)
const editForm = reactive<{ courseId: number | undefined; score: number | undefined }>({
  courseId: undefined,
  score: undefined,
})

const fetchGrades = async () => {
  if (!studentId.value) {
    ElMessage.warning('请输入学号')
    return
  }
  loading.value = true
  studentName.value = ''
  className.value = ''
  list.value = []
  try {
    const data = await getGradesByStudent(studentId.value)
    list.value = data
    if (data.length > 0) {
      studentName.value = data[0].studentName
      className.value = data[0].className
    }
  } catch (e: any) {
    ElMessage.warning(e?.message || '成绩获取失败')
  } finally {
    loading.value = false
  }
}

const resetForm = () => {
  form.courseId = undefined
  form.score = undefined
}

const submit = async () => {
  const cid = form.courseId
  const sc = form.score
  if (!cid) {
    ElMessage.warning('请选择课程')
    return
  }
  if (sc == null || sc < 0 || sc > 100) {
    ElMessage.warning('分数范围应为 0-100')
    return
  }
  submitting.value = true
  try {
    await addGrade({ studentId: studentId.value, courseId: cid, score: sc })
    ElMessage.success('成绩录入成功')
    resetForm()
    await fetchGrades()
  } catch (e: any) {
    ElMessage.error(e?.message || '成绩录入失败')
  } finally {
    submitting.value = false
  }
}

const fetchCourses = async () => {
  try {
    courses.value = await getCourses()
  } catch (e: any) {
    ElMessage.warning(e?.message || '课程列表获取失败')
  }
}

const openEdit = (row: GradeVO) => {
  editForm.courseId = row.courseId
  editForm.score = row.score
  editVisible.value = true
}

const submitEdit = async () => {
  const sc = editForm.score
  const cid = editForm.courseId!
  if (sc == null || sc < 0 || sc > 100) {
    ElMessage.warning('分数范围应为 0-100')
    return
  }
  editSubmitting.value = true
  try {
    await updateGrade({ studentId: studentId.value, courseId: cid, score: sc })
    ElMessage.success('成绩更新成功')
    editVisible.value = false
    await fetchGrades()
  } catch (e: any) {
    ElMessage.error(e?.message || '成绩更新失败')
  } finally {
    editSubmitting.value = false
  }
}

const getCourseName = (courseId: number) => {
  return courses.value.find((item) => item.id === courseId)?.name ?? String(courseId)
}

onMounted(fetchCourses)
</script>

<template>
  <div class="page">
    <el-card class="page-card">
      <div class="page-header">
        <div>
          <div class="page-title">成绩管理</div>
          <div class="muted">查询学号后进行录入与更新</div>
        </div>
      </div>

      <!-- 查询学号 -->
      <el-form :inline="true">
        <el-form-item label="学号">
          <el-input v-model="studentId" placeholder="输入学号" maxlength="20" style="width: 180px" @keyup.enter="fetchGrades" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="fetchGrades">查询</el-button>
        </el-form-item>
      </el-form>

      <!-- 学生信息（查询成功后显示） -->
      <div v-if="studentName" style="margin-bottom: 12px; color: #606266; font-size: 14px">
        学生：<strong>{{ studentName }}</strong>　班级：<strong>{{ className }}</strong>
      </div>

      <el-divider />

      <!-- 录入成绩 -->
      <el-form :inline="true" :model="form">
        <el-form-item label="课程">
          <el-select v-if="courses.length" v-model="form.courseId" placeholder="请选择课程" style="width: 200px">
            <el-option v-for="course in courses" :key="course.id" :label="course.name" :value="course.id" />
          </el-select>
          <el-input-number v-else v-model="form.courseId" :min="1" />
        </el-form-item>
        <el-form-item label="分数">
          <el-input-number v-model="form.score" :min="0" :max="100" :precision="1" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :loading="submitting" @click="submit">录入</el-button>
        </el-form-item>
      </el-form>

      <!-- 成绩表格 -->
      <el-table :data="list" v-loading="loading" border style="margin-top: 16px">
        <el-table-column prop="studentId" label="学号" width="120" />
        <el-table-column prop="studentName" label="姓名" width="100" />
        <el-table-column prop="className" label="班级" width="140" />
        <el-table-column label="课程">
          <template #default="scope">
            {{ getCourseName(scope.row.courseId) }}
          </template>
        </el-table-column>
        <el-table-column prop="score" label="分数" width="100" />
        <el-table-column label="操作" width="100">
          <template #default="scope">
            <el-button size="small" @click="openEdit(scope.row)">更新</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 编辑弹窗 -->
    <el-dialog v-model="editVisible" title="更新成绩" width="480px">
      <el-form :model="editForm" label-width="80px">
        <el-form-item label="学号">
          <span style="line-height: 32px">{{ studentId }}（{{ studentName }}）</span>
        </el-form-item>
        <el-form-item label="课程">
          <span style="line-height: 32px">{{ getCourseName(editForm.courseId!) }}</span>
        </el-form-item>
        <el-form-item label="分数">
          <el-input-number v-model="editForm.score" :min="0" :max="100" :precision="1" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="editVisible = false">取消</el-button>
        <el-button type="primary" :loading="editSubmitting" @click="submitEdit">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>
