import http from './http'

export interface Course {
    id?: number
    name: string
    credit?: number
}

export function getCourses() {
    return http.get<Course[]>('/api/courses')
}

export function addCourse(payload: Omit<Course, 'id'>) {
    return http.post<string>('/api/courses', payload)
}

export function updateCourse(id: number, payload: Omit<Course, 'id'>) {
    return http.put<string>(`/api/courses/${id}`, payload)
}

export function deleteCourse(id: number) {
    return http.delete<string>(`/api/courses/${id}`)
}
