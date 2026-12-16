
package com.smartbudget.project;


import com.smartbudget.exception.ProjectNotFoundException;
import com.smartbudget.projectmember.ProjectMember;
import com.smartbudget.projectmember.ProjectRole;
import com.smartbudget.repository.ProjectMemberRepository;
import com.smartbudget.repository.ProjectRepository;
import com.smartbudget.repository.UserRepository;
import com.smartbudget.user.User;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import org.springframework.security.access.AccessDeniedException;
import java.util.List;
import java.util.Objects;

@Service
public class ProjectService {

    private final ProjectRepository projectRepository;
    private final ProjectMemberRepository projectMemberRepository;
    private final UserRepository userRepository;

    // Constructor Injection
    public ProjectService(
            ProjectRepository projectRepository,
            ProjectMemberRepository projectMemberRepository,
            UserRepository userRepository) {

        this.projectRepository = projectRepository;
        this.projectMemberRepository = projectMemberRepository;
        this.userRepository = userRepository;
    }

    /**
     * Create a project and automatically add
     * the creator as the OWNER.
     */
    @Transactional
    public Project createProject(
            String name,
            String description,
            String currency,
            Long userId) {

        // 1. Get current user ID (temporary mock)


        // 2. Find the user
        User user = userRepository.findById(userId)
                .orElseThrow(() ->
                        new IllegalArgumentException("User not found"));

        // 3. Create a new project
        Project project = new Project(
                name,
                description,
                user,
                currency
        );

        // 4. Save the project
        Project savedProject = projectRepository.save(project);

        // 5. Create project membership with OWNER role
        ProjectMember ownerMembership = new ProjectMember(
                savedProject,
                user,
                ProjectRole.OWNER
        );

        // 6. Save the membership
        projectMemberRepository.save(ownerMembership);

        // 7. Return the saved project
        return savedProject;
    }

    @Transactional(readOnly = true)
    public List<Project> getUserProjects(Long userId) {

        if (userId == null) {
            return List.of();
        }

        return projectMemberRepository.findByUser_Id(userId).stream()
                .map(ProjectMember::getProject)
                .filter(Objects::nonNull)
                .distinct()
                .toList();
    }
    @Transactional(readOnly = true)
    public Project getProjectById(Long projectId, Long userId) {

        // 1. Validate input
        if (projectId == null || userId == null) {
            throw new IllegalArgumentException(
                    "Project ID and User ID must not be null"
            );
        }

        // 2. Find project
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() ->
                        new ProjectNotFoundException("Project not found")
                );

        // 3. Check whether user is a project member
        boolean isMember =
                projectMemberRepository.existsByProject_IdAndUser_Id(
                        projectId, userId
                );

        if (!isMember) {
            throw new AccessDeniedException(
                    "You are not a member of this project"
            );
        }

        // 4. Return project
        return project;
    }
    @Transactional
    public Project updateProject(
            Long projectId,
            Long userId,
            String name,
            String description) {

        // 1. Validate input
        if (projectId == null || userId == null) {
            throw new IllegalArgumentException(
                    "Project ID and User ID must not be null"
            );
        }

        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException(
                    "Project name must not be blank"
            );
        }

        // 2. Find project
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() ->
                        new ProjectNotFoundException("Project not found")
                );

        // 3. Find membership
        ProjectMember membership =
                projectMemberRepository.findByProject_IdAndUser_Id(
                        projectId, userId
                ).orElseThrow(() ->
                        new AccessDeniedException(
                                "You are not a member of this project"
                        )
                );

        // 4. Only OWNER can update the project
        if (membership.getRole() != ProjectRole.OWNER) {
            throw new AccessDeniedException(
                    "Only the project owner can update this project"
            );
        }

        // 5. Update project information
        project.setName(name.trim());
        project.setDescription(
                description == null || description.isBlank()
                        ? null
                        : description.trim()
        );

        // 6. Save and return
        return projectRepository.save(project);
    }
    @Transactional
    public void deleteProject(Long projectId, Long userId) {

        // 1. Validate input
        if (projectId == null || userId == null) {
            throw new IllegalArgumentException(
                    "Project ID and User ID must not be null"
            );
        }

        // 2. Find project
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() ->
                        new ProjectNotFoundException("Project not found")
                );

        // 3. Find membership
        ProjectMember membership =
                projectMemberRepository.findByProject_IdAndUser_Id(
                        projectId, userId
                ).orElseThrow(() ->
                        new AccessDeniedException(
                                "You are not a member of this project"
                        )
                );

        // 4. Only OWNER can delete the project
        if (membership.getRole() != ProjectRole.OWNER) {
            throw new AccessDeniedException(
                    "Only the project owner can delete this project"
            );
        }

        // 5. Delete project
        projectRepository.delete(project);
    }

}
