package com.sanedge.payment_gateway.domain.responses.card.stats.balance;

import com.sanedge.payment_gateway.models.card.CardMonthBalance;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CardResponseMonthBalance {
    private String month;
    private Long totalBalance;

    public static CardResponseMonthBalance from(CardMonthBalance model) {
        return CardResponseMonthBalance.builder()
                .month(model.getMonth())
                .totalBalance(model.getTotalBalance())
                .build();
    }
}