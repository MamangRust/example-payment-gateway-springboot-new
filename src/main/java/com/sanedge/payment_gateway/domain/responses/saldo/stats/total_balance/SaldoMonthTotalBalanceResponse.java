package com.sanedge.payment_gateway.domain.responses.saldo.stats.total_balance;

import com.sanedge.payment_gateway.models.saldo.SaldoMonthTotalBalance;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SaldoMonthTotalBalanceResponse {
    private String month;
    private String year;
    private Long totalBalance;

    public static SaldoMonthTotalBalanceResponse from(SaldoMonthTotalBalance entity) {
        return SaldoMonthTotalBalanceResponse.builder()
                .month(entity.getMonth())
                .year(entity.getYear())
                .totalBalance(entity.getTotalBalance())
                .build();
    }
}