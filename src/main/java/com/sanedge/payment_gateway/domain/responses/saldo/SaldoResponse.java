package com.sanedge.payment_gateway.domain.responses.saldo;

import com.sanedge.payment_gateway.models.saldo.Saldo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SaldoResponse {
        private Integer id;
        private String cardNumber;
        private Integer totalBalance;
        private Integer withdrawAmount;
        private String withdrawTime;
        private String createdAt;
        private String updatedAt;

        public static SaldoResponse from(Saldo saldo) {
                return SaldoResponse.builder()
                                .id(saldo.getSaldoId().intValue())
                                .cardNumber(saldo.getCardNumber())
                                .totalBalance(saldo.getTotalBalance())
                                .withdrawAmount(saldo.getWithdrawAmount())
                                .withdrawTime(
                                                saldo.getWithdrawTime() != null ? saldo.getWithdrawTime().toString()
                                                                : null)
                                .createdAt(
                                                saldo.getCreatedAt() != null ? saldo.getCreatedAt().toString() : null)
                                .updatedAt(
                                                saldo.getUpdatedAt() != null ? saldo.getUpdatedAt().toString() : null)
                                .build();
        }
}
