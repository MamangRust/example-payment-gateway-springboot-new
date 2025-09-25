package com.sanedge.payment_gateway.domain.responses.merchant.stats.total_amount;

import com.sanedge.payment_gateway.models.merchants.MerchantMonthlyTotalAmount;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MerchantResponseMonthlyTotalAmount {
    private String year;
    private String month;
    private Long totalAmount;

    public static MerchantResponseMonthlyTotalAmount from(MerchantMonthlyTotalAmount model) {
        return MerchantResponseMonthlyTotalAmount.builder()
                .year(model.getYear())
                .month(model.getMonth())
                .totalAmount(model.getTotalAmount())
                .build();
    }
}
