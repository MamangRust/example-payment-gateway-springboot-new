package com.sanedge.payment_gateway.service.impl.withdraw.stats;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.sanedge.payment_gateway.domain.responses.api.ApiResponse;
import com.sanedge.payment_gateway.domain.responses.withdraw.stats.amount.WithdrawMonthlyAmountResponse;
import com.sanedge.payment_gateway.domain.responses.withdraw.stats.amount.WithdrawYearlyAmountResponse;
import com.sanedge.payment_gateway.exception.ResourceNotFoundException;
import com.sanedge.payment_gateway.models.withdraw.WithdrawMonthlyAmount;
import com.sanedge.payment_gateway.models.withdraw.WithdrawYearlyAmount;
import com.sanedge.payment_gateway.repository.withdraw.stats.WithdrawAmountRepository;
import com.sanedge.payment_gateway.service.withdraw.stats.amount.WithdrawAmountService;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class WithdrawAmountImplService implements WithdrawAmountService {
    private WithdrawAmountRepository withdrawAmountRepository;

    @Autowired
    public WithdrawAmountImplService(WithdrawAmountRepository withdrawAmountRepository) {
        this.withdrawAmountRepository = withdrawAmountRepository;
    }

    @Override
    public ApiResponse<List<WithdrawMonthlyAmountResponse>> findMonthlyWithdraws(Integer year) {
        log.info("📊 Fetching monthly withdraw amounts for year={}", year);

        validateYear(year);

        try {

            List<WithdrawMonthlyAmount> amounts = withdrawAmountRepository.findMonthlyWithdraws(year);

            log.info("✅ Retrieved {} monthly withdraw amount records for year={}", amounts.size(), year);

            List<WithdrawMonthlyAmountResponse> response = amounts.stream()
                    .map(WithdrawMonthlyAmountResponse::from)
                    .toList();

            return ApiResponse.<List<WithdrawMonthlyAmountResponse>>builder()
                    .status("success")
                    .message("Monthly withdraw amounts retrieved successfully!")
                    .data(response)
                    .build();

        } catch (Exception e) {
            log.error("❌ Failed to fetch monthly withdraw amounts for year={}", year, e);
            throw new ResourceNotFoundException("Failed to fetch monthly withdraw amounts", e);
        }
    }

    @Override
    public ApiResponse<List<WithdrawYearlyAmountResponse>> findYearlyWithdraws(Integer year) {
        log.info("📊 Fetching yearly withdraw amounts until year={}", year);

        validateYear(year);

        try {
            List<WithdrawYearlyAmount> amounts = withdrawAmountRepository.findYearlyWithdraws(year);

            log.info("✅ Retrieved {} yearly withdraw amount records until year={}", amounts.size(), year);

            List<WithdrawYearlyAmountResponse> response = amounts.stream()
                    .map(WithdrawYearlyAmountResponse::from)
                    .toList();

            return ApiResponse.<List<WithdrawYearlyAmountResponse>>builder()
                    .status("success")
                    .message("Yearly withdraw amounts retrieved successfully!")
                    .data(response)
                    .build();

        } catch (Exception e) {
            log.error("❌ Failed to fetch yearly withdraw amounts until year={}", year, e);
            throw new ResourceNotFoundException("Failed to fetch yearly withdraw amounts", e);
        }
    }

    private void validateYear(Integer year) {
        if (year == null || year < 1 || year > 9999) {
            log.error("❌ Invalid year: {}", year);
            throw new IllegalArgumentException("Invalid year");
        }
    }
}
