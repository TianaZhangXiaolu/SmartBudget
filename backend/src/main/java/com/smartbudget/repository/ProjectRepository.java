package com.smartbudget.repository;

import com.smartbudget.project.Project;
import org.springframework.data.jpa.repository.JpaRepository;


import java.util.List;


public interface ProjectRepository extends JpaRepository<Project, Long> {

    List<Project> findByCreatedBy_Id(Long userId);
    Boolean existsByCreatedBy_IdAndName(Long userId, String name);



}
