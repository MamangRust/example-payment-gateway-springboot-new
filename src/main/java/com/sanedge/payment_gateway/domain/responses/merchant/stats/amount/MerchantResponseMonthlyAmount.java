package com.sanedge.payment_gateway.domain.responses.merchant.stats.amount;

import com.sanedge.payment_gateway.models.merchants.MerchantMonthlyAmount;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MerchantResponseMonthlyAmount {
    private String month;
    private Long totalAmount;

    public static MerchantResponseMonthlyAmount from(MerchantMonthlyAmount model) {
        return MerchantResponseMonthlyAmount.builder()
                .month(model.getMonth())
                .totalAmount(model.getTotalAmount())
                .build();
    }
}