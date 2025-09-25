package com.sanedge.payment_gateway.domain.responses.withdraw.stats.status;

import com.sanedge.payment_gateway.models.withdraw.WithdrawYearStatusSuccess;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WithdrawResponseYearStatusSuccess {
    private String year;
    private Long totalAmount;
    private Integer totalSuccess;

    public static WithdrawResponseYearStatusSuccess from(WithdrawYearStatusSuccess dto) {
        return WithdrawResponseYearStatusSuccess.builder()
                .year(dto.getYear())
                .totalAmount(dto.getTotalAmount())
                .totalSuccess(dto.getTotalSuccess())
                .build();
    }
}
