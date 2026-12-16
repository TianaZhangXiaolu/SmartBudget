
package com.smartbudget.service;

import com.smartbudget.exception.ProjectNotFoundException;
import com.smartbudget.projectmember.ProjectMember;
import com.smartbudget.projectmember.ProjectMemberService;
import com.smartbudget.projectmember.ProjectRole;
import com.smartbudget.repository.ProjectMemberRepository;
import com.smartbudget.repository.ProjectRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.access.AccessDeniedException;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProjectMemberServiceTest {

    @Mock
    private ProjectMemberRepository projectMemberRepository;

    @Mock
    private ProjectRepository projectRepository;

    private ProjectMemberService projectMemberService;

    @BeforeEach
    void setUp() {
        projectMemberService = new ProjectMemberService(
                projectMemberRepository,
                projectRepository
        );
    }

    // 1. Successfully get project members
    @Test
    void getProjectMembers_shouldReturnMembers_whenUserIsMember() {
        Long projectId = 1L;
        Long currentUserId = 10L;

        ProjectMember member1 = mock(ProjectMember.class);
        ProjectMember member2 = mock(ProjectMember.class);

        List<ProjectMember> members = List.of(member1, member2);

        when(projectRepository.existsById(projectId)).thenReturn(true);
        when(projectMemberRepository
                .existsByProject_IdAndUser_Id(projectId, currentUserId))
                .thenReturn(true);
        when(projectMemberRepository.findByProject_Id(projectId))
                .thenReturn(members);

        List<ProjectMember> result =
                projectMemberService.getProjectMembers(
                        projectId, currentUserId
                );

        assertEquals(2, result.size());
        assertEquals(members, result);

        verify(projectMemberRepository).findByProject_Id(projectId);
    }

    // 2. Non-member cannot view project members
    @Test
    void getProjectMembers_shouldThrowAccessDenied_whenUserIsNotMember() {
        Long projectId = 1L;
        Long currentUserId = 20L;

        when(projectRepository.existsById(projectId)).thenReturn(true);
        when(projectMemberRepository
                .existsByProject_IdAndUser_Id(projectId, currentUserId))
                .thenReturn(false);

        assertThrows(
                AccessDeniedException.class,
                () -> projectMemberService.getProjectMembers(
                        projectId, currentUserId
                )
        );

        verify(projectMemberRepository, never())
                .findByProject_Id(projectId);
    }

    // 3. Project does not exist
    @Test
    void getProjectMembers_shouldThrowProjectNotFound_whenProjectDoesNotExist() {
        Long projectId = 99L;
        Long currentUserId = 10L;

        when(projectRepository.existsById(projectId)).thenReturn(false);

        assertThrows(
                ProjectNotFoundException.class,
                () -> projectMemberService.getProjectMembers(
                        projectId, currentUserId
                )
        );

        verify(projectMemberRepository, never())
                .findByProject_Id(projectId);
    }

    // 4. OWNER can remove a MEMBER
    @Test
    void removeMember_shouldDeleteTarget_whenCurrentUserIsOwner() {
        Long projectId = 1L;
        Long ownerId = 10L;
        Long targetUserId = 20L;

        ProjectMember owner = mock(ProjectMember.class);
        ProjectMember target = mock(ProjectMember.class);

        when(projectRepository.existsById(projectId)).thenReturn(true);

        when(projectMemberRepository
                .findByProject_IdAndUser_Id(projectId, ownerId))
                .thenReturn(Optional.of(owner));

        when(owner.getRole()).thenReturn(ProjectRole.OWNER);

        when(projectMemberRepository
                .findByProject_IdAndUser_Id(projectId, targetUserId))
                .thenReturn(Optional.of(target));

        when(target.getRole()).thenReturn(ProjectRole.MEMBER);

        assertDoesNotThrow(() ->
                projectMemberService.removeMember(
                        projectId, targetUserId, ownerId
                )
        );

        verify(projectMemberRepository).delete(target);
    }

    // 5. MEMBER cannot remove another member
    @Test
    void removeMember_shouldThrowAccessDenied_whenCurrentUserIsMember() {
        Long projectId = 1L;
        Long currentUserId = 20L;
        Long targetUserId = 30L;

        ProjectMember member = mock(ProjectMember.class);

        when(projectRepository.existsById(projectId)).thenReturn(true);

        when(projectMemberRepository
                .findByProject_IdAndUser_Id(projectId, currentUserId))
                .thenReturn(Optional.of(member));

        when(member.getRole()).thenReturn(ProjectRole.MEMBER);

        assertThrows(
                AccessDeniedException.class,
                () -> projectMemberService.removeMember(
                        projectId, targetUserId, currentUserId
                )
        );

        verify(projectMemberRepository, never()).delete(any());
    }

    // 6. OWNER cannot remove themselves
    @Test
    void removeMember_shouldThrowException_whenOwnerRemovesThemselves() {
        Long projectId = 1L;
        Long ownerId = 10L;

        ProjectMember owner = mock(ProjectMember.class);

        when(projectRepository.existsById(projectId)).thenReturn(true);

        when(projectMemberRepository
                .findByProject_IdAndUser_Id(projectId, ownerId))
                .thenReturn(Optional.of(owner));

        when(owner.getRole()).thenReturn(ProjectRole.OWNER);

        assertThrows(
                IllegalArgumentException.class,
                () -> projectMemberService.removeMember(
                        projectId, ownerId, ownerId
                )
        );

        verify(projectMemberRepository, never()).delete(any());
    }

    // 7. MEMBER can leave the project
    @Test
    void leaveProject_shouldDeleteMembership_whenUserIsMember() {
        Long projectId = 1L;
        Long currentUserId = 20L;

        ProjectMember membership = mock(ProjectMember.class);

        when(projectRepository.existsById(projectId)).thenReturn(true);

        when(projectMemberRepository
                .findByProject_IdAndUser_Id(projectId, currentUserId))
                .thenReturn(Optional.of(membership));

        when(membership.getRole()).thenReturn(ProjectRole.MEMBER);

        assertDoesNotThrow(() ->
                projectMemberService.leaveProject(
                        projectId, currentUserId
                )
        );

        verify(projectMemberRepository).delete(membership);
    }

    // 8. OWNER cannot leave the project
    @Test
    void leaveProject_shouldThrowException_whenUserIsOwner() {
        Long projectId = 1L;
        Long currentUserId = 10L;

        ProjectMember membership = mock(ProjectMember.class);

        when(projectRepository.existsById(projectId)).thenReturn(true);

        when(projectMemberRepository
                .findByProject_IdAndUser_Id(projectId, currentUserId))
                .thenReturn(Optional.of(membership));

        when(membership.getRole()).thenReturn(ProjectRole.OWNER);

        assertThrows(
                IllegalArgumentException.class,
                () -> projectMemberService.leaveProject(
                        projectId, currentUserId
                )
        );

        verify(projectMemberRepository, never()).delete(any());
    }
}
