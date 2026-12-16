package com.smartbudget.repository;

import com.smartbudget.settlement.Settlement;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SettlementRepository extends JpaRepository<Settlement, Long> {
    List<Settlement> findByProject_IdOrderBySettledAtDesc(Long projectId);

    List<Settlement> findByFromUser_IdOrderBySettledAtDesc(Long userId);
    List<Settlement> findByToUser_IdOrderBySettledAtDesc(Long userId);
    List<Settlement> findByProject_IdAndToUser_Id(Long projectId, Long userId);
    List<Settlement> findByProject_IdAndFromUser_Id(
            Long projectId,
            Long userId
    );

}
