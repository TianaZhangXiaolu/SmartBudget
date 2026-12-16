
import { describe, it, expect, vi, beforeEach } from 'vitest'
import { mount, flushPromises } from '@vue/test-utils'
import InvitationPanel from '../InvitationPanel.vue'

import { projectInvitationApi } from '@/api/projectInvitationApi'

// Mock API module
vi.mock('@/api/projectInvitationApi', () => ({
  projectInvitationApi: {
    getReceivedInvitations: vi.fn(),
    getSentInvitations: vi.fn(),
    acceptInvitation: vi.fn(),
    declineInvitation: vi.fn(),
  },
}))

describe('InvitationPanel', () => {
    const createInvitation = (overrides = {}) => ({
        id: 1,
        projectId: 10,
        projectName: 'Summer Trip',
        currency: 'EUR',
        invitedEmail: 'test@example.com',
        invitedByUsername: 'Alice',
        status: 'PENDING' as const,
        expiresAt: '2099-12-31T23:59:59Z',
        createdAt: '2026-12-01T10:00:00Z',
        ...overrides,
    })
  beforeEach(() => {
    vi.clearAllMocks()

    vi.mocked(projectInvitationApi.getReceivedInvitations)
      .mockResolvedValue({ data: [] } as any)

    vi.mocked(projectInvitationApi.getSentInvitations)
      .mockResolvedValue({ data: [] } as any)
  })

  it('should render the panel title', async () => {
    const wrapper = mount(InvitationPanel)

    await flushPromises()

    expect(wrapper.find('h2').text()).toBe('Invitations')
  })

  it('should render Received and Sent tabs', async () => {
    const wrapper = mount(InvitationPanel)

    await flushPromises()

    expect(wrapper.text()).toContain('Received')
    expect(wrapper.text()).toContain('Sent')
  })

  it('should display empty state for received invitations initially', async () => {
    const wrapper = mount(InvitationPanel)

    await flushPromises()

    expect(wrapper.text()).toContain('No received invitations')
  })

  it('should switch to sent invitations when clicking Sent', async () => {
    const wrapper = mount(InvitationPanel)

    await flushPromises()

    const sentButton = wrapper.findAll('button')
      .find(button => button.text().includes('Sent'))

    expect(sentButton).toBeDefined()

    await sentButton!.trigger('click')

    expect(wrapper.text()).toContain('No sent invitations')
  })

it('should display received invitation details', async () => {
  const invitation = createInvitation()

  vi.mocked(projectInvitationApi.getReceivedInvitations)
    .mockResolvedValue({ data: [invitation] } as any)

  const wrapper = mount(InvitationPanel)

  await flushPromises()

  expect(wrapper.text()).toContain('Summer Trip')
  expect(wrapper.text()).toContain('Invited by Alice')
  expect(wrapper.text()).toContain('Pending')
})


it('should show Accept and Decline buttons for pending received invitations', async () => {
  const invitation = createInvitation({
    status: 'PENDING',
  })

  vi.mocked(projectInvitationApi.getReceivedInvitations)
    .mockResolvedValue({ data: [invitation] } as any)

  const wrapper = mount(InvitationPanel)

  await flushPromises()

  expect(wrapper.find('.accept-button').exists()).toBe(true)
  expect(wrapper.find('.decline-button').exists()).toBe(true)
})


it('should not show action buttons for accepted invitations', async () => {
  const invitation = createInvitation({
    status: 'ACCEPTED',
  })

  vi.mocked(projectInvitationApi.getReceivedInvitations)
    .mockResolvedValue({ data: [invitation] } as any)

  const wrapper = mount(InvitationPanel)

  await flushPromises()

  expect(wrapper.text()).toContain('Accepted')
  expect(wrapper.find('.accept-button').exists()).toBe(false)
  expect(wrapper.find('.decline-button').exists()).toBe(false)
})


it('should display expired status for expired pending invitations', async () => {
  const invitation = createInvitation({
    status: 'PENDING',
    expiresAt: '2020-01-01T00:00:00Z',
  })

  vi.mocked(projectInvitationApi.getReceivedInvitations)
    .mockResolvedValue({ data: [invitation] } as any)

  const wrapper = mount(InvitationPanel)

  await flushPromises()

  expect(wrapper.text()).toContain('Expired')
  expect(wrapper.find('.accept-button').exists()).toBe(false)
  expect(wrapper.find('.decline-button').exists()).toBe(false)
})


})
