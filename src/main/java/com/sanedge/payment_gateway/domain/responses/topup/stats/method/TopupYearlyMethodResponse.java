package com.sanedge.payment_gateway.domain.responses.topup.stats.method;

import com.sanedge.payment_gateway.models.topup.TopupYearMethod;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TopupYearlyMethodResponse {
    private String year;
    private String topupMethod;
    private Integer totalTopups;
    private Long totalAmount;

    public static TopupYearlyMethodResponse from(TopupYearMethod dto) {
        return TopupYearlyMethodResponse.builder()
                .year(dto.getYear())
                .topupMethod(dto.getTopupMethod())
                .totalTopups(dto.getTotalTopups())
                .totalAmount(dto.getTotalAmount())
                .build();
    }
}