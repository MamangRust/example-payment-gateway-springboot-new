package com.sanedge.payment_gateway.domain.responses.saldo.stats.balance;

import com.sanedge.payment_gateway.models.saldo.SaldoMonthBalance;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SaldoMonthBalanceResponse {
    private String month;
    private Long totalBalance;

    public static SaldoMonthBalanceResponse from(SaldoMonthBalance entity) {
        return SaldoMonthBalanceResponse.builder()
                .month(entity.getMonth())
                .totalBalance(entity.getTotalBalance())
                .build();
    }
}