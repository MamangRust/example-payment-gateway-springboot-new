package com.sanedge.payment_gateway.domain.responses.transfer.stats.status;

import com.sanedge.payment_gateway.models.transfer.TransferMonthStatusSuccess;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TransferResponseMonthStatusSuccess {
    private String year;
    private String month;
    private Long totalAmount;
    private Integer totalSuccess;

    public static TransferResponseMonthStatusSuccess from(TransferMonthStatusSuccess dto) {
        return TransferResponseMonthStatusSuccess.builder()
                .year(dto.getYear())
                .month(dto.getMonth())
                .totalAmount(dto.getTotalAmount())
                .totalSuccess(dto.getTotalSuccess())
                .build();
    }
}