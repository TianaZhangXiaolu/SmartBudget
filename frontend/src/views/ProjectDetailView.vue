
<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import axios from 'axios'
import apiClient from '@/api/http'
import { projectApi } from '@/api/projectApi'
import type { ProjectResponse } from '@/api/projectApi'
import Sidebar from './Sidebar.vue'

interface ProjectMemberResponse {
    id: number
    userId: number
    username: string
    email: string
    role: 'OWNER' | 'MEMBER'
    joinedAt: string
}

const route = useRoute()
const router = useRouter()

const projectId = Number(route.params.projectId)

const project = ref<ProjectResponse | null>(null)
const members = ref<ProjectMemberResponse[]>([])

const isLoading = ref(false)
const errorMessage = ref('')

async function loadProjectDetails() {
    if (!Number.isInteger(projectId) || projectId <= 0) {
        errorMessage.value = 'Invalid project ID.'
        return
    }

    isLoading.value = true
    errorMessage.value = ''

    try {
        const [projectResponse, membersResponse] = await Promise.all([
            projectApi.getProjectById(projectId),
            apiClient.get<ProjectMemberResponse[]>(
                `/projects/${projectId}/members`,
            ),
        ])

        project.value = projectResponse.data
        members.value = membersResponse.data

    } catch (err) {
        if (axios.isAxiosError(err)) {
            errorMessage.value =
                err.response?.data?.message ||
                'Failed to load project details.'
        } else {
            errorMessage.value = 'An unexpected error occurred.'
        }
    } finally {
        isLoading.value = false
    }
}

function goBack() {
    router.push('/projects')
}

function formatDate(value: string) {
    return new Intl.DateTimeFormat('en-GB', {
        day: '2-digit',
        month: 'short',
        year: 'numeric',
    }).format(new Date(value))
}

onMounted(loadProjectDetails)
</script>

<template>
    <div class="detail-layout">
        <Sidebar />

        <main class="detail-page">
            <button class="back-button" @click="goBack">
                ← Back to Projects
            </button>

            <div v-if="isLoading" class="loading">
                Loading project...
            </div>

            <div v-else-if="errorMessage" class="error-message">
                {{ errorMessage }}
            </div>

            <template v-else-if="project">
                <!-- Project Header -->
                <header class="project-header">
                    <div>
                        <div class="project-label">PROJECT DETAILS</div>
                        <h1>{{ project.name }}</h1>
                        <p>
                            {{ project.description || 'No description provided.' }}
                        </p>
                    </div>

                    <span class="currency-badge">
                        {{ project.currency }}
                    </span>
                </header>

                <!-- Project Overview -->
                <section class="overview-grid">
                    <article class="overview-card">
                        <span>Project ID</span>
                        <strong>#{{ project.id }}</strong>
                    </article>

                    <article class="overview-card">
                        <span>Currency</span>
                        <strong>{{ project.currency }}</strong>
                    </article>

                    <article class="overview-card">
                        <span>Members</span>
                        <strong>{{ members.length }}</strong>
                    </article>
                </section>

                <!-- Members -->
                <section class="content-card">
                    <div class="section-header">
                        <div>
                            <h2>Project Members</h2>
                            <p>People participating in this project.</p>
                        </div>

                        <span class="member-count">
                            {{ members.length }} members
                        </span>
                    </div>

                    <div v-if="members.length === 0" class="empty-state">
                        No members found.
                    </div>

                    <div v-else class="member-list">
                        <article
                            v-for="member in members"
                            :key="member.id"
                            class="member-item"
                        >
                            <div class="member-avatar">
                                {{ member.username.charAt(0).toUpperCase() }}
                            </div>

                            <div class="member-info">
                                <strong>{{ member.username }}</strong>
                                <span>{{ member.email }}</span>
                                <small>
                                    Joined {{ formatDate(member.joinedAt) }}
                                </small>
                            </div>

                            <span
                                class="role-badge"
                                :class="member.role.toLowerCase()"
                            >
                                {{ member.role }}
                            </span>
                        </article>
                    </div>
                </section>

                <!-- Project Expenses: next feature -->
                <section class="content-card">
                    <div class="section-header">
                        <div>
                            <h2>Project Expenses</h2>
                            <p>Track shared expenses and participants.</p>
                        </div>
                    </div>

                    <div class="coming-soon">
                        Project transactions will appear here.
                    </div>
                </section>

                <!-- Settlements: next feature -->
                <section class="content-card">
                    <div class="section-header">
                        <div>
                            <h2>Settlements</h2>
                            <p>Track payments between project members.</p>
                        </div>
                    </div>

                    <div class="coming-soon">
                        Settlement records will appear here.
                    </div>
                </section>
            </template>
        </main>
    </div>
</template>

<style scoped>
.detail-layout {
    display: flex;
    min-height: 100vh;
    background: #f8fafc;
}

.detail-page {
    flex: 1;
    min-width: 0;
    padding: 35px;
    color: #252a34;
}

.back-button {
    background: none;
    border: none;
    color: #2563eb;
    font-size: 14px;
    cursor: pointer;
    padding: 0;
    margin-bottom: 25px;
}

.project-header {
    display: flex;
    justify-content: space-between;
    align-items: flex-start;
    gap: 20px;
    margin-bottom: 28px;
}

.project-label {
    color: #2563eb;
    font-size: 11px;
    font-weight: 700;
    letter-spacing: 1px;
}

.project-header h1 {
    margin: 9px 0;
    font-size: 30px;
}

.project-header p {
    color: #858b98;
    margin: 0;
}

.currency-badge {
    background: #eff6ff;
    color: #2563eb;
    padding: 8px 13px;
    border-radius: 7px;
    font-size: 13px;
    font-weight: 600;
}

.overview-grid {
    display: grid;
    grid-template-columns: repeat(3, minmax(0, 1fr));
    gap: 16px;
    margin-bottom: 25px;
}

.overview-card,
.content-card {
    background: white;
    border: 1px solid #e8eaf0;
    border-radius: 12px;
    padding: 22px;
}

.overview-card span {
    display: block;
    color: #858b98;
    font-size: 13px;
    margin-bottom: 10px;
}

.overview-card strong {
    font-size: 22px;
}

.content-card {
    margin-bottom: 22px;
}

.section-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    gap: 12px;
    margin-bottom: 20px;
}

.section-header h2 {
    margin: 0;
    font-size: 19px;
}

.section-header p {
    color: #858b98;
    font-size: 13px;
    margin: 6px 0 0;
}

.member-count {
    color: #6b7280;
    font-size: 12px;
}

.member-list {
    display: flex;
    flex-direction: column;
}

.member-item {
    display: flex;
    align-items: center;
    gap: 14px;
    padding: 14px 0;
    border-top: 1px solid #f0f1f4;
}

.member-avatar {
    width: 40px;
    height: 40px;
    border-radius: 50%;
    background: #eff6ff;
    color: #2563eb;
    display: flex;
    align-items: center;
    justify-content: center;
    font-weight: 700;
}

.member-info {
    flex: 1;
    min-width: 0;
    display: flex;
    flex-direction: column;
    gap: 4px;
}

.member-info strong {
    font-size: 14px;
}

.member-info span,
.member-info small {
    color: #858b98;
    font-size: 12px;
    overflow-wrap: anywhere;
}

.role-badge {
    font-size: 11px;
    font-weight: 600;
    padding: 5px 9px;
    border-radius: 20px;
}

.role-badge.owner {
    color: #1d4ed8;
    background: #dbeafe;
}

.role-badge.member {
    color: #4b5563;
    background: #f3f4f6;
}

.empty-state,
.coming-soon,
.loading {
    color: #858b98;
    text-align: center;
    padding: 30px 15px;
    font-size: 14px;
}

.error-message {
    color: #dc2626;
    padding: 15px;
    background: #fee2e2;
    border-radius: 8px;
}

@media (max-width: 700px) {
    .detail-page {
        padding: 20px;
    }

    .overview-grid {
        grid-template-columns: 1fr;
    }

    .project-header h1 {
        font-size: 24px;
    }
}
</style>
