package com.sanedge.payment_gateway.domain.responses.saldo.stats.balance;

import com.sanedge.payment_gateway.models.saldo.SaldoYearBalance;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SaldoYearBalanceResponse {
    private String year;
    private Long totalBalance;

    public static SaldoYearBalanceResponse from(SaldoYearBalance entity) {
        return SaldoYearBalanceResponse.builder()
                .year(entity.getYear())
                .totalBalance(entity.getTotalBalance())
                .build();
    }
}