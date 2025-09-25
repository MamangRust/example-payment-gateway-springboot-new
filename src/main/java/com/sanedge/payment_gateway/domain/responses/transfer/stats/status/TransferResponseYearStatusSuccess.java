package com.sanedge.payment_gateway.domain.responses.transfer.stats.status;

import com.sanedge.payment_gateway.models.transfer.TransferYearStatusSuccess;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TransferResponseYearStatusSuccess {
    private String year;
    private Long totalAmount;
    private Integer totalSuccess;

    public static TransferResponseYearStatusSuccess from(TransferYearStatusSuccess dto) {
        return TransferResponseYearStatusSuccess.builder()
                .year(dto.getYear())
                .totalAmount(dto.getTotalAmount())
                .totalSuccess(dto.getTotalSuccess())
                .build();
    }
}