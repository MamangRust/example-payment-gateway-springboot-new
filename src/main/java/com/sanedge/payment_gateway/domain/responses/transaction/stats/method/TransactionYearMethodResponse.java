package com.sanedge.payment_gateway.domain.responses.transaction.stats.method;

import com.sanedge.payment_gateway.models.transaction.TransactionYearMethod;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TransactionYearMethodResponse {
    private String year;
    private String paymentMethod;
    private Integer totalTransactions;
    private Long totalAmount;

    public static TransactionYearMethodResponse from(TransactionYearMethod dto) {
        return TransactionYearMethodResponse.builder()
                .year(dto.getYear())
                .paymentMethod(dto.getPaymentMethod())
                .totalTransactions(dto.getTotalTransactions())
                .totalAmount(dto.getTotalAmount())
                .build();
    }
}
