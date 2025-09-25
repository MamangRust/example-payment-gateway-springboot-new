package com.sanedge.payment_gateway.domain.responses.transaction.stats.method;

import com.sanedge.payment_gateway.models.transaction.TransactionMonthMethod;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TransactionMonthMethodResponse {
    private String month;
    private String paymentMethod;
    private Integer totalTransactions;
    private Long totalAmount;

    public static TransactionMonthMethodResponse from(TransactionMonthMethod dto) {
        return TransactionMonthMethodResponse.builder()
                .month(dto.getMonth())
                .paymentMethod(dto.getPaymentMethod())
                .totalTransactions(dto.getTotalTransactions())
                .totalAmount(dto.getTotalAmount())
                .build();
    }
}