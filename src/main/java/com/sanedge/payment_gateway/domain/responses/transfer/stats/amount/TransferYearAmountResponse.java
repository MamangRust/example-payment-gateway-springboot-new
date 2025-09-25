package com.sanedge.payment_gateway.domain.responses.transfer.stats.amount;

import com.sanedge.payment_gateway.models.transfer.TransferYearAmount;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TransferYearAmountResponse {
    private String year;
    private Long totalAmount;

    public static TransferYearAmountResponse from(TransferYearAmount dto) {
        return TransferYearAmountResponse.builder()
                .year(dto.getYear())
                .totalAmount(dto.getTotalAmount())
                .build();
    }
}
