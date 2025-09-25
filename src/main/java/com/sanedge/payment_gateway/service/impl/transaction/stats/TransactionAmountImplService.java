package com.sanedge.payment_gateway.service.impl.transaction.stats;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.sanedge.payment_gateway.domain.responses.api.ApiResponse;
import com.sanedge.payment_gateway.domain.responses.transaction.stats.amount.TransactionMonthAmountResponse;
import com.sanedge.payment_gateway.domain.responses.transaction.stats.amount.TransactionYearlyAmountResponse;
import com.sanedge.payment_gateway.exception.ResourceNotFoundException;
import com.sanedge.payment_gateway.models.transaction.TransactionMonthAmount;
import com.sanedge.payment_gateway.models.transaction.TransactionYearAmount;
import com.sanedge.payment_gateway.repository.transaction.stats.TransactionAmountRepository;
import com.sanedge.payment_gateway.service.transaction.stats.amount.TransactionAmountService;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class TransactionAmountImplService implements TransactionAmountService {
    private TransactionAmountRepository transactionAmountRepository;

    @Autowired
    public TransactionAmountImplService(TransactionAmountRepository transactionAmountRepository) {
        this.transactionAmountRepository = transactionAmountRepository;
    }

    @Override
    public ApiResponse<List<TransactionMonthAmountResponse>> findMonthlyAmounts(Integer year) {
        log.info("📊 Fetching monthly transaction amounts for year={}", year);

        validateYear(year);

        try {
            List<TransactionMonthAmount> amounts = transactionAmountRepository
                    .findMonthlyAmounts(year);

            log.info("✅ Retrieved {} monthly transaction amount records for year={}", amounts.size(), year);

            List<TransactionMonthAmountResponse> response = amounts.stream()
                    .map(TransactionMonthAmountResponse::from)
                    .toList();

            return ApiResponse.<List<TransactionMonthAmountResponse>>builder()
                    .status("success")
                    .message("Monthly transaction amounts retrieved successfully!")
                    .data(response)
                    .build();

        } catch (Exception e) {
            log.error("❌ Failed to fetch monthly transaction amounts for year={}", year, e);
            throw new ResourceNotFoundException("Failed to fetch monthly transaction amounts", e);
        }
    }

    @Override
    public ApiResponse<List<TransactionYearlyAmountResponse>> findYearlyAmounts(Integer year) {
        log.info("📊 Fetching yearly transaction amounts until year={}", year);

        validateYear(year);

        try {
            List<TransactionYearAmount> amounts = transactionAmountRepository.findYearlyAmounts(year);

            log.info("✅ Retrieved {} yearly transaction amount records until year={}", amounts.size(), year);

            List<TransactionYearlyAmountResponse> response = amounts.stream()
                    .map(TransactionYearlyAmountResponse::from)
                    .toList();

            return ApiResponse.<List<TransactionYearlyAmountResponse>>builder()
                    .status("success")
                    .message("Yearly transaction amounts retrieved successfully!")
                    .data(response)
                    .build();

        } catch (Exception e) {
            log.error("❌ Failed to fetch yearly transaction amounts until year={}", year, e);
            throw new ResourceNotFoundException("Failed to fetch yearly transaction amounts", e);
        }
    }

    private void validateYear(Integer year) {
        if (year == null || year < 1 || year > 9999) {
            log.error("❌ Invalid year: {}", year);
            throw new IllegalArgumentException("Invalid year");
        }
    }
}
