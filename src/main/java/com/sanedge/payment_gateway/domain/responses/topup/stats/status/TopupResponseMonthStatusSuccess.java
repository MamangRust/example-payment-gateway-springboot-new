package com.sanedge.payment_gateway.domain.responses.topup.stats.status;

import com.sanedge.payment_gateway.models.topup.TopupMonthStatusSuccess;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TopupResponseMonthStatusSuccess {
    private String year;
    private String month;
    private Long totalAmount;
    private Integer totalSuccess;

    public static TopupResponseMonthStatusSuccess from(TopupMonthStatusSuccess dto) {
        return TopupResponseMonthStatusSuccess.builder()
                .year(dto.getYear())
                .month(dto.getMonth())
                .totalAmount(dto.getTotalAmount())
                .totalSuccess(dto.getTotalSuccess())
                .build();
    }
}