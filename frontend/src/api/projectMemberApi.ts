
import apiClient from './http'

export interface ProjectMemberResponse {
    id: number
    userId: number
    username: string
    email: string
    role: 'OWNER' | 'MEMBER'
    joinedAt: string
}

export const projectMemberApi = {
    getMembers: (projectId: number) => {
        return apiClient.get<ProjectMemberResponse[]>(
            `/projects/${projectId}/members`
        )
    },

    removeMember: (projectId: number, userId: number) => {
        return apiClient.delete(
            `/projects/${projectId}/members/${userId}`
        )
    },

    leaveProject: (projectId: number) => {
        return apiClient.delete(
            `/projects/${projectId}/members/me`
        )
    }
}
