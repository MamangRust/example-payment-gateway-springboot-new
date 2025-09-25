package com.sanedge.payment_gateway.service.impl.card.stats;

import java.time.LocalDate;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.sanedge.payment_gateway.domain.responses.api.ApiResponse;
import com.sanedge.payment_gateway.domain.responses.card.stats.amount.CardResponseMonthAmount;
import com.sanedge.payment_gateway.domain.responses.card.stats.amount.CardResponseYearAmount;
import com.sanedge.payment_gateway.exception.ResourceNotFoundException;
import com.sanedge.payment_gateway.models.card.CardMonthAmount;
import com.sanedge.payment_gateway.models.card.CardYearAmount;
import com.sanedge.payment_gateway.repository.card.stats.CardTransactionAmountRepository;
import com.sanedge.payment_gateway.service.card.stats.transaction.CardTransactionAmountService;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class CardTransactionAmountImplService implements CardTransactionAmountService {
    private CardTransactionAmountRepository cardTransactionAmountRepository;

    @Autowired
    public CardTransactionAmountImplService(CardTransactionAmountRepository cardTransactionAmountRepository) {
        this.cardTransactionAmountRepository = cardTransactionAmountRepository;
    }

    @Override
    public ApiResponse<List<CardResponseMonthAmount>> findMonthAmount(Integer year) {
        log.info("📊 Fetching monthly transaction stats for year={}", year);

        validateYear(year);

        try {
            LocalDate yearDate = LocalDate.of(year, 1, 1);

            List<CardMonthAmount> transactions = cardTransactionAmountRepository.getMonthlyTransactionAmount(yearDate);

            List<CardResponseMonthAmount> response = transactions.stream()
                    .map(CardResponseMonthAmount::from)
                    .toList();

            log.info("✅ Retrieved {} monthly transaction records for year={}", response.size(), year);

            return ApiResponse.<List<CardResponseMonthAmount>>builder()
                    .status("success")
                    .message("✅ Monthly transaction stats retrieved successfully!")
                    .data(response)
                    .build();

        } catch (Exception e) {
            log.error("❌ Failed to fetch monthly transaction for year={}", year, e);
            throw new ResourceNotFoundException("Failed to fetch monthly transaction stats", e);
        }
    }

    @Override
    public ApiResponse<List<CardResponseYearAmount>> findYearAmount(Integer year) {
        log.info("📊 Fetching yearly transaction stats for year={}", year);

        validateYear(year);

        try {
            List<CardYearAmount> result = cardTransactionAmountRepository.getYearlyTransactionAmount(year);

            List<CardResponseYearAmount> response = result.stream()
                    .map(CardResponseYearAmount::from)
                    .toList();

            log.info("✅ Yearly transaction for year={} retrieved successfully", year);

            return ApiResponse.<List<CardResponseYearAmount>>builder()
                    .status("success")
                    .message("✅ Yearly transaction stats retrieved successfully!")
                    .data(response)
                    .build();

        } catch (Exception e) {
            log.error("❌ Failed to fetch yearly transaction for year={}", year, e);
            throw new ResourceNotFoundException("Failed to fetch yearly transaction stats", e);
        }
    }

    private void validateYear(Integer year) {
        if (year == null || year < 1 || year > 9999) {
            log.error("❌ Invalid year: {}", year);
            throw new IllegalArgumentException("Invalid year");
        }
    }

}
