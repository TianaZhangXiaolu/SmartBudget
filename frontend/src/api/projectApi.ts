
import apiClient from './http'

export interface CreateProjectRequest {
    name: string;
    description: string | null;
    currency: string;
}

export interface UpdateProjectRequest {
    name: string;
    description: string | null;
}

export interface ProjectResponse {
    id: number;
    name: string;
    description: string | null;
    currency: string;
}

export const projectApi = {

    // Get all projects of current user
    getProjects: () => {
        return apiClient.get<ProjectResponse[]>('/projects')
    },

    // Get project by ID
    getProjectById: (projectId: number) => {
        return apiClient.get<ProjectResponse>(`/projects/${projectId}`)
    },

    // Create a new project
    createProject: (data: CreateProjectRequest) => {
        return apiClient.post<ProjectResponse>('/projects', data)
    },

    // Update project
    updateProject: (
        projectId: number,
        data: UpdateProjectRequest
    ) => {
        return apiClient.put<ProjectResponse>(
            `/projects/${projectId}`,
            data
        )
    },

    // Delete project
    deleteProject: (projectId: number) => {
        return apiClient.delete(`/projects/${projectId}`)
    }
}
