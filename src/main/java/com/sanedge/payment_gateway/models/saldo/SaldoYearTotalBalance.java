package com.sanedge.payment_gateway.models.saldo;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class SaldoYearTotalBalance {
    private String year;
    private Long totalBalance;
}