package com.smartbudget.projectmember;

import com.smartbudget.project.Project;
import com.smartbudget.user.User;
import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.OffsetDateTime;

@Entity
@Table(
        name = "project_members",
        uniqueConstraints = {
                @UniqueConstraint (
                        name = "uk_project_members_project_user",
                        columnNames = {"project_id", "user_id"}
                        )
        }
)
public class ProjectMember {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "project_id", nullable = false)
    private Project project;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ProjectRole role;
    @CreationTimestamp
    @Column(name = "joined_at", nullable = false, updatable = false)
    private OffsetDateTime joinedAt;

    protected ProjectMember(){}

    public ProjectMember(Project project, User user, ProjectRole role){
        this.project = project;
        this.user = user;
        this.role = role;
    }
    public Long getId(){
        return id;
    }
    public Project getProject(){
        return project;
    }
    public User getUser(){
        return user;
    }
    public ProjectRole getRole(){
        return role;
    }

    public void setProject(Project project){
        this.project = project;
    }
    public OffsetDateTime getJoinedAt() {
        return joinedAt;
    }

}
