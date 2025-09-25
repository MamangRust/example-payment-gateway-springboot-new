package com.sanedge.payment_gateway.models.saldo;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class SaldoMonthBalance {
    private String month;
    private Long totalBalance;
}
