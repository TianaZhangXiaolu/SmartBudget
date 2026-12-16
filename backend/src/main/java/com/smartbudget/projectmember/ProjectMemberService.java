
package com.smartbudget.projectmember;

import com.smartbudget.exception.ProjectNotFoundException;
import com.smartbudget.repository.ProjectMemberRepository;
import com.smartbudget.repository.ProjectRepository;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ProjectMemberService {

    private final ProjectMemberRepository projectMemberRepository;
    private final ProjectRepository projectRepository;

    public ProjectMemberService(
            ProjectMemberRepository projectMemberRepository,
            ProjectRepository projectRepository
    ) {
        this.projectMemberRepository = projectMemberRepository;
        this.projectRepository = projectRepository;
    }

    // Get all members of a project
    @Transactional(readOnly = true)
    public List<ProjectMember> getProjectMembers(
            Long projectId,
            Long currentUserId
    ) {
        // 1. Validate input
        if (projectId == null || currentUserId == null) {
            throw new IllegalArgumentException(
                    "Project ID and User ID must not be null"
            );
        }

        // 2. Check whether project exists
        if (!projectRepository.existsById(projectId)) {
            throw new ProjectNotFoundException("Project not found");
        }

        // 3. Check whether current user is a member
        boolean isMember =
                projectMemberRepository.existsByProject_IdAndUser_Id(
                        projectId, currentUserId
                );

        if (!isMember) {
            throw new AccessDeniedException(
                    "You are not a member of this project"
            );
        }

        // 4. Return all project members
        return projectMemberRepository.findByProject_Id(projectId);
    }

    // Remove a member from a project
    @Transactional
    public void removeMember(
            Long projectId,
            Long targetUserId,
            Long currentUserId
    ) {
        // 1. Validate input
        if (projectId == null || targetUserId == null
                || currentUserId == null) {
            throw new IllegalArgumentException(
                    "Project ID and User IDs must not be null"
            );
        }

        // 2. Check whether project exists
        if (!projectRepository.existsById(projectId)) {
            throw new ProjectNotFoundException("Project not found");
        }

        // 3. Find current user's membership
        ProjectMember currentMembership =
                projectMemberRepository.findByProject_IdAndUser_Id(
                        projectId, currentUserId
                ).orElseThrow(() ->
                        new AccessDeniedException(
                                "You are not a member of this project"
                        )
                );

        // 4. Only OWNER can remove members
        if (currentMembership.getRole() != ProjectRole.OWNER) {
            throw new AccessDeniedException(
                    "Only the project owner can remove members"
            );
        }

        // 5. Find target member
        ProjectMember targetMembership =
                projectMemberRepository.findByProject_IdAndUser_Id(
                        projectId, targetUserId
                ).orElseThrow(() ->
                        new IllegalArgumentException(
                                "Target user is not a member of this project"
                        )
                );

        // 6. OWNER cannot remove themselves
        if (targetMembership.getRole() == ProjectRole.OWNER) {
            throw new IllegalArgumentException(
                    "The project owner cannot be removed"
            );
        }

        // 7. Remove membership
        projectMemberRepository.delete(targetMembership);
    }

    // Leave a project
    @Transactional
    public void leaveProject(
            Long projectId,
            Long currentUserId
    ) {
        // 1. Validate input
        if (projectId == null || currentUserId == null) {
            throw new IllegalArgumentException(
                    "Project ID and User ID must not be null"
            );
        }

        // 2. Check whether project exists
        if (!projectRepository.existsById(projectId)) {
            throw new ProjectNotFoundException("Project not found");
        }

        // 3. Find current user's membership
        ProjectMember membership =
                projectMemberRepository.findByProject_IdAndUser_Id(
                        projectId, currentUserId
                ).orElseThrow(() ->
                        new IllegalArgumentException(
                                "You are not a member of this project"
                        )
                );

        // 4. OWNER cannot leave directly
        if (membership.getRole() == ProjectRole.OWNER) {
            throw new IllegalArgumentException(
                    "The project owner cannot leave the project. "
                            + "Transfer ownership first."
            );
        }

        // 5. Remove current user's membership
        projectMemberRepository.delete(membership);
    }
}
