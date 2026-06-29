export interface MockMajor {
    id: number
    name: string
    deptId: number
}

export interface MockStudent {
    id: string
    name: string
    gender: '男' | '女'
    birthday?: string
    classId?: number
}

export interface MockGrade {
    id?: number
    studentId: string
    courseId: number
    score: number
}

export interface MockCourse {
    id: number
    name: string
    credit?: number
}

const LS_KEYS = {
    majors: 'mock:majors',
    students: 'mock:students',
    grades: 'mock:grades',
    courses: 'mock:courses',
    departments: 'mock:departments',
    clazzes: 'mock:clazzes',
}

function load<T>(key: string, fallback: T): T {
    const raw = localStorage.getItem(key)
    if (!raw) return fallback
    try {
        return JSON.parse(raw) as T
    } catch {
        return fallback
    }
}

function save<T>(key: string, data: T) {
    localStorage.setItem(key, JSON.stringify(data))
}

export function getMockMajors(): MockMajor[] {
    const seed: MockMajor[] = [
        { id: 1, name: '计算机科学', deptId: 1 },
        { id: 2, name: '软件工程', deptId: 1 },
    ]
    return load(LS_KEYS.majors, seed)
}

export function addMockMajor(major: Omit<MockMajor, 'id'>) {
    const list = getMockMajors()
    const next: MockMajor = { ...major, id: Date.now() }
    list.push(next)
    save(LS_KEYS.majors, list)
    return next
}

export function deleteMockMajor(id: number) {
    const list = getMockMajors().filter((item) => item.id !== id)
    save(LS_KEYS.majors, list)
}

export function getMockStudents(): MockStudent[] {
    return load(LS_KEYS.students, [])
}

export function updateMockStudent(student: MockStudent) {
    const list = getMockStudents()
    const index = list.findIndex((item) => item.id === student.id)
    if (index >= 0) {
        list[index] = { ...list[index], ...student }
    } else {
        list.push(student)
    }
    save(LS_KEYS.students, list)
}

export function getMockStudentById(id: string) {
    return getMockStudents().find((item) => item.id === id)
}

export function getMockGrades(): MockGrade[] {
    return load(LS_KEYS.grades, [])
}

export function updateMockGrade(grade: MockGrade) {
    const list = getMockGrades()
    const index = list.findIndex(
        (item) => item.studentId === grade.studentId && item.courseId === grade.courseId,
    )
    if (index >= 0) {
        list[index] = { ...list[index], ...grade }
    } else {
        list.push({ ...grade, id: Date.now() })
    }
    save(LS_KEYS.grades, list)
}

export function getMockCourses(): MockCourse[] {
    const seed: MockCourse[] = [
        { id: 1, name: '高等数学', credit: 4 },
        { id: 2, name: '大学英语', credit: 3 },
        { id: 3, name: '数据库原理', credit: 3 },
    ]
    return load(LS_KEYS.courses, seed)
}

export function deleteMockDepartment(id: number) {
    const list = load(LS_KEYS.departments, []) as Array<{ id: number }>
    save(
        LS_KEYS.departments,
        list.filter((item) => item.id !== id),
    )
}

export function deleteMockClazz(id: number) {
    const list = load(LS_KEYS.clazzes, []) as Array<{ id: number }>
    save(
        LS_KEYS.clazzes,
        list.filter((item) => item.id !== id),
    )
}
