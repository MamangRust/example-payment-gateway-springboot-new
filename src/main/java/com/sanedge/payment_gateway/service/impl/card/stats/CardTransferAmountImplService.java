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
import com.sanedge.payment_gateway.repository.card.stats.CardTransferAmountRepository;
import com.sanedge.payment_gateway.service.card.stats.transfer.CardTransferAmountService;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class CardTransferAmountImplService implements CardTransferAmountService {
    private CardTransferAmountRepository cardTransferAmountRepository;

    @Autowired
    public CardTransferAmountImplService(CardTransferAmountRepository cardTransferAmountRepository) {
        this.cardTransferAmountRepository = cardTransferAmountRepository;
    }

    @Override
    public ApiResponse<List<CardResponseMonthAmount>> findMonthAmountSender(Integer year) {
        log.info("📊 Fetching monthly transfer stats for year={}", year);

        validateYear(year);

        try {
            LocalDate yearDate = LocalDate.of(year, 1, 1);

            List<CardMonthAmount> transfers = cardTransferAmountRepository.getMonthlyTransferAmountSender(yearDate);

            List<CardResponseMonthAmount> response = transfers.stream()
                    .map(CardResponseMonthAmount::from)
                    .toList();

            log.info("✅ Retrieved {} monthly transfer records for year={}", response.size(), year);

            return ApiResponse.<List<CardResponseMonthAmount>>builder()
                    .status("success")
                    .message("✅ Monthly transfer stats retrieved successfully!")
                    .data(response)
                    .build();

        } catch (Exception e) {
            log.error("❌ Failed to fetch monthly transfer for year={}", year, e);
            throw new ResourceNotFoundException("Failed to fetch monthly transfer stats", e);
        }
    }

    @Override
    public ApiResponse<List<CardResponseYearAmount>> findYearAmountSender(Integer year) {
        log.info("📊 Fetching yearly transfer stats for year={}", year);

        validateYear(year);

        try {
            List<CardYearAmount> result = cardTransferAmountRepository.getYearlyTransferAmountSender(year);

            List<CardResponseYearAmount> response = result.stream()
                    .map(CardResponseYearAmount::from)
                    .toList();

            log.info("✅ Yearly transfer for year={} retrieved successfully", year);

            return ApiResponse.<List<CardResponseYearAmount>>builder()
                    .status("success")
                    .message("✅ Yearly transfer stats retrieved successfully!")
                    .data(response)
                    .build();

        } catch (Exception e) {
            log.error("❌ Failed to fetch yearly transfer for year={}", year, e);
            throw new ResourceNotFoundException("Failed to fetch yearly transfer stats", e);
        }
    }

    @Override
    public ApiResponse<List<CardResponseMonthAmount>> findMonthAmountReceiver(Integer year) {
        log.info("📊 Fetching monthly transfer stats for year={}", year);

        validateYear(year);

        try {
            LocalDate yearDate = LocalDate.of(year, 1, 1);

            List<CardMonthAmount> transfers = cardTransferAmountRepository.getMonthlyTransferAmountSender(yearDate);

            List<CardResponseMonthAmount> response = transfers.stream()
                    .map(CardResponseMonthAmount::from)
                    .toList();

            log.info("✅ Retrieved {} monthly transfer records for year={}", response.size(), year);

            return ApiResponse.<List<CardResponseMonthAmount>>builder()
                    .status("success")
                    .message("✅ Monthly transfer stats retrieved successfully!")
                    .data(response)
                    .build();

        } catch (Exception e) {
            log.error("❌ Failed to fetch monthly transfer for year={}", year, e);
            throw new ResourceNotFoundException("Failed to fetch monthly transfer stats", e);
        }
    }

    @Override
    public ApiResponse<List<CardResponseYearAmount>> findYearAmountReceiver(Integer year) {
        log.info("📊 Fetching yearly transfer stats for year={}", year);

        validateYear(year);

        try {
            List<CardYearAmount> result = cardTransferAmountRepository.getYearlyTransferAmountSender(year);

            List<CardResponseYearAmount> response = result.stream()
                    .map(CardResponseYearAmount::from)
                    .toList();

            log.info("✅ Yearly transfer for year={} retrieved successfully", year);

            return ApiResponse.<List<CardResponseYearAmount>>builder()
                    .status("success")
                    .message("✅ Yearly transfer stats retrieved successfully!")
                    .data(response)
                    .build();

        } catch (Exception e) {
            log.error("❌ Failed to fetch yearly transfer for year={}", year, e);
            throw new ResourceNotFoundException("Failed to fetch yearly transfer stats", e);
        }
    }

    private void validateYear(Integer year) {
        if (year == null || year < 1 || year > 9999) {
            log.error("❌ Invalid year: {}", year);
            throw new IllegalArgumentException("Invalid year");
        }
    }
}
