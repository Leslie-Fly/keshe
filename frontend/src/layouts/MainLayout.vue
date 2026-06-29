<script setup lang="ts">
import { computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import {
  Collection,
  Document,
  Medal,
  OfficeBuilding,
  Reading,
  School,
  Setting,
  User,
  DataAnalysis,
} from '@element-plus/icons-vue'

const route = useRoute()
const router = useRouter()

const menuItems = [
  { path: '/basic/dept', title: '院系管理', icon: OfficeBuilding },
  { path: '/basic/major', title: '专业管理', icon: School },
  { path: '/basic/clazz', title: '班级管理', icon: Collection },
  { path: '/students', title: '学生管理', icon: User },
  { path: '/courses', title: '课程管理', icon: Reading },
  { path: '/grades', title: '成绩管理', icon: Document },
  { path: '/rewards', title: '奖惩管理', icon: Medal },
  { path: '/student-view', title: '学生视图查询', icon: Collection },
  { path: '/stats', title: '性别统计', icon: DataAnalysis },
  { path: '/backup', title: '备份与恢复', icon: Setting },
]

const activePath = computed(() => route.path)
const pageTitle = computed(() => route.meta?.title ?? '学籍管理系统')

const onSelect = (index: string) => {
  router.push(index)
}
</script>

<template>
  <el-container class="layout">
    <el-aside width="220px" class="layout-aside">
      <div class="brand">学籍管理系统</div>
      <el-menu :default-active="activePath" router @select="onSelect">
        <el-menu-item v-for="item in menuItems" :key="item.path" :index="item.path">
          <el-icon><component :is="item.icon" /></el-icon>
          <span>{{ item.title }}</span>
        </el-menu-item>
      </el-menu>
    </el-aside>
    <el-container>
      <el-header class="layout-header">
        <div class="layout-title">{{ pageTitle }}</div>
        <div class="layout-subtitle">高校学籍管理系统 · 管理端</div>
      </el-header>
      <el-main class="layout-main">
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<style scoped>
.layout {
  min-height: 100vh;
  background: #f5f7fb;
}

.layout-aside {
  background: #ffffff;
  border-right: 1px solid #ebeef5;
  padding: 16px 0;
}

.brand {
  font-size: 18px;
  font-weight: 600;
  padding: 0 20px 12px;
  color: #303133;
}

.layout-header {
  background: #ffffff;
  border-bottom: 1px solid #ebeef5;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 24px;
}

.layout-title {
  font-size: 18px;
  font-weight: 600;
  color: #303133;
}

.layout-subtitle {
  font-size: 12px;
  color: #909399;
}

.layout-main {
  padding: 20px 24px;
}
</style>
