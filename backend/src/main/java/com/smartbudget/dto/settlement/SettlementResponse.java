package com.smartbudget.dto.settlement;

import com.smartbudget.settlement.Settlement;
import java.math.BigDecimal;
import java.time.OffsetDateTime;

public record SettlementResponse(
        Long id,
        Long projectId,
        Long fromUserId,
        Long toUserId,
        BigDecimal amount,
        OffsetDateTime settledAt,
        String note
) {
    public static SettlementResponse from(Settlement settlement) {
        return new SettlementResponse(
                settlement.getId(),
                settlement.getProject().getId(),
                settlement.getFromUser().getId(),
                settlement.getToUser().getId(),
                settlement.getAmount(),
                settlement.getSettledAt(),
                settlement.getNote()
        );
    }
}