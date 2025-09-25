package com.sanedge.payment_gateway.domain.responses.withdraw.stats.amount;

import com.sanedge.payment_gateway.models.withdraw.WithdrawYearlyAmount;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WithdrawYearlyAmountResponse {
    private String year;
    private Long totalAmount;

    public static WithdrawYearlyAmountResponse from(WithdrawYearlyAmount dto) {
        return WithdrawYearlyAmountResponse.builder()
                .year(dto.getYear())
                .totalAmount(dto.getTotalAmount())
                .build();
    }
}