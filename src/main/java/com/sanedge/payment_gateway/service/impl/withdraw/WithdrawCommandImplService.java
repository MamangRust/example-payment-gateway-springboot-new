package com.sanedge.payment_gateway.service.impl.withdraw;

import java.sql.Timestamp;
import java.util.Set;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.sanedge.payment_gateway.domain.requests.withdraws.CreateWithdrawRequest;
import com.sanedge.payment_gateway.domain.requests.withdraws.UpdateWithdrawRequest;
import com.sanedge.payment_gateway.domain.responses.api.ApiResponse;
import com.sanedge.payment_gateway.domain.responses.withdraw.WithdrawResponse;
import com.sanedge.payment_gateway.domain.responses.withdraw.WithdrawResponseDeleteAt;
import com.sanedge.payment_gateway.enums.Status;
import com.sanedge.payment_gateway.exception.ResourceNotFoundException;
import com.sanedge.payment_gateway.models.withdraw.Withdraw;
import com.sanedge.payment_gateway.repository.card.CardQueryRepository;
import com.sanedge.payment_gateway.repository.saldo.SaldoCommandRepository;
import com.sanedge.payment_gateway.repository.saldo.SaldoQueryRepository;
import com.sanedge.payment_gateway.repository.withdraw.WithdrawCommandRepository;
import com.sanedge.payment_gateway.repository.withdraw.WithdrawQueryRepository;
import com.sanedge.payment_gateway.service.withdraw.WithdrawCommandService;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Validator;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class WithdrawCommandImplService implements WithdrawCommandService {
    private WithdrawQueryRepository withdrawQueryRepository;
    private WithdrawCommandRepository withdrawCommandRepository;
    private CardQueryRepository cardQueryRepository;
    private SaldoQueryRepository saldoQueryRepository;
    private SaldoCommandRepository saldoCommandRepository;
    private Validator validator;

    @Autowired
    public WithdrawCommandImplService(WithdrawQueryRepository withdrawQueryRepository,
            WithdrawCommandRepository withdrawCommandRepository,
            CardQueryRepository cardQueryRepository, SaldoQueryRepository saldoQueryRepository,
            SaldoCommandRepository saldoCommandRepository,
            Validator validator

    ) {
        this.withdrawQueryRepository = withdrawQueryRepository;
        this.withdrawCommandRepository = withdrawCommandRepository;
        this.cardQueryRepository = cardQueryRepository;
        this.saldoQueryRepository = saldoQueryRepository;
        this.saldoCommandRepository = saldoCommandRepository;
        this.validator = validator;
    }

    @Override
    public ApiResponse<WithdrawResponse> create(CreateWithdrawRequest req) {
        log.info("💸 Creating new withdraw: {}", req);

        validateRequest(req);

        try {
            if (req.getWithdrawAmount() == null || req.getWithdrawAmount() <= 0) {
                log.error("❌ Validation failed: withdraw_amount must be > 0");
                throw new IllegalArgumentException("withdraw_amount must be > 0");
            }

            cardQueryRepository.findCardByCardNumber(req.getCardNumber())
                    .orElseThrow(() -> {
                        log.error("❌ Failed to find card {}", req.getCardNumber());
                        return new ResourceNotFoundException("Card not found");
                    });

            var saldo = saldoQueryRepository.findByCardNumber(req.getCardNumber())
                    .orElseThrow(() -> {
                        log.error("❌ Failed to find saldo for card {}", req.getCardNumber());
                        return new ResourceNotFoundException("Saldo not found");
                    });

            if (saldo.getTotalBalance() < req.getWithdrawAmount()) {
                log.error("❌ Insufficient balance, requested: {}, available: {}",
                        req.getWithdrawAmount(), saldo.getTotalBalance());
                throw new IllegalStateException("Insufficient balance");
            }

            int newTotalBalance = saldo.getTotalBalance() - req.getWithdrawAmount();

            saldo.setTotalBalance(newTotalBalance);
            saldo.setWithdrawAmount(req.getWithdrawAmount());
            saldo.setWithdrawTime(Timestamp.valueOf(req.getWithdrawTime()));
            saldoCommandRepository.updateWithdrawByCardNumber(saldo.getCardNumber(), req.getWithdrawAmount());

            Withdraw created;
            try {
                UUID withdrawNo = UUID.randomUUID();

                Withdraw withdrawEntity = new Withdraw();

                withdrawEntity.setCardNumber(req.getCardNumber());
                withdrawEntity.setWithdrawNo(withdrawNo);
                withdrawEntity.setStatus(Status.PENDING);
                withdrawEntity.setWithdrawTime(Timestamp.valueOf(req.getWithdrawTime()));
                withdrawEntity.setWithdrawAmount(req.getWithdrawAmount());

                created = withdrawCommandRepository.save(withdrawEntity);
                log.info("✅ Created withdraw record id={}", created.getWithdrawId());
            } catch (Exception e) {
                log.error("💥 Failed to create withdraw record, rolling back saldo", e);

                saldo.setTotalBalance(saldo.getTotalBalance() + req.getWithdrawAmount());
                saldoCommandRepository.updateWithdrawByCardNumber(saldo.getCardNumber(), saldo.getWithdrawAmount());

                throw new ResourceNotFoundException("Failed to create withdraw record", e);
            }

            try {
                withdrawCommandRepository.updateStatus(created.getWithdrawId(), Status.SUCCESS.toString());
            } catch (Exception e) {
                log.error("💥 Failed to update withdraw status, setting failed status", e);
                try {
                    withdrawCommandRepository.updateStatus(created.getWithdrawId(), Status.FAILED.toString());
                } catch (Exception e2) {
                    log.error("💥 Failed to set failed status", e2);
                }
                throw new ResourceNotFoundException("Failed to update withdraw status", e);
            }

            log.info("🎉 Success withdraw id={}", created.getWithdrawId());
            return ApiResponse.<WithdrawResponse>builder()
                    .status("success")
                    .message("Created withdraw successfully")
                    .data(WithdrawResponse.from(created))
                    .build();

        } catch (Exception e) {
            log.error("💥 Error creating withdraw", e);
            throw e;
        }
    }

    @Override
    public ApiResponse<WithdrawResponse> update(UpdateWithdrawRequest req) {
        log.info("✏️ Updating withdraw: {}", req);

        validateRequest(req);

        try {
            if (req.getWithdrawId() == null) {
                log.error("❌ withdraw_id is required");
                throw new IllegalArgumentException("withdraw_id is required");
            }
            if (req.getWithdrawAmount() == null || req.getWithdrawAmount() <= 0) {
                log.error("❌ withdraw_amount must be > 0");
                throw new IllegalArgumentException("withdraw_amount must be > 0");
            }

            cardQueryRepository.findCardByCardNumber(req.getCardNumber())
                    .orElseThrow(() -> {
                        log.error("❌ Card not found {}", req.getCardNumber());
                        return new ResourceNotFoundException("Card not found");
                    });

            Withdraw withdraw = withdrawQueryRepository.findById(req.getWithdrawId().longValue())
                    .orElseThrow(() -> {
                        log.error("❌ Withdraw not found {}", req.getWithdrawId());
                        return new ResourceNotFoundException("Withdraw not found");
                    });

            var saldo = saldoQueryRepository.findByCardNumber(req.getCardNumber())
                    .orElseThrow(() -> {
                        log.error("❌ Saldo not found for card {}", req.getCardNumber());
                        return new ResourceNotFoundException("Saldo not found");
                    });

            if (saldo.getTotalBalance() < req.getWithdrawAmount()) {
                log.error("❌ Insufficient balance. requested={}, available={}",
                        req.getWithdrawAmount(), saldo.getTotalBalance());
                throw new IllegalStateException("Insufficient balance");
            }

            int newTotalBalance = saldo.getTotalBalance() - req.getWithdrawAmount();

            saldo.setTotalBalance(newTotalBalance);
            saldo.setWithdrawAmount(req.getWithdrawAmount());
            saldo.setWithdrawTime(Timestamp.valueOf(req.getWithdrawTime()));
            try {
                saldoCommandRepository.updateWithdrawByCardNumber(saldo.getCardNumber(), saldo.getTotalBalance());
            } catch (Exception e) {
                log.error("💥 Failed to update saldo", e);
                try {
                    withdrawCommandRepository.updateStatus(req.getWithdrawId().longValue(), Status.FAILED.toString());
                } catch (Exception e2) {
                    log.error("💥 Failed to update withdraw status to failed", e2);
                }
                throw new ResourceNotFoundException("Failed to update saldo", e);
            }

            Withdraw updatedWithdraw;
            try {
                withdraw.setCardNumber(req.getCardNumber());
                withdraw.setWithdrawAmount(req.getWithdrawAmount());
                withdraw.setWithdrawTime(Timestamp.valueOf(req.getWithdrawTime()));

                updatedWithdraw = withdrawCommandRepository.save(withdraw);
            } catch (Exception e) {
                log.error("💥 Failed to update withdraw record, rolling back saldo", e);

                saldo.setTotalBalance(saldo.getTotalBalance() + req.getWithdrawAmount());
                try {
                    saldoCommandRepository.updateWithdrawByCardNumber(saldo.getCardNumber(), saldo.getTotalBalance());
                } catch (Exception rollbackErr) {
                    log.error("💥 Rollback saldo failed", rollbackErr);
                }

                try {
                    withdrawCommandRepository.updateStatus(req.getWithdrawId().longValue(), Status.FAILED.toString());
                } catch (Exception e2) {
                    log.error("💥 Failed to update withdraw status to failed", e2);
                }

                throw new ResourceNotFoundException("Failed to update withdraw record", e);
            }

            try {
                withdrawCommandRepository.updateStatus(updatedWithdraw.getWithdrawId(), "success");
            } catch (Exception e) {
                log.error("💥 Failed to update withdraw status to success", e);
                try {
                    withdrawCommandRepository.updateStatus(updatedWithdraw.getWithdrawId(), "failed");
                } catch (Exception e2) {
                    log.error("💥 Failed to set withdraw status to failed", e2);
                }
                throw new ResourceNotFoundException("Failed to update withdraw status", e);
            }

            log.info("✅ Successfully updated withdraw id={}", updatedWithdraw.getWithdrawId());
            return ApiResponse.<WithdrawResponse>builder()
                    .status("success")
                    .message("Updated withdraw successfully")
                    .data(WithdrawResponse.from(updatedWithdraw))
                    .build();

        } catch (Exception e) {
            log.error("💥 Error updating withdraw", e);
            throw e;
        }
    }

    @Override
    public ApiResponse<WithdrawResponseDeleteAt> trashed(Integer withdrawId) {
        log.info("🗑️ Trashing withdraw id={}", withdrawId);

        try {
            Withdraw withdraw = withdrawCommandRepository.trashed(withdrawId.longValue());
            return ApiResponse.<WithdrawResponseDeleteAt>builder()
                    .status("success")
                    .message("🗑️ Withdraw trashed successfully!")
                    .data(WithdrawResponseDeleteAt.from(withdraw))
                    .build();
        } catch (Exception e) {
            log.error("💥 Failed to trash withdraw id={}", withdrawId, e);
            throw new ResourceNotFoundException("Failed to trash withdraw", e);
        }
    }

    @Override
    public ApiResponse<WithdrawResponseDeleteAt> restore(Integer withdrawId) {
        log.info("♻️ Restoring withdraw id={}", withdrawId);

        try {
            Withdraw withdraw = withdrawCommandRepository.restore(withdrawId.longValue());
            return ApiResponse.<WithdrawResponseDeleteAt>builder()
                    .status("success")
                    .message("♻️ Withdraw restored successfully!")
                    .data(WithdrawResponseDeleteAt.from(withdraw))
                    .build();
        } catch (Exception e) {
            log.error("💥 Failed to restore withdraw id={}", withdrawId, e);
            throw new ResourceNotFoundException("Failed to restore withdraw", e);
        }
    }

    @Override
    public ApiResponse<Boolean> deletePermanent(Integer withdrawId) {
        log.info("🧨 Permanently deleting withdraw id={}", withdrawId);

        try {
            withdrawCommandRepository.deletePermanent(withdrawId.longValue());
            return ApiResponse.<Boolean>builder()
                    .status("success")
                    .message("🧨 Withdraw permanently deleted!")
                    .data(true)
                    .build();
        } catch (Exception e) {
            log.error("💥 Failed to permanently delete withdraw id={}", withdrawId, e);
            throw new ResourceNotFoundException("Failed to permanently delete withdraw", e);
        }
    }

    @Override
    public ApiResponse<Boolean> restoreAll() {
        log.info("🔄 Restoring ALL trashed withdraws");

        try {
            withdrawCommandRepository.restoreAllDeleted();
            return ApiResponse.<Boolean>builder()
                    .status("success")
                    .message("🔄 All withdraws restored successfully!")
                    .data(true)
                    .build();
        } catch (Exception e) {
            log.error("💥 Failed to restore all withdraws", e);
            throw new ResourceNotFoundException("Failed to restore all withdraws", e);
        }
    }

    @Override
    public ApiResponse<Boolean> deleteAll() {
        log.info("💣 Permanently deleting ALL trashed withdraws");

        try {
            withdrawCommandRepository.deleteAllDeleted();
            return ApiResponse.<Boolean>builder()
                    .status("success")
                    .message("💣 All withdraws permanently deleted!")
                    .data(true)
                    .build();
        } catch (Exception e) {
            log.error("💥 Failed to delete all withdraws", e);
            throw new ResourceNotFoundException("Failed to delete all withdraws", e);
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
