package com.sanedge.payment_gateway.domain.responses.transaction.stats.status;

import com.sanedge.payment_gateway.models.transaction.TransactionMonthStatusFailed;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TransactionResponseMonthStatusFailed {
    private String year;
    private Long totalAmount;
    private String month;
    private Integer totalFailed;

    public static TransactionResponseMonthStatusFailed from(TransactionMonthStatusFailed dto) {
        return TransactionResponseMonthStatusFailed.builder()
                .year(dto.getYear())
                .month(dto.getMonth())
                .totalAmount(dto.getTotalAmount())
                .totalFailed(dto.getTotalFailed())
                .build();
    }
}