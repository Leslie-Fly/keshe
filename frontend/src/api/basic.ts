import http from './http'

export interface Department {
    id?: number
    name: string
    description?: string
}

export interface Major {
    id: number
    name: string
    deptId: number
}

export interface Clazz {
    id?: number
    name: string
    majorId: number
    studentCount?: number
}

export function getDepartments() {
    return http.get<Department[]>('/api/basic/depts')
}

export function addDepartment(payload: Department) {
    return http.post<string>('/api/basic/dept', payload)
}

export function deleteDepartment(id: number) {
    return http.delete<string>(`/api/basic/dept/${id}`)
}

export function getMajors() {
    return http.get<Major[]>('/api/basic/majors')
}

export function addMajor(payload: Omit<Major, 'id'>) {
    return http.post<string>('/api/basic/major', payload)
}

export function deleteMajor(id: number) {
    return http.delete<string>(`/api/basic/major/${id}`)
}

export function getClazzes() {
    return http.get<Clazz[]>('/api/basic/clazzes')
}

export function addClazz(payload: Clazz) {
    return http.post<string>('/api/basic/clazz', payload)
}

export function deleteClazz(id: number) {
    return http.delete<string>(`/api/basic/clazz/${id}`)
}
