package com.sanedge.payment_gateway.service.impl.saldo;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.sanedge.payment_gateway.domain.requests.saldo.CreateSaldoRequest;
import com.sanedge.payment_gateway.domain.requests.saldo.UpdateSaldoRequest;
import com.sanedge.payment_gateway.domain.responses.api.ApiResponse;
import com.sanedge.payment_gateway.domain.responses.saldo.SaldoResponse;
import com.sanedge.payment_gateway.domain.responses.saldo.SaldoResponseDeleteAt;
import com.sanedge.payment_gateway.exception.ResourceNotFoundException;
import com.sanedge.payment_gateway.models.saldo.Saldo;
import com.sanedge.payment_gateway.repository.card.CardQueryRepository;
import com.sanedge.payment_gateway.repository.saldo.SaldoCommandRepository;
import com.sanedge.payment_gateway.repository.saldo.SaldoQueryRepository;
import com.sanedge.payment_gateway.service.saldo.SaldoCommandService;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class SaldoCommandImplService implements SaldoCommandService {
    private CardQueryRepository cardQueryRepository;
    private SaldoCommandRepository saldoCommandRepository;
    private SaldoQueryRepository saldoQueryRepository;

    @Autowired
    public SaldoCommandImplService(CardQueryRepository cardQueryRepository,
            SaldoCommandRepository saldoCommandRepository, SaldoQueryRepository saldoQueryRepository) {
        this.cardQueryRepository = cardQueryRepository;
        this.saldoCommandRepository = saldoCommandRepository;
        this.saldoQueryRepository = saldoQueryRepository;
    }

    @Override
    public ApiResponse<SaldoResponse> create(CreateSaldoRequest request) {
        log.info("Creating saldo for card_number={}", request.getCardNumber());

        cardQueryRepository.findCardByCardNumber(request.getCardNumber())
                .orElseThrow(() -> {
                    log.error("Card {} not found", request.getCardNumber());
                    return new ResourceNotFoundException("Card not found");
                });

        Saldo saldo = new Saldo();

        saldo.setCardNumber(request.getCardNumber());
        saldo.setTotalBalance(request.getTotalBalance());
        saldo.setWithdrawAmount(null);
        saldo.setWithdrawTime(null);

        Saldo savedSaldo = saldoCommandRepository.save(saldo);

        log.info("Saldo created successfully with id={} for card={}", savedSaldo.getSaldoId(), request.getCardNumber());

        return ApiResponse.<SaldoResponse>builder()
                .status("success")
                .message("Saldo created successfully")
                .data(SaldoResponse.from(savedSaldo))
                .build();
    }

    @Override
    public ApiResponse<SaldoResponse> update(UpdateSaldoRequest request) {
        log.info("Updating saldo id={} for card={}", request.getSaldoId(), request.getCardNumber());

        if (request.getSaldoId() == null) {
            log.error("saldo_id is required");
            throw new IllegalArgumentException("saldo_id is required");
        }

        cardQueryRepository.findCardByCardNumber(request.getCardNumber())
                .orElseThrow(() -> {
                    log.error("Card {} not found during update", request.getCardNumber());
                    return new ResourceNotFoundException("Card not found");
                });

        Saldo saldo = saldoQueryRepository.findById(request.getSaldoId().longValue())
                .orElseThrow(() -> new ResourceNotFoundException(""));

        saldo.setCardNumber(request.getCardNumber());
        saldo.setTotalBalance(request.getTotalBalance());

        Saldo updateSaldo = saldoCommandRepository.save(saldo);

        log.info("Saldo updated successfully with id={} for card={}", updateSaldo.getSaldoId(),
                request.getCardNumber());

        return ApiResponse.<SaldoResponse>builder()
                .status("success")
                .message("Saldo updated successfully")
                .data(SaldoResponse.from(updateSaldo))
                .build();
    }

    @Override
    public ApiResponse<SaldoResponseDeleteAt> trash(Integer id) {
        log.info("🗑️ Trashing saldo id={}", id);

        try {
            Saldo saldo = saldoCommandRepository.trashed(id.longValue());
            return ApiResponse.<SaldoResponseDeleteAt>builder()
                    .status("success")
                    .message("🗑️ Saldo trashed successfully!")
                    .data(SaldoResponseDeleteAt.from(saldo))
                    .build();
        } catch (Exception e) {
            log.error("💥 Failed to trash saldo id={}", id, e);
            throw new ResourceNotFoundException("Failed to trash saldo", e);
        }
    }

    @Override
    public ApiResponse<SaldoResponseDeleteAt> restore(Integer id) {
        log.info("♻️ Restoring saldo id={}", id);

        try {
            Saldo saldo = saldoCommandRepository.restore(id.longValue());
            return ApiResponse.<SaldoResponseDeleteAt>builder()
                    .status("success")
                    .message("♻️ Saldo restored successfully!")
                    .data(SaldoResponseDeleteAt.from(saldo))
                    .build();
        } catch (Exception e) {
            log.error("💥 Failed to restore saldo id={}", id, e);
            throw new ResourceNotFoundException("Failed to restore saldo", e);
        }
    }

    @Override
    public ApiResponse<Boolean> delete(Integer id) {
        log.info("🧨 Permanently deleting saldo id={}", id);

        try {
            saldoCommandRepository.deletePermanent(id.longValue());
            return ApiResponse.<Boolean>builder()
                    .status("success")
                    .message("🧨 Saldo permanently deleted!")
                    .data(true)
                    .build();
        } catch (Exception e) {
            log.error("💥 Failed to permanently delete saldo id={}", id, e);
            throw new ResourceNotFoundException("Failed to permanently delete saldo", e);
        }
    }

    @Override
    public ApiResponse<Boolean> restoreAll() {
        log.info("🔄 Restoring ALL trashed saldos");

        try {
            saldoCommandRepository.restoreAllDeleted();
            return ApiResponse.<Boolean>builder()
                    .status("success")
                    .message("🔄 All saldos restored successfully!")
                    .data(true)
                    .build();
        } catch (Exception e) {
            log.error("💥 Failed to restore all saldos", e);
            throw new ResourceNotFoundException("Failed to restore all saldos", e);
        }
    }

    @Override
    public ApiResponse<Boolean> deleteAll() {
        log.info("💣 Permanently deleting ALL trashed saldos");

        try {
            saldoCommandRepository.deleteAllDeleted();
            return ApiResponse.<Boolean>builder()
                    .status("success")
                    .message("💣 All saldos permanently deleted!")
                    .data(true)
                    .build();
        } catch (Exception e) {
            log.error("💥 Failed to delete all saldos", e);
            throw new ResourceNotFoundException("Failed to delete all saldos", e);
        }
    }

}
