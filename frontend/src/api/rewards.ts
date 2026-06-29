import http from './http'

export interface RewardPunish {
    id?: number
    studentId: string
    type: '奖励' | '惩罚'
    content: string
    recordDate?: string
}

export interface RewardPunishVO {
    id: number
    studentId: string
    studentName: string
    className: string
    type: string
    content: string
    recordDate: string
}

export function addReward(payload: RewardPunish) {
    return http.post<string>('/api/rewards', payload)
}

export function getRewardsByStudent(studentId: string) {
    return http.get<RewardPunishVO[]>(`/api/rewards/${studentId}`)
}
