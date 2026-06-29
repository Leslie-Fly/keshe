<script setup lang="ts">
import { reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { backupDatabase, restoreDatabase } from '../api/system'

const backupSubmitting = ref(false)
const restoreSubmitting = ref(false)
const form = reactive({
  backupPath: 'C:\\backup\\student_db.sql',
  restorePath: 'C:\\backup\\student_db.sql',
})

const backup = async () => {
  if (!form.backupPath) {
    ElMessage.warning('请输入备份路径')
    return
  }
  backupSubmitting.value = true
  try {
    const message = await backupDatabase(form.backupPath)
    ElMessage.success(message)
  } catch (e: any) {
    ElMessage.error(e?.message || '备份失败')
  } finally {
    backupSubmitting.value = false
  }
}

const restore = async () => {
  if (!form.restorePath) {
    ElMessage.warning('请输入恢复路径')
    return
  }
  restoreSubmitting.value = true
  try {
    const message = await restoreDatabase(form.restorePath)
    ElMessage.success(message)
  } catch (e: any) {
    ElMessage.error(e?.message || '恢复失败')
  } finally {
    restoreSubmitting.value = false
  }
}
</script>

<template>
  <div class="page">
    <el-card class="page-card">
      <div class="page-header">
        <div>
          <div class="page-title">备份与恢复</div>
          <div class="muted">调用后端命令行执行 mysqldump / mysql</div>
        </div>
      </div>
      <el-form label-width="100px">
        <el-form-item label="备份路径">
          <el-input v-model="form.backupPath" placeholder="如 C:\backup\student_db.sql" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :loading="backupSubmitting" @click="backup">执行备份</el-button>
        </el-form-item>
        <el-divider />
        <el-form-item label="恢复路径">
          <el-input v-model="form.restorePath" placeholder="如 C:\backup\student_db.sql" />
        </el-form-item>
        <el-form-item>
          <el-button type="warning" :loading="restoreSubmitting" @click="restore">执行恢复</el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>
