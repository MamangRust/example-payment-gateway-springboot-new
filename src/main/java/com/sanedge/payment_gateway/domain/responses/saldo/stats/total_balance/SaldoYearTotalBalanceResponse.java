package com.sanedge.payment_gateway.domain.responses.saldo.stats.total_balance;

import com.sanedge.payment_gateway.models.saldo.SaldoYearTotalBalance;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SaldoYearTotalBalanceResponse {
    private String year;
    private Long totalBalance;

    public static SaldoYearTotalBalanceResponse from(SaldoYearTotalBalance entity) {
        return SaldoYearTotalBalanceResponse.builder()
                .year(entity.getYear())
                .totalBalance(entity.getTotalBalance())
                .build();
    }
}
