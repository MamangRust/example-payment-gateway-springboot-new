package com.sanedge.payment_gateway.service.impl.transaction.stats;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.sanedge.payment_gateway.domain.responses.api.ApiResponse;
import com.sanedge.payment_gateway.domain.responses.transaction.stats.method.TransactionMonthMethodResponse;
import com.sanedge.payment_gateway.domain.responses.transaction.stats.method.TransactionYearMethodResponse;
import com.sanedge.payment_gateway.exception.ResourceNotFoundException;
import com.sanedge.payment_gateway.models.transaction.TransactionMonthMethod;
import com.sanedge.payment_gateway.models.transaction.TransactionYearMethod;
import com.sanedge.payment_gateway.repository.transaction.stats.TransactionMethodRepository;
import com.sanedge.payment_gateway.service.transaction.stats.method.TransactionMethodService;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class TransactionMethodImplService implements TransactionMethodService {
    private TransactionMethodRepository transactionMethodRepository;

    @Autowired
    public TransactionMethodImplService(TransactionMethodRepository transactionMethodRepository) {
        this.transactionMethodRepository = transactionMethodRepository;
    }

    @Override
    public ApiResponse<List<TransactionMonthMethodResponse>> findMonthlyMethod(Integer year) {
        log.info("📊 Fetching monthly transaction methods for year={}", year);

        if (year < 1 || year > 9999) {
            log.error("❌ Invalid year provided: {}", year);
            throw new IllegalArgumentException("Invalid year");
        }

        try {
            List<TransactionMonthMethod> methods = transactionMethodRepository
                    .findMonthlyPaymentMethods(year);

            log.info("✅ Retrieved {} monthly transaction method records for year={}", methods.size(), year);

            List<TransactionMonthMethodResponse> response = methods.stream()
                    .map(TransactionMonthMethodResponse::from)
                    .toList();

            return ApiResponse.<List<TransactionMonthMethodResponse>>builder()
                    .status("success")
                    .message("Monthly transaction methods retrieved successfully!")
                    .data(response)
                    .build();

        } catch (Exception e) {
            log.error("❌ Failed to fetch monthly transaction methods for year={}", year, e);
            throw new ResourceNotFoundException("Failed to fetch monthly transaction methods", e);
        }
    }

    @Override
    public ApiResponse<List<TransactionYearMethodResponse>> findYearlyMethod(Integer year) {
        log.info("📊 Fetching yearly transaction methods until year={}", year);

        if (year < 1 || year > 9999) {
            log.error("❌ Invalid year provided: {}", year);
            throw new IllegalArgumentException("Invalid year");
        }

        try {
            List<TransactionYearMethod> methods = transactionMethodRepository
                    .findYearlyPaymentMethods(year);

            log.info("✅ Retrieved {} yearly transaction method records until year={}", methods.size(), year);

            List<TransactionYearMethodResponse> response = methods.stream()
                    .map(TransactionYearMethodResponse::from)
                    .toList();

            return ApiResponse.<List<TransactionYearMethodResponse>>builder()
                    .status("success")
                    .message("Yearly transaction methods retrieved successfully!")
                    .data(response)
                    .build();

        } catch (Exception e) {
            log.error("❌ Failed to fetch yearly transaction methods until year={}", year, e);
            throw new ResourceNotFoundException("Failed to fetch yearly transaction methods", e);
        }
    }
}
