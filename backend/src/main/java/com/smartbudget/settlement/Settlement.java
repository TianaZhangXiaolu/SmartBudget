
package com.smartbudget.settlement;

import com.smartbudget.project.Project;
import com.smartbudget.user.User;
import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

@Entity
@Table(name = "settlements")
public class Settlement {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "project_id", nullable = false)
    private Project project;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "from_user_id", nullable = false)
    private User fromUser;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "to_user_id", nullable = false)
    private User toUser;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal amount;

    @Column(name = "settled_at", nullable = false)
    private OffsetDateTime settledAt;

    @Column(length = 255)
    private String note;

    protected Settlement() {
    }
    public Settlement(
            Project project,
            User fromUser,
            User toUser,
            BigDecimal amount,
            OffsetDateTime settledAt,
            String note
    ) {
        this.project = project;
        this.fromUser = fromUser;
        this.toUser = toUser;
        this.amount = amount;
        this.settledAt = settledAt;
        this.note = note;
    }

    // Getters

    public Long getId() {
        return id;
    }

    public Project getProject() {
        return project;
    }

    public User getFromUser() {
        return fromUser;
    }

    public User getToUser() {
        return toUser;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public OffsetDateTime getSettledAt() {
        return settledAt;
    }

    public String getNote() {
        return note;
    }

    // Setters

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public void setNote(String note) {
        this.note = note;
    }
}
