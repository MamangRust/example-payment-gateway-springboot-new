package com.sanedge.payment_gateway.domain.responses.transfer;

import com.sanedge.payment_gateway.models.transfer.Transfer;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TransferResponse {
    private Integer id;
    private String transferNo;
    private String transferFrom;
    private String transferTo;
    private Integer transferAmount;
    private String transferTime;
    private String createdAt;
    private String updatedAt;

    public static TransferResponse from(Transfer t) {
        return TransferResponse.builder()
                .id(t.getTransferId().intValue())
                .transferNo(t.getTransferNo().toString())
                .transferFrom(t.getTransferFrom())
                .transferTo(t.getTransferTo())
                .transferAmount(t.getTransferAmount())
                .transferTime(t.getTransferTime() != null ? t.getTransferTime().toString() : null)
                .createdAt(t.getCreatedAt() != null ? t.getCreatedAt().toString() : null)
                .updatedAt(t.getUpdatedAt() != null ? t.getUpdatedAt().toString() : null)
                .build();
    }
}