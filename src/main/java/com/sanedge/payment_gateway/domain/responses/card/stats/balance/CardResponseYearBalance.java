package com.sanedge.payment_gateway.domain.responses.card.stats.balance;

import com.sanedge.payment_gateway.models.card.CardYearBalance;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CardResponseYearBalance {
    private String year;
    private Long totalBalance;

    public static CardResponseYearBalance from(CardYearBalance model) {
        return CardResponseYearBalance.builder()
                .year(model.getYear())
                .totalBalance(model.getTotalBalance())
                .build();
    }
}
