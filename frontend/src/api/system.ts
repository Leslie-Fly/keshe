import http from './http'

export function backupDatabase(path: string) {
    return http.post<string>('/api/system/backup', null, { params: { path } })
}

export function restoreDatabase(path: string) {
    return http.post<string>('/api/system/restore', null, { params: { path } })
}
