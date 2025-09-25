package com.sanedge.payment_gateway.domain.responses.topup.stats.status;

import com.sanedge.payment_gateway.models.topup.TopupMonthStatusFailed;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TopupResponseMonthStatusFailed {
    private String year;
    private String month;
    private Long totalAmount;
    private Integer totalFailed;

    public static TopupResponseMonthStatusFailed from(TopupMonthStatusFailed dto) {
        return TopupResponseMonthStatusFailed.builder()
                .year(dto.getYear())
                .month(dto.getMonth())
                .totalAmount(dto.getTotalAmount())
                .totalFailed(dto.getTotalFailed())
                .build();
    }
}