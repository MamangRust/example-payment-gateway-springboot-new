package com.sanedge.payment_gateway.domain.responses.transfer.stats.amount;

import com.sanedge.payment_gateway.models.transfer.TransferMonthAmount;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TransferMonthAmountResponse {
    private String month;
    private Long totalAmount;

    public static TransferMonthAmountResponse from(TransferMonthAmount dto) {
        return TransferMonthAmountResponse.builder()
                .month(dto.getMonth())
                .totalAmount(dto.getTotalAmount())
                .build();
    }
}