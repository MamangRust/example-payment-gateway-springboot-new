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
import com.sanedge.payment_gateway.repository.card.stats.CardTopupAmountRepository;
import com.sanedge.payment_gateway.service.card.stats.topup.CardTopupAmountService;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class CardTopupAmountImplService implements CardTopupAmountService {
    private CardTopupAmountRepository cardTopupAmountRepository;

    @Autowired
    public CardTopupAmountImplService(
            CardTopupAmountRepository cardTopupAmountRepository) {
        this.cardTopupAmountRepository = cardTopupAmountRepository;
    }

    @Override
    public ApiResponse<List<CardResponseMonthAmount>> findMonthAmount(Integer year) {
        log.info("📊 Fetching monthly top-up stats for year={}", year);

        validateYear(year);

        try {
            LocalDate yearDate = LocalDate.of(year, 1, 1);

            List<CardMonthAmount> balances = cardTopupAmountRepository.getMonthlyTopupAmount(yearDate);

            log.info("✅ Retrieved {} monthly top-up records for year={}", balances.size(), year);

            List<CardResponseMonthAmount> response = balances.stream()
                    .map(CardResponseMonthAmount::from)
                    .toList();

            return ApiResponse.<List<CardResponseMonthAmount>>builder()
                    .status("success")
                    .message("✅ Monthly top-up stats retrieved successfully!")
                    .data(response)
                    .build();

        } catch (Exception e) {
            log.error("❌ Failed to fetch monthly top-up for year={}", year, e);
            throw new ResourceNotFoundException("Failed to fetch monthly top-up stats", e);
        }
    }

    @Override
    public ApiResponse<List<CardResponseYearAmount>> findYearAmount(Integer year) {
        log.info("📊 Fetching yearly top-up stats for year={}", year);

        validateYear(year);

        try {
            List<CardYearAmount> result = cardTopupAmountRepository.getYearlyTopupAmount(year);

            List<CardResponseYearAmount> response = result.stream()
                    .map(CardResponseYearAmount::from)
                    .toList();

            log.info("✅ Yearly top-up for year={} retrieved successfully", year);

            return ApiResponse.<List<CardResponseYearAmount>>builder()
                    .status("success")
                    .message("✅ Yearly top-up stats retrieved successfully!")
                    .data(response)
                    .build();

        } catch (Exception e) {
            log.error("❌ Failed to fetch yearly top-up for year={}", year, e);
            throw new ResourceNotFoundException("Failed to fetch yearly top-up stats", e);
        }
    }

    private void validateYear(Integer year) {
        if (year == null || year < 1 || year > 9999) {
            log.error("❌ Invalid year: {}", year);
            throw new IllegalArgumentException("Invalid year");
        }
    }

}
