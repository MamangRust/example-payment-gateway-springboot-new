package com.sanedge.payment_gateway.service.impl.topup;

import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.Set;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.sanedge.payment_gateway.domain.requests.topup.CreateTopupRequest;
import com.sanedge.payment_gateway.domain.requests.topup.UpdateTopupRequest;
import com.sanedge.payment_gateway.domain.responses.api.ApiResponse;
import com.sanedge.payment_gateway.domain.responses.topup.TopupResponse;
import com.sanedge.payment_gateway.domain.responses.topup.TopupResponseDeleteAt;
import com.sanedge.payment_gateway.enums.Status;
import com.sanedge.payment_gateway.exception.ResourceNotFoundException;
import com.sanedge.payment_gateway.models.saldo.Saldo;
import com.sanedge.payment_gateway.models.topup.Topup;
import com.sanedge.payment_gateway.repository.card.CardQueryRepository;
import com.sanedge.payment_gateway.repository.saldo.SaldoCommandRepository;
import com.sanedge.payment_gateway.repository.saldo.SaldoQueryRepository;
import com.sanedge.payment_gateway.repository.topup.TopupCommandRepository;
import com.sanedge.payment_gateway.repository.topup.TopupQueryRepository;
import com.sanedge.payment_gateway.service.topup.TopupCommandService;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Validator;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class TopupCommandImplService implements TopupCommandService {
    private CardQueryRepository cardQueryRepository;
    private SaldoQueryRepository saldoQueryRepository;
    private SaldoCommandRepository saldoCommandRepository;
    private TopupQueryRepository topupQueryRepository;
    private TopupCommandRepository topupCommandRepository;
    private Validator validator;

    @Autowired
    public TopupCommandImplService(CardQueryRepository cardQueryRepository, SaldoQueryRepository saldoQueryRepository,
            SaldoCommandRepository saldoCommandRepository,
            TopupQueryRepository topupQueryRepository, TopupCommandRepository topupCommandRepository,
            Validator validator) {
        this.cardQueryRepository = cardQueryRepository;
        this.saldoQueryRepository = saldoQueryRepository;
        this.saldoCommandRepository = saldoCommandRepository;
        this.topupQueryRepository = topupQueryRepository;
        this.topupCommandRepository = topupCommandRepository;
        this.validator = validator;
    }

    @Override
    public ApiResponse<TopupResponse> create(CreateTopupRequest req) {
        log.info("🚀 Starting CreateTopup: {}", req);

        validateRequest(req);

        cardQueryRepository.findCardByCardNumber(req.getCardNumber())
                .orElseThrow(() -> {
                    log.error("❌ Card not found: {}", req.getCardNumber());
                    return new ResourceNotFoundException("Card not found");
                });

        UUID topupNo = UUID.randomUUID();

        Topup topup = new Topup();

        topup.setTopupNo(topupNo);
        topup.setCardNumber(req.getCardNumber());
        topup.setTopupAmount(req.getTopupAmount());
        topup.setTopupMethod(req.getTopupMethod());
        topup.setStatus(Status.PENDING);
        topup.setTopupTime(Timestamp.valueOf(LocalDateTime.now()));
        topup.setCreatedAt(Timestamp.valueOf(LocalDateTime.now()));
        topup.setUpdatedAt(Timestamp.valueOf(LocalDateTime.now()));

        Topup savedTopup = topupCommandRepository.save(topup);

        Saldo saldo = saldoQueryRepository.findByCardNumber(req.getCardNumber())
                .orElseThrow(() -> {
                    log.error("❌ Saldo not found for card: {}", req.getCardNumber());
                    topupCommandRepository.updateTopupStatus(savedTopup.getTopupId(), "FAILED");
                    return new ResourceNotFoundException("Saldo not found");
                });

        int newBalance = saldo.getTotalBalance() + req.getTopupAmount();
        saldo.setTotalBalance(newBalance);
        try {
            saldoCommandRepository.updateBalanceByCardNumber(saldo.getCardNumber(), newBalance);
        } catch (Exception e) {
            log.error("❌ Failed to update saldo", e);
            topupCommandRepository.updateTopupStatus(savedTopup.getTopupId(), "FAILED");
            throw new ResourceNotFoundException("Failed to update saldo");
        }

        savedTopup.setStatus(Status.SUCCESS);
        savedTopup.setUpdatedAt(Timestamp.valueOf(LocalDateTime.now()));
        topupCommandRepository.save(savedTopup);

        TopupResponse response = TopupResponse.from(savedTopup);

        log.info("✅ CreateTopup completed: card={} topup_amount={} new_balance={}",
                req.getCardNumber(), req.getTopupAmount(), newBalance);

        return ApiResponse.<TopupResponse>builder().status("success").message("Topup berhasil diproses").data(response)
                .build();
    }

    @Override
    public ApiResponse<TopupResponse> update(UpdateTopupRequest req) {
        log.info("🚀 Starting UpdateTopup: {}", req);

        validateRequest(req);

        Integer topupId = req.getTopupId();
        if (topupId == null) {
            log.error("topup_id is required");
            return new ApiResponse<>("error", "topup_id is required", null);
        }

        cardQueryRepository.findCardByCardNumber(req.getCardNumber())
                .orElseGet(() -> {
                    log.error("❌ Card not found: {}", req.getCardNumber());
                    topupCommandRepository.updateTopupStatus(topupId.longValue(), Status.FAILED.toString());
                    throw new ResourceNotFoundException("Card not found");
                });

        Topup existingTopup = topupQueryRepository.findById(topupId.longValue())
                .orElseThrow(() -> {
                    log.error("❌ Topup {} not found", topupId);
                    topupCommandRepository.updateTopupStatus(topupId.longValue(), Status.FAILED.toString());
                    return new ResourceNotFoundException("Topup not found");
                });

        int difference = req.getTopupAmount() - existingTopup.getTopupAmount();

        existingTopup.setTopupAmount(req.getTopupAmount());
        existingTopup.setUpdatedAt(Timestamp.valueOf(LocalDateTime.now()));
        try {
            topupCommandRepository.save(existingTopup);
        } catch (Exception e) {
            log.error("❌ Failed to update topup", e);
            topupCommandRepository.updateTopupStatus(topupId.longValue(), Status.FAILED.toString());
            throw new ResourceNotFoundException("Failed to update topup");
        }

        Saldo saldo = saldoQueryRepository.findByCardNumber(req.getCardNumber())
                .orElseThrow(() -> {
                    log.error("❌ Saldo not found for card: {}", req.getCardNumber());
                    topupCommandRepository.updateTopupStatus(topupId.longValue(), Status.FAILED.toString());
                    throw new ResourceNotFoundException("Saldo not found");
                });

        int newBalance = saldo.getTotalBalance() + difference;
        saldo.setTotalBalance(newBalance);
        try {
            saldoCommandRepository.updateBalanceByCardNumber(saldo.getCardNumber(), newBalance);
        } catch (Exception e) {
            log.error("❌ Failed to update saldo", e);
            existingTopup.setTopupAmount(existingTopup.getTopupAmount() - difference);
            topupCommandRepository.save(existingTopup);
            topupCommandRepository.updateTopupStatus(topupId.longValue(), Status.FAILED.toString());
            throw new ResourceNotFoundException("Failed to update saldo");
        }

        existingTopup.setStatus(Status.SUCCESS);
        existingTopup.setTopupMethod(req.getTopupMethod());
        existingTopup.setUpdatedAt(Timestamp.valueOf(LocalDateTime.now()));
        topupCommandRepository.save(existingTopup);

        TopupResponse response = TopupResponse.from(existingTopup);

        log.info("✅ UpdateTopup completed: card={} topup_id={} new_amount={} new_balance={}",
                req.getCardNumber(), topupId, req.getTopupAmount(), newBalance);

        return ApiResponse.<TopupResponse>builder().status("success")
                .message("Topup berhasil diperbarui").data(response)
                .build();
    }

    @Override
    public ApiResponse<TopupResponseDeleteAt> trashed(Integer topupId) {
        log.info("🗑️ Trashing topup id={}", topupId);

        try {
            Topup topup = topupCommandRepository.trashed(topupId.longValue());
            return ApiResponse.<TopupResponseDeleteAt>builder()
                    .status("success")
                    .message("🗑️ Topup trashed successfully!")
                    .data(TopupResponseDeleteAt.from(topup))
                    .build();
        } catch (Exception e) {
            log.error("💥 Failed to trash topup id={}", topupId, e);
            throw new ResourceNotFoundException("Failed to trash topup", e);
        }
    }

    @Override
    public ApiResponse<TopupResponseDeleteAt> restore(Integer topupId) {
        log.info("♻️ Restoring topup id={}", topupId);

        try {
            Topup topup = topupCommandRepository.restore(topupId.longValue());
            return ApiResponse.<TopupResponseDeleteAt>builder()
                    .status("success")
                    .message("♻️ Topup restored successfully!")
                    .data(TopupResponseDeleteAt.from(topup))
                    .build();
        } catch (Exception e) {
            log.error("💥 Failed to restore topup id={}", topupId, e);
            throw new ResourceNotFoundException("Failed to restore topup", e);
        }
    }

    @Override
    public ApiResponse<Boolean> deletePermanent(Integer topupId) {
        log.info("🧨 Permanently deleting topup id={}", topupId);

        try {
            topupCommandRepository.deletePermanent(topupId.longValue());
            return ApiResponse.<Boolean>builder()
                    .status("success")
                    .message("🧨 Topup permanently deleted!")
                    .data(true)
                    .build();
        } catch (Exception e) {
            log.error("💥 Failed to permanently delete topup id={}", topupId, e);
            throw new ResourceNotFoundException("Failed to permanently delete topup", e);
        }
    }

    @Override
    public ApiResponse<Boolean> restoreAll() {
        log.info("🔄 Restoring ALL trashed topups");

        try {
            topupCommandRepository.restoreAllDeleted();
            return ApiResponse.<Boolean>builder()
                    .status("success")
                    .message("🔄 All topups restored successfully!")
                    .data(true)
                    .build();
        } catch (Exception e) {
            log.error("💥 Failed to restore all topups", e);
            throw new ResourceNotFoundException("Failed to restore all topups", e);
        }
    }

    @Override
    public ApiResponse<Boolean> deleteAll() {
        log.info("💣 Permanently deleting ALL trashed topups");

        try {
            topupCommandRepository.deleteAllDeleted();
            return ApiResponse.<Boolean>builder()
                    .status("success")
                    .message("💣 All topups permanently deleted!")
                    .data(true)
                    .build();
        } catch (Exception e) {
            log.error("💥 Failed to delete all topups", e);
            throw new ResourceNotFoundException("Failed to delete all topups", e);
        }
    }

    private <T> void validateRequest(T req) {
        Set<ConstraintViolation<T>> violations = validator.validate(req);
        if (!violations.isEmpty()) {
            StringBuilder sb = new StringBuilder();
            for (ConstraintViolation<T> violation : violations) {
                sb.append(violation.getPropertyPath()).append(": ").append(violation.getMessage()).append("; ");
            }
            log.error("Validation failed: {}", sb.toString());
            throw new ConstraintViolationException("Validation failed: " + sb, violations);
        }
    }
}
