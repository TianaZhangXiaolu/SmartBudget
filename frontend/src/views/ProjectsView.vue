
<script setup lang="ts">
import { ref, onMounted } from 'vue'
import axios from 'axios'
import { projectApi } from '@/api/projectApi'
import type {
    ProjectResponse,
    CreateProjectRequest
} from '@/api/projectApi'
import Sidebar from './Sidebar.vue'
import InvitationPanel from '@/components/InvitationPanel.vue'

import { useRouter } from 'vue-router'
import { projectInvitationApi } from '@/api/projectInvitationApi'

const router = useRouter()
const inviteEmails = ref<string[]>([''])
// State
const projects = ref<ProjectResponse[]>([])
const isLoading = ref(false)
const isCreating = ref(false)
const errorMessage = ref('')
const successMessage = ref('')

// Create project form
const showCreateForm = ref(false)

const projectName = ref('')
const projectDescription = ref('')
const projectCurrency = ref('EUR')

// Get projects
async function loadProjects() {
    isLoading.value = true
    errorMessage.value = ''

    try {
        const response = await projectApi.getProjects()
        projects.value = response.data

    } catch (err) {
        if (axios.isAxiosError(err)) {
            errorMessage.value =
                err.response?.data?.message ||
                'Failed to load projects.'
        } else {
            errorMessage.value = 'An unexpected error occurred.'
        }
    } finally {
        isLoading.value = false
    }
}

// Create project

async function createProject() {
    errorMessage.value = ''
    successMessage.value = ''

    if (!projectName.value.trim()) {
        errorMessage.value = 'Project name is required.'
        return
    }

    const emails = inviteEmails.value
        .map(email => email.trim().toLowerCase())
        .filter(email => email.length > 0)

    // Validate email format
    const emailPattern = /^[^\s@]+@[^\s@]+\.[^\s@]+$/

    if (emails.some(email => !emailPattern.test(email))) {
        errorMessage.value = 'Please enter valid email addresses.'
        return
    }

    if (new Set(emails).size !== emails.length) {
        errorMessage.value = 'Duplicate email addresses are not allowed.'
        return
    }

    isCreating.value = true

    try {
        // Step 1: Create project
        const data: CreateProjectRequest = {
            name: projectName.value.trim(),
            description: projectDescription.value.trim() || null,
            currency: projectCurrency.value,
        }

        const response = await projectApi.createProject(data)
        const newProject = response.data

        projects.value.push(newProject)

        // Step 2: Send invitations
        const invitationResults = await Promise.allSettled(
            emails.map(invitedEmail =>
                projectInvitationApi.createInvitation(
                    newProject.id,
                    invitedEmail,
                ),
            ),
        )

        const failedInvitations = invitationResults.filter(
            result => result.status === 'rejected',
        )

        // Reset form
        projectName.value = ''
        projectDescription.value = ''
        projectCurrency.value = 'EUR'
        inviteEmails.value = ['']
        showCreateForm.value = false

        if (failedInvitations.length > 0) {
            successMessage.value =
                `Project created, but ${failedInvitations.length} invitation(s) failed.`
        } else {
            successMessage.value =
                emails.length > 0
                    ? 'Project created and invitations sent successfully!'
                    : 'Project created successfully!'
        }

    } catch (err) {
        if (axios.isAxiosError(err)) {
            errorMessage.value =
                err.response?.data?.message ||
                'Failed to create project.'
        } else {
            errorMessage.value = 'An unexpected error occurred.'
        }
    } finally {
        isCreating.value = false
    }
}


// Delete project
async function deleteProject(projectId: number) {
    const confirmed = window.confirm(
        'Are you sure you want to delete this project?'
    )

    if (!confirmed) return

    errorMessage.value = ''
    successMessage.value = ''

    try {
        await projectApi.deleteProject(projectId)

        projects.value = projects.value.filter(
            project => project.id !== projectId
        )

        successMessage.value = 'Project deleted successfully!'

    } catch (err) {
        if (axios.isAxiosError(err)) {
            errorMessage.value =
                err.response?.data?.message ||
                'Failed to delete project.'
        } else {
            errorMessage.value = 'An unexpected error occurred.'
        }
    }
}

// Load projects when page is mounted
onMounted(() => {
    loadProjects()
})
function addInviteEmail() {
    inviteEmails.value.push('')
}

function removeInviteEmail(index: number) {
    inviteEmails.value.splice(index, 1)
}

function openProject(projectId: number) {
    router.push(`/projects/${projectId}`)
}
</script>

<template>
    <div class="projects-layout">
        <Sidebar />
        <main class="projects-page">
            <InvitationPanel />
            <header class="page-header">
                <div>
                    <h1>My Projects</h1>
                    <p>Manage your shared expenses and projects.</p>
                </div>

                <button
                    class="create-button"
                    @click="showCreateForm = !showCreateForm"
                >
                    {{ showCreateForm ? 'Cancel' : '+ Create Project' }}
                </button>
            </header>

            <!-- Messages -->
            <p v-if="errorMessage" class="error-message">
                {{ errorMessage }}
            </p>

            <p v-if="successMessage" class="success-message">
                {{ successMessage }}
            </p>

            <!-- Create Project Form -->
            
            <section v-if="showCreateForm" class="create-form">
                <h2>Create a New Project</h2>

                <form @submit.prevent="createProject">
                    <label for="projectName">Project Name</label>
                    <input
                        id="projectName"
                        v-model="projectName"
                        type="text"
                        maxlength="100"
                        placeholder="e.g. Summer Holiday"
                        required
                    />

                    <label for="description">Description</label>
                    <textarea
                        id="description"
                        v-model="projectDescription"
                        placeholder="Describe your project..."
                    ></textarea>

                    <label for="currency">Currency</label>
                    <select id="currency" v-model="projectCurrency">
                        <option value="EUR">EUR (€)</option>
                        <option value="USD">USD ($)</option>
                        <option value="GBP">GBP (£)</option>
                        <option value="CNY">CNY (¥)</option>
                    </select>

                    <div class="invite-section">
                        <div class="invite-heading">
                            <div>
                                <h3>Invite Members</h3>
                                <p>Invite people to join this project.</p>
                            </div>

                            <button
                                type="button"
                                class="add-email-button"
                                @click="addInviteEmail"
                            >
                                + Add Email
                            </button>
                        </div>

                        <div
                            v-for="(email, index) in inviteEmails"
                            :key="index"
                            class="email-row"
                        >
                            <input
                                v-model="inviteEmails[index]"
                                type="email"
                                placeholder="name@example.com"
                            />

                            <button
                                v-if="inviteEmails.length > 1"
                                type="button"
                                class="remove-email-button"
                                @click="removeInviteEmail(index)"
                            >
                                Remove
                            </button>
                        </div>
                    </div>

                    <div class="form-actions">
                        <button
                            type="button"
                            class="cancel-button"
                            @click="showCreateForm = false"
                        >
                            Cancel
                        </button>

                        <button
                            type="submit"
                            class="create-button"
                            :disabled="isCreating"
                        >
                            {{ isCreating ? 'Creating...' : 'Create Project' }}
                        </button>
                    </div>
                </form>
            </section>


            <!-- Loading -->
            <div v-if="isLoading" class="loading">
                Loading projects...
            </div>

            <!-- Empty State -->
            <div
                v-else-if="projects.length === 0"
                class="empty-state"
            >
                <h2>No projects yet</h2>
                <p>Create your first project to start tracking shared expenses.</p>
            </div>

            <!-- Project List -->
            <section v-else class="project-grid">

                <article
                    v-for="project in projects"
                    :key="project.id"
                    class="project-card"
                    @click="openProject(project.id)"
                >
                    <div class="project-card-header">
                        <h2>{{ project.name }}</h2>
                        <span class="currency">
                            {{ project.currency }}
                        </span>
                    </div>

                    <p class="description">
                        {{ project.description || 'No description provided.' }}
                    </p>

                    <div class="project-card-footer">
                        <span>Project #{{ project.id }}</span>

                        <button
                            class="delete-button"
                            @click.stop="deleteProject(project.id)"
                        >
                            Delete
                        </button>
                    </div>
                </article>

            </section>
        </main>
    </div>
</template>

<style scoped>
.projects-layout {
    display: flex;
    min-height: 100vh;
    background: #f8fafc;
}

.projects-page {
    flex: 1;
    min-width: 0;
    padding: 35px;
    color: #252a34;
}

.page-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 30px;
}

.page-header h1 {
    margin-bottom: 8px;
}

.page-header p {
    color: #858b98;
}

.create-button {
    padding: 11px 18px;
    background: #2563eb;
    color: white;
    border: none;
    border-radius: 7px;
    cursor: pointer;
}

.create-button:hover {
    background: #1d4ed8;
}

.create-button:disabled {
    opacity: 0.6;
    cursor: not-allowed;
}

.create-form {
    background: white;
    border: 1px solid #e8eaf0;
    border-radius: 12px;
    padding: 25px;
    margin-bottom: 30px;
    max-width: 550px;
}

.create-form h2 {
    margin-top: 0;
    margin-bottom: 22px;
}

.create-form label {
    display: block;
    margin: 15px 0 7px;
    font-weight: 600;
    font-size: 14px;
}

.create-form input,
.create-form textarea,
.create-form select {
    width: 100%;
    padding: 11px;
    border: 1px solid #dfe3eb;
    border-radius: 7px;
    box-sizing: border-box;
    font-size: 14px;
}

.create-form textarea {
    min-height: 90px;
    resize: vertical;
}

.project-grid {
    display: grid;
    grid-template-columns: repeat(auto-fill, minmax(260px, 1fr));
    gap: 20px;
}

.project-card {
    background: white;
    border: 1px solid #e8eaf0;
    border-radius: 12px;
    padding: 22px;
}

.project-card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    gap: 10px;
}

.project-card-header h2 {
    font-size: 19px;
}

.currency {
    background: #eff6ff;
    color: #2563eb;
    padding: 5px 9px;
    border-radius: 6px;
    font-size: 12px;
}

.description {
    color: #858b98;
    min-height: 40px;
    font-size: 14px;
}

.project-card-footer {
    display: flex;
    justify-content: space-between;
    align-items: center;
    border-top: 1px solid #f0f1f4;
    padding-top: 15px;
    margin-top: 15px;
    font-size: 13px;
    color: #858b98;
}

.delete-button {
    background: none;
    border: none;
    color: #dc2626;
    cursor: pointer;
}

.empty-state {
    text-align: center;
    padding: 70px 20px;
    background: white;
    border-radius: 12px;
}

.empty-state p,
.loading {
    color: #858b98;
}

.error-message {
    color: #dc2626;
}

.success-message {
    color: #16a36a;
}

@media (max-width: 650px) {
    .projects-page {
        padding: 20px;
    }

    .page-header {
        align-items: flex-start;
        gap: 15px;
    }
}

.invite-section {
    margin-top: 25px;
    padding-top: 20px;
    border-top: 1px solid #e8eaf0;
}

.invite-heading {
    display: flex;
    justify-content: space-between;
    align-items: center;
    gap: 12px;
    margin-bottom: 12px;
}

.invite-heading h3 {
    margin: 0;
    font-size: 15px;
}

.invite-heading p {
    margin: 5px 0 0;
    color: #858b98;
    font-size: 13px;
}

.add-email-button {
    background: #eff6ff;
    color: #2563eb;
    border: none;
    border-radius: 6px;
    padding: 8px 11px;
    cursor: pointer;
    white-space: nowrap;
}

.email-row {
    display: flex;
    gap: 10px;
    margin-top: 10px;
}

.email-row input {
    flex: 1;
    min-width: 0;
}

.remove-email-button {
    background: none;
    border: none;
    color: #dc2626;
    cursor: pointer;
}

.form-actions {
    display: flex;
    justify-content: flex-end;
    gap: 10px;
    margin-top: 22px;
}

.cancel-button {
    padding: 11px 18px;
    background: white;
    color: #4b5563;
    border: 1px solid #dfe3eb;
    border-radius: 7px;
    cursor: pointer;
}
.project-card {
    cursor: pointer;
    transition: transform 0.15s ease, box-shadow 0.15s ease;
}

.project-card:hover {
    transform: translateY(-2px);
    box-shadow: 0 6px 18px rgba(0, 0, 0, 0.06);
}
</style>
