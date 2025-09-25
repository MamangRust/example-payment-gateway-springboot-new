package com.sanedge.payment_gateway.service.impl.card.stats;

import java.time.LocalDate;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.sanedge.payment_gateway.domain.responses.api.ApiResponse;
import com.sanedge.payment_gateway.domain.responses.card.stats.balance.CardResponseMonthBalance;
import com.sanedge.payment_gateway.domain.responses.card.stats.balance.CardResponseYearBalance;
import com.sanedge.payment_gateway.exception.ResourceNotFoundException;
import com.sanedge.payment_gateway.models.card.CardMonthBalance;
import com.sanedge.payment_gateway.models.card.CardYearBalance;
import com.sanedge.payment_gateway.repository.card.stats.CardBalanceRepository;
import com.sanedge.payment_gateway.service.card.stats.balance.CardBalanceService;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class CardBalanceImplService implements CardBalanceService {
    private CardBalanceRepository cardBalanceRepository;

    @Autowired
    public CardBalanceImplService(CardBalanceRepository cardBalanceRepository) {
        this.cardBalanceRepository = cardBalanceRepository;
    }

    @Override
    public ApiResponse<List<CardResponseMonthBalance>> findMonthBalance(Integer year) {
        log.info("📊 Fetching monthly balance stats for year={}", year);

        validateYear(year);

        try {
            LocalDate yearDate = LocalDate.of(year, 1, 1);

            List<CardMonthBalance> balances = cardBalanceRepository.getMonthlyBalances(yearDate);

            log.info("✅ Retrieved {} monthly balance records for year={}", balances.size(), year);

            List<CardResponseMonthBalance> response = balances.stream()
                    .map(CardResponseMonthBalance::from)
                    .toList();

            return ApiResponse.<List<CardResponseMonthBalance>>builder()
                    .status("success")
                    .message("✅ Monthly balance stats retrieved successfully!")
                    .data(response)
                    .build();

        } catch (Exception e) {
            log.error("❌ Failed to fetch monthly balance for year={}", year, e);
            throw new ResourceNotFoundException("Failed to fetch monthly balance stats", e);
        }
    }

    @Override
    public ApiResponse<List<CardResponseYearBalance>> findYearBalance(Integer year) {
        log.info("📊 Fetching yearly balance stats until year={}", year);

        validateYear(year);

        try {
            List<CardYearBalance> result = cardBalanceRepository.getYearlyBalances(year);

            log.info("✅ Retrieved {} yearly balance records until year={}", result.size(), year);

            List<CardResponseYearBalance> response = result.stream()
                    .map(CardResponseYearBalance::from)
                    .toList();

            return ApiResponse.<List<CardResponseYearBalance>>builder()
                    .status("success")
                    .message("✅ Yearly balance stats retrieved successfully!")
                    .data(response)
                    .build();
        } catch (Exception e) {
            log.error("❌ Failed to fetch yearly balance until year={}", year, e);
            throw new ResourceNotFoundException("Failed to fetch yearly balance stats", e);
        }
    }

    private void validateYear(Integer year) {
        if (year == null || year < 1 || year > 9999) {
            log.error("❌ Invalid year: {}", year);
            throw new IllegalArgumentException("Invalid year");
        }
    }

}
