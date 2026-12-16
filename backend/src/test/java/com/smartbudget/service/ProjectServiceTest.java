package com.smartbudget.service;

import com.smartbudget.project.Project;
import com.smartbudget.project.ProjectService;
import com.smartbudget.projectmember.ProjectMember;
import com.smartbudget.projectmember.ProjectRole;
import com.smartbudget.repository.ProjectMemberRepository;
import com.smartbudget.repository.ProjectRepository;
import com.smartbudget.repository.UserRepository;
import com.smartbudget.user.User;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
@Transactional
public class ProjectServiceTest {
    @Autowired
    private ProjectService projectService;
    @Autowired
    private ProjectRepository projectRepository;
    @Autowired
    private ProjectMemberRepository projectMemberRepository;
    @Autowired
    private UserRepository userRepository;

    @Test
    void shouldCreateProjectSuccessfully(){
        User user = new User(
                "testuser",
                "encodedPassword",
                "testuser@example.com"
        );
        User savedUser = userRepository.save(user);

        Project project = projectService.createProject(
          "Germany Travel",
          "travel to germany with friends",
                "EUR",
                savedUser.getId()

        );
        assertTrue(projectRepository.findById(project.getId()).isPresent());
        assertTrue(projectMemberRepository.findByProject_IdAndUser_Id(project.getId(), savedUser.getId()).isPresent());
        ProjectMember member = projectMemberRepository.findByProject_IdAndUser_Id(
                project.getId(), savedUser.getId())
                .orElseThrow();
        assertEquals(ProjectRole.OWNER, member.getRole());


    }
}
