import http from './http'
import type { Course } from './courses'

export type { Course }

export interface Grade {
    id?: number
    studentId: string
    courseId: number
    score: number
}

export interface GradeVO {
    id: number
    studentId: string
    studentName: string
    className: string
    courseId: number
    score: number
}

export function addGrade(payload: Grade) {
    return http.post<string>('/api/grades', payload)
}

export function getGradesByStudent(studentId: string) {
    return http.get<GradeVO[]>(`/api/grades/${studentId}`)
}

export function updateGrade(payload: Grade) {
    return http.put<string>('/api/grades', payload)
}

export function getCourses() {
    return http.get<Course[]>('/api/courses')
}
