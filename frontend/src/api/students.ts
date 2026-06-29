import http from './http'

export interface Student {
    id: string
    name: string
    gender: '男' | '女'
    birthday?: string
    classId: number
}

export interface StudentVO {
    studentId: string
    studentName: string
    gender: string
    deptName: string
    majorName: string
    className: string
}

export function addStudent(payload: Student) {
    return http.post<string>('/api/students', payload)
}

export function deleteStudent(id: string) {
    return http.delete<string>(`/api/students/${id}`)
}

export function getStudentDetails() {
    return http.get<StudentVO[]>('/api/students/details')
}

export function getGenderStats() {
    return http.get<Array<Record<string, unknown>>>('/api/students/stats')
}

export function updateStudent(payload: Student) {
    return http.put<string>(`/api/students/${payload.id}`, payload)
}

export function getStudentById(id: string) {
    return http.get<Student>(`/api/students/${id}`)
}
