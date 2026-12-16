
<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import {
  projectInvitationApi,
  type InvitationListResponse,
  type InvitationStatus,
} from '@/api/projectInvitationApi'
import axios from 'axios'

type Tab = 'received' | 'sent'

const activeTab = ref<Tab>('received')

const receivedInvitations = ref<InvitationListResponse[]>([])
const sentInvitations = ref<InvitationListResponse[]>([])

const loading = ref(false)
const actionLoadingId = ref<number | null>(null)
const errorMessage = ref('')
const successMessage = ref('')

const currentInvitations = computed(() =>
  activeTab.value === 'received'
    ? receivedInvitations.value
    : sentInvitations.value,
)

const pendingReceivedCount = computed(() =>
  receivedInvitations.value.filter(
    invitation => getDisplayStatus(invitation) === 'PENDING',
  ).length,
)

function getDisplayStatus(
  invitation: InvitationListResponse,
): InvitationStatus {
  // A pending invitation whose expiry time has passed is displayed as expired.
  if (
    invitation.status === 'PENDING' &&
    new Date(invitation.expiresAt).getTime() <= Date.now()
  ) {
    return 'EXPIRED'
  }

  return invitation.status
}

function statusLabel(status: InvitationStatus): string {
  const labels: Record<InvitationStatus, string> = {
    PENDING: 'Pending',
    ACCEPTED: 'Accepted',
    DECLINED: 'Declined',
    EXPIRED: 'Expired',
  }

  return labels[status]
}

function statusClass(status: InvitationStatus): string {
  return `status-${status.toLowerCase()}`
}

function formatDate(value: string): string {
  return new Intl.DateTimeFormat('en-GB', {
    day: '2-digit',
    month: 'short',
    year: 'numeric',
  }).format(new Date(value))
}

function getErrorMessage(error: unknown): string {
  if (axios.isAxiosError(error)) {
    return error.response?.data?.message ?? error.message
  }

  return 'Something went wrong. Please try again.'
}

async function loadInvitations() {
  loading.value = true
  errorMessage.value = ''

  try {
    const [receivedResponse, sentResponse] = await Promise.all([
      projectInvitationApi.getReceivedInvitations(),
      projectInvitationApi.getSentInvitations(),
    ])

    receivedInvitations.value = receivedResponse.data
    sentInvitations.value = sentResponse.data
  } catch (error) {
    errorMessage.value = getErrorMessage(error)
  } finally {
    loading.value = false
  }
}

async function acceptInvitation(invitationId: number) {
  actionLoadingId.value = invitationId
  errorMessage.value = ''
  successMessage.value = ''

  try {
    await projectInvitationApi.acceptInvitation(invitationId)
    successMessage.value = 'Invitation accepted successfully.'
    await loadInvitations()
  } catch (error) {
    errorMessage.value = getErrorMessage(error)
  } finally {
    actionLoadingId.value = null
  }
}

async function declineInvitation(invitationId: number) {
  const confirmed = window.confirm(
    'Are you sure you want to decline this invitation?',
  )

  if (!confirmed) return

  actionLoadingId.value = invitationId
  errorMessage.value = ''
  successMessage.value = ''

  try {
    await projectInvitationApi.declineInvitation(invitationId)
    successMessage.value = 'Invitation declined.'
    await loadInvitations()
  } catch (error) {
    errorMessage.value = getErrorMessage(error)
  } finally {
    actionLoadingId.value = null
  }
}

onMounted(loadInvitations)
</script>

<template>
  <section class="invitation-panel">
    <div class="panel-header">
      <div>
        <h2>Invitations</h2>
        <p class="subtitle">Manage your project invitations.</p>
      </div>

      <button
        class="refresh-button"
        type="button"
        :disabled="loading"
        @click="loadInvitations"
      >
        {{ loading ? 'Refreshing...' : 'Refresh' }}
      </button>
    </div>

    <div class="tabs">
      <button
        type="button"
        class="tab-button"
        :class="{ active: activeTab === 'received' }"
        @click="activeTab = 'received'"
      >
        Received
        <span v-if="pendingReceivedCount > 0" class="count">
          {{ pendingReceivedCount }}
        </span>
      </button>

      <button
        type="button"
        class="tab-button"
        :class="{ active: activeTab === 'sent' }"
        @click="activeTab = 'sent'"
      >
        Sent
      </button>
    </div>

    <p v-if="errorMessage" class="message error-message">
      {{ errorMessage }}
    </p>

    <p v-if="successMessage" class="message success-message">
      {{ successMessage }}
    </p>

    <div v-if="loading && currentInvitations.length === 0" class="empty-state">
      Loading invitations...
    </div>

    <div
      v-else-if="currentInvitations.length === 0"
      class="empty-state"
    >
      <p class="empty-title">
        {{ activeTab === 'received'
          ? 'No received invitations'
          : 'No sent invitations' }}
      </p>
      <p class="subtitle">
        {{ activeTab === 'received'
          ? 'When someone invites you to a project, it will appear here.'
          : 'Invitations you send will appear here.' }}
      </p>
    </div>

    <div v-else class="invitation-list">
      <article
        v-for="invitation in currentInvitations"
        :key="invitation.id"
        class="invitation-card"
      >
        <div class="card-main">
          <div class="card-info">
            <h3>{{ invitation.projectName }}</h3>

            <p v-if="activeTab === 'received'" class="subtitle">
              Invited by {{ invitation.invitedByUsername }}
            </p>

            <p v-else class="subtitle">
              To: {{ invitation.invitedEmail }}
            </p>

            <p class="date-info">
              Sent: {{ formatDate(invitation.createdAt) }}
            </p>

            <p
              v-if="getDisplayStatus(invitation) === 'PENDING'"
              class="date-info"
            >
              Expires: {{ formatDate(invitation.expiresAt) }}
            </p>
          </div>

          <span
            class="status-badge"
            :class="statusClass(getDisplayStatus(invitation))"
          >
            {{ statusLabel(getDisplayStatus(invitation)) }}
          </span>
        </div>

        <div
          v-if="
            activeTab === 'received' &&
            getDisplayStatus(invitation) === 'PENDING'
          "
          class="card-actions"
        >
          <button
            type="button"
            class="accept-button"
            :disabled="actionLoadingId !== null"
            @click="acceptInvitation(invitation.id)"
          >
            {{
              actionLoadingId === invitation.id
                ? 'Please wait...'
                : 'Accept'
            }}
          </button>

          <button
            type="button"
            class="decline-button"
            :disabled="actionLoadingId !== null"
            @click="declineInvitation(invitation.id)"
          >
            Decline
          </button>
        </div>
      </article>
    </div>
  </section>
</template>

<style scoped>
.invitation-panel {
  background: white;
  border: 1px solid #e5e7eb;
  border-radius: 12px;
  padding: 24px;
  margin-bottom: 24px;
}

.panel-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  gap: 16px;
  margin-bottom: 20px;
}

.panel-header h2 {
  margin: 0;
  font-size: 20px;
  color: #111827;
}

.subtitle {
  color: #6b7280;
  font-size: 13px;
  margin: 6px 0 0;
}

.refresh-button {
  border: 1px solid #d1d5db;
  background: white;
  border-radius: 7px;
  padding: 8px 12px;
  cursor: pointer;
}

.refresh-button:disabled {
  opacity: 0.6;
  cursor: not-allowed;
}

.tabs {
  display: flex;
  gap: 24px;
  border-bottom: 1px solid #e5e7eb;
  margin-bottom: 18px;
}

.tab-button {
  border: none;
  background: transparent;
  padding: 10px 2px;
  color: #6b7280;
  cursor: pointer;
  font-size: 14px;
  border-bottom: 2px solid transparent;
}

.tab-button.active {
  color: #111827;
  font-weight: 600;
  border-bottom-color: #2563eb;
}

.count {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  min-width: 19px;
  height: 19px;
  padding: 0 5px;
  margin-left: 5px;
  border-radius: 20px;
  background: #dbeafe;
  color: #1d4ed8;
  font-size: 11px;
}

.invitation-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.invitation-card {
  border: 1px solid #e5e7eb;
  border-radius: 9px;
  padding: 16px;
}

.card-main {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  gap: 12px;
}

.card-info h3 {
  font-size: 15px;
  font-weight: 600;
  margin: 0;
  color: #111827;
}

.date-info {
  color: #9ca3af;
  font-size: 12px;
  margin: 7px 0 0;
}

.status-badge {
  flex-shrink: 0;
  border-radius: 20px;
  padding: 5px 9px;
  font-size: 11px;
  font-weight: 600;
}

.status-pending {
  background: #fef3c7;
  color: #92400e;
}

.status-accepted {
  background: #dcfce7;
  color: #166534;
}

.status-declined {
  background: #fee2e2;
  color: #991b1b;
}

.status-expired {
  background: #f3f4f6;
  color: #6b7280;
}

.card-actions {
  display: flex;
  gap: 8px;
  margin-top: 16px;
}

.accept-button,
.decline-button {
  border-radius: 7px;
  padding: 8px 15px;
  font-size: 13px;
  cursor: pointer;
}

.accept-button {
  background: #2563eb;
  color: white;
  border: 1px solid #2563eb;
}

.decline-button {
  background: white;
  color: #4b5563;
  border: 1px solid #d1d5db;
}

.accept-button:disabled,
.decline-button:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

.empty-state {
  text-align: center;
  padding: 32px 16px;
  color: #6b7280;
  font-size: 14px;
}

.empty-title {
  color: #374151;
  font-weight: 600;
  margin: 0;
}

.message {
  padding: 10px 12px;
  border-radius: 7px;
  font-size: 13px;
  margin: 0 0 14px;
}

.error-message {
  color: #991b1b;
  background: #fee2e2;
}

.success-message {
  color: #166534;
  background: #dcfce7;
}

@media (max-width: 600px) {
  .invitation-panel {
    padding: 16px;
  }

  .card-main {
    flex-direction: column;
  }
}
</style>
