package com.sanedge.payment_gateway.service.impl.card;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Validator;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.sanedge.payment_gateway.domain.requests.card.CreateCardRequest;
import com.sanedge.payment_gateway.domain.requests.card.UpdateCardRequest;
import com.sanedge.payment_gateway.domain.responses.api.ApiResponse;
import com.sanedge.payment_gateway.domain.responses.card.CardResponse;
import com.sanedge.payment_gateway.domain.responses.card.CardResponseDeleteAt;
import com.sanedge.payment_gateway.exception.ResourceNotFoundException;
import com.sanedge.payment_gateway.models.card.Card;
import com.sanedge.payment_gateway.repository.card.CardCommandRepository;
import com.sanedge.payment_gateway.repository.user.UserQueryRepository;
import com.sanedge.payment_gateway.service.card.CardCommandService;
import com.sanedge.payment_gateway.utils.CardNumberGenerator;

import java.sql.Date;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.Set;

@Slf4j
@Service
public class CardCommandImplService implements CardCommandService {
    private CardCommandRepository cardCommandRepository;
    private UserQueryRepository userQueryRepository;
    private Validator validator;

    @Autowired
    public CardCommandImplService(
            CardCommandRepository cardCommandRepository,
            UserQueryRepository userQueryRepository,
            Validator validator) {
        this.cardCommandRepository = cardCommandRepository;
        this.userQueryRepository = userQueryRepository;
        this.validator = validator;
    }

    @Override
    public ApiResponse<CardResponse> createCard(CreateCardRequest req) {
        validateRequest(req);

        log.info("🆕 Creating card for user_id={}", req.getUserId());

        userQueryRepository.findById(req.getUserId().longValue())
                .orElseThrow(() -> {
                    log.error("👤 Failed to find user with id {}", req.getUserId());
                    return new IllegalArgumentException("User not found");
                });

        Card card = new Card();

        try {
            String cardNumber = CardNumberGenerator.randomCardNumber();
            card.setCardNumber(cardNumber);
        } catch (Exception e) {
            log.error("❌ Failed to generate card number: {}", e.getMessage(), e);
            throw new ResourceNotFoundException("Failed to generate card number");
        }

        card.setUserId(req.getUserId());
        card.setCardType(req.getCardType());
        card.setExpireDate(Date.valueOf(req.getExpireDate()));
        card.setCvv(req.getCvv());
        card.setCardProvider(req.getCardProvider());
        card.setCreatedAt(Timestamp.valueOf(LocalDateTime.now()));
        card.setUpdatedAt(Timestamp.valueOf(LocalDateTime.now()));

        Card savedCard = cardCommandRepository.save(card);

        CardResponse response = CardResponse.from(savedCard);

        log.info("✅ Card created successfully with card_id={}", response.getId());

        return ApiResponse.<CardResponse>builder()
                .status("success")
                .message("✅ Card created successfully!")
                .data(response)
                .build();
    }

    @Override
    public ApiResponse<CardResponse> updateCard(UpdateCardRequest req) {
        validateRequest(req);

        if (req.getCardId() == null) {
            throw new ResourceNotFoundException("card_id is required");
        }

        log.info("🔄 Updating card id={} for user_id={}", req.getCardId(), req.getUserId());

        userQueryRepository.findById(req.getUserId().longValue())
                .orElseThrow(() -> {
                    log.error("👤 Failed to find user with id {}", req.getUserId());
                    return new IllegalArgumentException("User not found");
                });

        Card card = cardCommandRepository.findById(req.getCardId().longValue())
                .orElseThrow(() -> {
                    log.error("💳 Card with id {} not found", req.getCardId());
                    return new ResourceNotFoundException("Card not found");
                });

        card.setCardType(req.getCardType());
        card.setExpireDate(Date.valueOf(req.getExpireDate()));
        card.setCvv(req.getCvv());
        card.setCardProvider(req.getCardProvider());

        card.setUpdatedAt(Timestamp.valueOf(LocalDateTime.now()));

        Card updatedCard = cardCommandRepository.save(card);

        CardResponse response = CardResponse.from(updatedCard);

        log.info("✅ Card updated successfully with card_id={}", response.getId());

        return ApiResponse.<CardResponse>builder()
                .status("success")
                .message("✅ Card updated successfully!")
                .data(response)
                .build();
    }

    @Override
    public ApiResponse<CardResponseDeleteAt> trashCard(Integer id) {
        log.info("🗑️ Trashing card id={}", id);

        try {
            Card card = cardCommandRepository.trashed(id.longValue());
            return ApiResponse.<CardResponseDeleteAt>builder()
                    .status("sucess")
                    .message("🗑️ Card trashed successfully!")
                    .data(CardResponseDeleteAt.from(card))
                    .build();
        } catch (Exception e) {
            log.error("💥 Failed to trash card id={}", id, e);
            throw new ResourceNotFoundException("Failed to trash card", e);
        }
    }

    @Override
    public ApiResponse<CardResponseDeleteAt> restoreCard(Integer id) {
        log.info("♻️ Restoring card id={}", id);

        try {
            Card card = cardCommandRepository.restore(id.longValue());
            return ApiResponse.<CardResponseDeleteAt>builder()
                    .status("sucess")
                    .message("♻️ Card restored successfully!")
                    .data(CardResponseDeleteAt.from(card))
                    .build();
        } catch (Exception e) {
            log.error("💥 Failed to restore card id={}", id, e);
            throw new ResourceNotFoundException("Failed to restore card", e);
        }
    }

    @Override
    public ApiResponse<Boolean> deleteCard(Integer id) {
        log.info("🧨 Permanently deleting card id={}", id);

        try {
            cardCommandRepository.deletePermanent(id.longValue());
            return ApiResponse.<Boolean>builder()
                    .status("sucess")
                    .message("🧨 Card permanently deleted!")
                    .data(true)
                    .build();
        } catch (Exception e) {
            log.error("💥 Failed to permanently delete card id={}", id, e);
            throw new ResourceNotFoundException("Failed to permanently delete card", e);
        }
    }

    @Override
    public ApiResponse<Boolean> restoreAll() {
        log.info("🔄 Restoring ALL trashed cards");

        try {
            cardCommandRepository.restoreAllDeleted();
            return ApiResponse.<Boolean>builder()
                    .status("sucess")
                    .message("🔄 All cards restored successfully!")
                    .data(true)
                    .build();
        } catch (Exception e) {
            log.error("💥 Failed to restore all cards", e);
            throw new ResourceNotFoundException("Failed to restore all cards", e);
        }
    }

    @Override
    public ApiResponse<Boolean> deleteAll() {
        log.info("💣 Permanently deleting ALL trashed cards");

        try {
            cardCommandRepository.deleteAllDeleted();
            return ApiResponse.<Boolean>builder()
                    .status("sucess")
                    .message("💣 All cards permanently deleted!")
                    .data(true)
                    .build();
        } catch (Exception e) {
            log.error("💥 Failed to delete all cards", e);
            throw new ResourceNotFoundException("Failed to delete all cards", e);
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
