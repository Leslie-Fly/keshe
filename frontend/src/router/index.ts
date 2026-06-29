import { createRouter, createWebHistory } from 'vue-router'
import type { RouteRecordRaw } from 'vue-router'
import MainLayout from '../layouts/MainLayout.vue'

const routes: RouteRecordRaw[] = [
    {
        path: '/',
        component: MainLayout,
        redirect: '/basic/dept',
        children: [
            { path: '/basic/dept', component: () => import('../views/DeptPage.vue'), meta: { title: '院系管理' } },
            { path: '/basic/major', component: () => import('../views/MajorPage.vue'), meta: { title: '专业管理' } },
            { path: '/basic/clazz', component: () => import('../views/ClazzPage.vue'), meta: { title: '班级管理' } },
            { path: '/students', component: () => import('../views/StudentsPage.vue'), meta: { title: '学生管理' } },
            { path: '/courses', component: () => import('../views/CoursePage.vue'), meta: { title: '课程管理' } },
            { path: '/grades', component: () => import('../views/GradesPage.vue'), meta: { title: '成绩管理' } },
            { path: '/rewards', component: () => import('../views/RewardsPage.vue'), meta: { title: '奖惩管理' } },
            { path: '/student-view', component: () => import('../views/StudentViewPage.vue'), meta: { title: '学生视图查询' } },
            { path: '/stats', component: () => import('../views/StatsPage.vue'), meta: { title: '性别统计' } },
            { path: '/backup', component: () => import('../views/BackupPage.vue'), meta: { title: '备份与恢复' } },
        ],
    },
]

const router = createRouter({
    history: createWebHistory(),
    routes,
})

router.afterEach((to) => {
    if (to.meta?.title) {
        document.title = `${to.meta.title} - 学籍管理系统`
    }
})

export default router
