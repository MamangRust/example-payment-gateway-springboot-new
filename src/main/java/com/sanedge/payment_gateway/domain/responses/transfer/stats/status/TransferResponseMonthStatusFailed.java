package com.sanedge.payment_gateway.domain.responses.transfer.stats.status;

import com.sanedge.payment_gateway.models.transfer.TransferMonthStatusFailed;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TransferResponseMonthStatusFailed {
    private String year;
    private Long totalAmount;
    private String month;
    private Integer totalFailed;

    public static TransferResponseMonthStatusFailed from(TransferMonthStatusFailed dto) {
        return TransferResponseMonthStatusFailed.builder()
                .year(dto.getYear())
                .month(dto.getMonth())
                .totalAmount(dto.getTotalAmount())
                .totalFailed(dto.getTotalFailed())
                .build();
    }
}