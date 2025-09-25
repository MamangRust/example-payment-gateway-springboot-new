package com.sanedge.payment_gateway.domain.responses.merchant.stats.method;

import com.sanedge.payment_gateway.models.merchants.MerchantYearlyPaymentMethod;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MerchantResponseYearlyPaymentMethod {
    private String year;
    private String paymentMethod;
    private Long totalAmount;

    public static MerchantResponseYearlyPaymentMethod from(MerchantYearlyPaymentMethod model) {
        return MerchantResponseYearlyPaymentMethod.builder()
                .year(model.getYear())
                .paymentMethod(model.getPaymentMethod())
                .totalAmount(model.getTotalAmount())
                .build();
    }
}
