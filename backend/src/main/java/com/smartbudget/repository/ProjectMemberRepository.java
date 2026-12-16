package com.smartbudget.repository;

import com.smartbudget.project.Project;
import com.smartbudget.projectmember.ProjectMember;
import com.smartbudget.projectmember.ProjectRole;
import org.springframework.data.domain.Example;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ProjectMemberRepository extends JpaRepository<ProjectMember,Long> {
    List<ProjectMember> findByProject_Id(Long projectId);
    List<ProjectMember> findByUser_Id(Long userId);

    Optional<ProjectMember> findByProject_IdAndUser_Id(Long projectId, Long userId);

    boolean existsByProject_IdAndUser_Id(Long projectId, Long userId);
    boolean existsByProject_IdAndRole(Long projectId, ProjectRole role);
    void deleteByProject_IdAndUser_Id(Long projectId, Long userId);
}
