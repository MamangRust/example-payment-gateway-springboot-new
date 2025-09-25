package com.sanedge.payment_gateway.domain.requests.merchant.statsbyid;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Max;
import lombok.Data;

@Data
public class MonthYearTotalAmountMerchant {
    @Min(1)
    private Integer merchantId;

    @Min(2000)
    @Max(2100)
    private Integer year;
}