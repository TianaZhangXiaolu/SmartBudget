package com.smartbudget.transactionsplit;

import com.smartbudget.transaction.Transaction;
import com.smartbudget.user.User;
import jakarta.persistence.*;

import java.math.BigDecimal;

@Entity
@Table(name = "transaction_splits",
uniqueConstraints = {
        @UniqueConstraint(
                name = "uk_transaction_splits_transaction_user",
                columnNames = {"transaction_id","user_id"}
        )
})

public class TransactionSplit {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "transaction_id", nullable = false)
    private Transaction transaction;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;
    @Column(name ="share_amount",precision = 12, scale = 2, nullable = false)
    private BigDecimal shareAmount;

    protected TransactionSplit(){}

    public TransactionSplit(
            Transaction transaction,
            User user,
            BigDecimal shareAmount
    ) {
        this.transaction = transaction;
        this.user = user;
        this.shareAmount = shareAmount;
    }

    // Getters

    public Long getId() {
        return id;
    }

    public Transaction getTransaction() {
        return transaction;
    }

    public User getUser() {
        return user;
    }

    public BigDecimal getShareAmount() {
        return shareAmount;
    }

    // Setter

    public void setShareAmount(BigDecimal shareAmount) {
        this.shareAmount = shareAmount;
    }
}
