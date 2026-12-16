
import apiClient from './http'

export type InvitationStatus =
  | 'PENDING'
  | 'ACCEPTED'
  | 'DECLINED'
  | 'EXPIRED'

export interface InvitationListResponse {
  id: number
  projectId: number
  projectName: string
  currency: string
  invitedEmail: string
  invitedByUsername: string
  status: InvitationStatus
  expiresAt: string
  createdAt: string
}

export const projectInvitationApi = {
  getReceivedInvitations: () =>
    apiClient.get<InvitationListResponse[]>('/invitations/received'),

  getSentInvitations: () =>
    apiClient.get<InvitationListResponse[]>('/invitations/sent'),

  acceptInvitation: (invitationId: number) =>
    apiClient.post(`/invitations/${invitationId}/accept`),

  declineInvitation: (invitationId: number) =>
    apiClient.post(`/invitations/${invitationId}/decline`),
  createInvitation: (projectId: number, invitedEmail: string) =>
    apiClient.post(
        `/projects/${projectId}/invitations`,
        { invitedEmail },
    ),
}
