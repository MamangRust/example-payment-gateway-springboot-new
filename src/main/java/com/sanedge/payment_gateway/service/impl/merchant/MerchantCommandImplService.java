package com.sanedge.payment_gateway.service.impl.merchant;

import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.sanedge.payment_gateway.domain.requests.merchant.CreateMerchantRequest;
import com.sanedge.payment_gateway.domain.requests.merchant.UpdateMerchantRequest;
import com.sanedge.payment_gateway.domain.responses.api.ApiResponse;
import com.sanedge.payment_gateway.domain.responses.merchant.MerchantResponse;
import com.sanedge.payment_gateway.domain.responses.merchant.MerchantResponseDeleteAt;
import com.sanedge.payment_gateway.enums.Status;
import com.sanedge.payment_gateway.exception.ResourceNotFoundException;
import com.sanedge.payment_gateway.models.merchants.Merchant;
import com.sanedge.payment_gateway.repository.merchants.MerchantCommandRepository;
import com.sanedge.payment_gateway.repository.merchants.MerchantQueryRepository;
import com.sanedge.payment_gateway.repository.user.UserQueryRepository;
import com.sanedge.payment_gateway.service.merchant.MerchantCommandService;
import com.sanedge.payment_gateway.utils.ApiKeyGenerator;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class MerchantCommandImplService implements MerchantCommandService {
    private UserQueryRepository userQueryRepository;
    private MerchantQueryRepository merchantQueryRepository;
    private MerchantCommandRepository merchantCommandRepository;

    @Autowired
    public MerchantCommandImplService(
            UserQueryRepository userQueryRepository,
            MerchantQueryRepository merchantQueryRepository,
            MerchantCommandRepository merchantCommandRepository) {
        this.userQueryRepository = userQueryRepository;
        this.merchantQueryRepository = merchantQueryRepository;
        this.merchantCommandRepository = merchantCommandRepository;
    }

    @Override
    public ApiResponse<MerchantResponse> createMerchant(CreateMerchantRequest req) {
        log.info("🏪 Creating merchant | Name: {}, UserId: {}", req.getName(), req.getUserId());

        userQueryRepository.findByUserId(req.getUserId())
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id " + req.getUserId()));

        boolean merchantExists = merchantQueryRepository.existsByName(req.getName());
        if (merchantExists) {
            log.error("❌ Merchant name already taken | Name: {}", req.getName());
            throw new IllegalArgumentException("Merchant name already taken");
        }

        String apiKey = ApiKeyGenerator.generateApiKey();

        UUID merchantNo = UUID.randomUUID();

        Merchant merchant = new Merchant();
        merchant.setName(req.getName());
        merchant.setMerchantNo(merchantNo);
        merchant.setUserId(req.getUserId());
        merchant.setApiKey(apiKey);
        merchant.setStatus(Status.PENDING);
        merchant.setCreatedAt(Timestamp.valueOf(LocalDateTime.now()));

        Merchant savedMerchant = merchantCommandRepository.save(merchant);

        log.info("✅ Merchant created successfully | Id: {}, ApiKey: {}", savedMerchant.getMerchantId(), apiKey);

        return ApiResponse.<MerchantResponse>builder()
                .status("success")
                .message("🏪 Merchant created successfully!")
                .data(MerchantResponse.from(savedMerchant))
                .build();
    }

    @Override
    public ApiResponse<MerchantResponse> updateMerchant(UpdateMerchantRequest req) {
        log.info("🛠️ Updating merchant | Id: {}", req.getMerchantId());

        Merchant merchant = merchantQueryRepository.findById(req.getMerchantId().longValue())
                .orElseThrow(() -> new ResourceNotFoundException("Merchant not found with id " + req.getMerchantId()));

        merchant.setName(req.getName());
        merchant.setStatus(Status.valueOf(req.getStatus().toUpperCase()));
        merchant.setUpdatedAt(Timestamp.valueOf(LocalDateTime.now()));

        if (req.getUserId() != null) {
            userQueryRepository.findByUserId(req.getUserId())
                    .orElseThrow(() -> new ResourceNotFoundException("User not found with id " + req.getUserId()));
            merchant.setUserId(req.getUserId());
        }

        Merchant updatedMerchant = merchantCommandRepository.save(merchant);

        log.info("✅ Merchant updated successfully | Id: {}", updatedMerchant.getMerchantId());

        return ApiResponse.<MerchantResponse>builder()
                .status("success")
                .message("🛠️ Merchant updated successfully!")
                .data(MerchantResponse.from(updatedMerchant))
                .build();
    }

    @Override
    public ApiResponse<MerchantResponseDeleteAt> trashMerchant(Integer id) {
        log.info("🗑️ Trashing merchant id={}", id);

        try {
            Merchant merchant = merchantCommandRepository.trashed(id.longValue());
            return ApiResponse.<MerchantResponseDeleteAt>builder()
                    .status("success")
                    .message("🗑️ Merchant trashed successfully!")
                    .data(MerchantResponseDeleteAt.from(merchant))
                    .build();
        } catch (Exception e) {
            log.error("💥 Failed to trash merchant id={}", id, e);
            throw new ResourceNotFoundException("Failed to trash merchant", e);
        }
    }

    @Override
    public ApiResponse<MerchantResponseDeleteAt> restoreMerchant(Integer id) {
        log.info("♻️ Restoring merchant id={}", id);

        try {
            Merchant merchant = merchantCommandRepository.restore(id.longValue());
            return ApiResponse.<MerchantResponseDeleteAt>builder()
                    .status("success")
                    .message("♻️ Merchant restored successfully!")
                    .data(MerchantResponseDeleteAt.from(merchant))
                    .build();
        } catch (Exception e) {
            log.error("💥 Failed to restore merchant id={}", id, e);
            throw new ResourceNotFoundException("Failed to restore merchant", e);
        }
    }

    @Override
    public ApiResponse<Boolean> deleteMerchant(Integer id) {
        log.info("🧨 Permanently deleting merchant id={}", id);

        try {
            merchantCommandRepository.deletePermanent(id.longValue());
            return ApiResponse.<Boolean>builder()
                    .status("success")
                    .message("🧨 Merchant permanently deleted!")
                    .data(true)
                    .build();
        } catch (Exception e) {
            log.error("💥 Failed to permanently delete merchant id={}", id, e);
            throw new ResourceNotFoundException("Failed to permanently delete merchant", e);
        }
    }

    @Override
    public ApiResponse<Boolean> restoreAll() {
        log.info("🔄 Restoring ALL trashed merchants");

        try {
            merchantCommandRepository.restoreAllDeleted();
            return ApiResponse.<Boolean>builder()
                    .status("success")
                    .message("🔄 All merchants restored successfully!")
                    .data(true)
                    .build();
        } catch (Exception e) {
            log.error("💥 Failed to restore all merchants", e);
            throw new ResourceNotFoundException("Failed to restore all merchants", e);
        }
    }

    @Override
    public ApiResponse<Boolean> deleteAll() {
        log.info("💣 Permanently deleting ALL trashed merchants");

        try {
            merchantCommandRepository.deleteAllDeleted();
            return ApiResponse.<Boolean>builder()
                    .status("success")
                    .message("💣 All merchants permanently deleted!")
                    .data(true)
                    .build();
        } catch (Exception e) {
            log.error("💥 Failed to delete all merchants", e);
            throw new ResourceNotFoundException("Failed to delete all merchants", e);
        }
    }

}
