package com.sanedge.payment_gateway.service.impl.topup.stats;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.sanedge.payment_gateway.domain.responses.api.ApiResponse;
import com.sanedge.payment_gateway.domain.responses.topup.stats.amount.TopupMonthAmountResponse;
import com.sanedge.payment_gateway.domain.responses.topup.stats.amount.TopupYearlyAmountResponse;
import com.sanedge.payment_gateway.exception.ResourceNotFoundException;
import com.sanedge.payment_gateway.models.topup.TopupMonthAmount;
import com.sanedge.payment_gateway.models.topup.TopupYearAmount;
import com.sanedge.payment_gateway.repository.topup.stats.TopupAmountRepository;
import com.sanedge.payment_gateway.service.topup.stats.amount.TopupAmountService;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class TopupAmountImplService implements TopupAmountService {
    private TopupAmountRepository topupAmountRepository;

    @Autowired
    public TopupAmountImplService(TopupAmountRepository topupAmountRepository) {
        this.topupAmountRepository = topupAmountRepository;
    }

    @Override
    public ApiResponse<List<TopupMonthAmountResponse>> findMonthlyAmounts(Integer year) {
        log.info("📊 Fetching monthly topup amounts for year={}", year);

        validateYear(year);

        try {
            List<TopupMonthAmount> amounts = topupAmountRepository.findMonthlyTopupAmounts(year);

            log.info("✅ Retrieved {} monthly topup amount records for year={}", amounts.size(), year);

            List<TopupMonthAmountResponse> response = amounts.stream()
                    .map(TopupMonthAmountResponse::from)
                    .toList();

            return ApiResponse.<List<TopupMonthAmountResponse>>builder()
                    .status("success")
                    .message("Monthly topup amounts retrieved successfully!")
                    .data(response)
                    .build();

        } catch (Exception e) {
            log.error("❌ Failed to fetch monthly topup amounts for year={}", year, e);
            throw new ResourceNotFoundException("Failed to fetch monthly topup amounts", e);
        }
    }

    @Override
    public ApiResponse<List<TopupYearlyAmountResponse>> findYearlyAmounts(Integer year) {
        log.info("📊 Fetching yearly topup amounts until year={}", year);

        validateYear(year);

        try {
            List<TopupYearAmount> amounts = topupAmountRepository.findYearlyTopupAmounts(year);

            log.info("✅ Retrieved {} yearly topup amount records until year={}", amounts.size(), year);

            List<TopupYearlyAmountResponse> response = amounts.stream()
                    .map(TopupYearlyAmountResponse::from)
                    .toList();

            return ApiResponse.<List<TopupYearlyAmountResponse>>builder()
                    .status("success")
                    .message("Yearly topup amounts retrieved successfully!")
                    .data(response)
                    .build();

        } catch (Exception e) {
            log.error("❌ Failed to fetch yearly topup amounts until year={}", year, e);
            throw new ResourceNotFoundException("Failed to fetch yearly topup amounts", e);
        }
    }

    private void validateYear(Integer year) {
        if (year == null || year < 1 || year > 9999) {
            log.error("❌ Invalid year: {}", year);
            throw new IllegalArgumentException("Invalid year");
        }
    }
}
