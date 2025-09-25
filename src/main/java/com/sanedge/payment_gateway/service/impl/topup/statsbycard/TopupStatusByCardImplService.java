package com.sanedge.payment_gateway.service.impl.topup.statsbycard;

import java.time.LocalDate;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.sanedge.payment_gateway.domain.requests.topup.statsbycard.MonthTopupStatusCardNumber;
import com.sanedge.payment_gateway.domain.requests.topup.statsbycard.YearTopupStatusCardNumber;
import com.sanedge.payment_gateway.domain.responses.api.ApiResponse;
import com.sanedge.payment_gateway.domain.responses.topup.stats.status.TopupResponseMonthStatusFailed;
import com.sanedge.payment_gateway.domain.responses.topup.stats.status.TopupResponseMonthStatusSuccess;
import com.sanedge.payment_gateway.domain.responses.topup.stats.status.TopupResponseYearStatusFailed;
import com.sanedge.payment_gateway.domain.responses.topup.stats.status.TopupResponseYearStatusSuccess;
import com.sanedge.payment_gateway.exception.ResourceNotFoundException;
import com.sanedge.payment_gateway.models.topup.TopupMonthStatusFailed;
import com.sanedge.payment_gateway.models.topup.TopupMonthStatusSuccess;
import com.sanedge.payment_gateway.models.topup.TopupYearStatusFailed;
import com.sanedge.payment_gateway.models.topup.TopupYearStatusSuccess;
import com.sanedge.payment_gateway.repository.topup.statsbycard.TopupStatusByCardRepository;
import com.sanedge.payment_gateway.service.topup.stats.status.TopupStatusByCardService;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class TopupStatusByCardImplService implements TopupStatusByCardService {
    private TopupStatusByCardRepository topupStatusByCardRepository;

    @Autowired
    public TopupStatusByCardImplService(TopupStatusByCardRepository topupStatusByCardRepository) {
        this.topupStatusByCardRepository = topupStatusByCardRepository;
    }

    @Override
    public ApiResponse<List<TopupResponseMonthStatusSuccess>> findMonthStatusSuccess(MonthTopupStatusCardNumber req) {
        String cardNumber = req.getCardNumber();
        int year = req.getYear();
        int month = req.getMonth();
        log.info("📊 Fetching monthly SUCCESS topup status for card={} year={} month={}", cardNumber, year, month);

        validateCard(cardNumber);
        validateYearMonth(year, month);

        LocalDate currentMonth = LocalDate.of(req.getYear(), req.getMonth(), 1);
        LocalDate nextMonth = currentMonth.plusMonths(1);

        try {
            List<TopupMonthStatusSuccess> data = topupStatusByCardRepository.findMonthTopupStatusSuccessByCard(
                    cardNumber, year, month, nextMonth.getYear(), nextMonth.getMonthValue());
            List<TopupResponseMonthStatusSuccess> response = data.stream()
                    .map(TopupResponseMonthStatusSuccess::from)
                    .toList();

            log.info("✅ Retrieved {} SUCCESS records for card={} month={} year={}", response.size(), cardNumber, month,
                    year);

            return ApiResponse.<List<TopupResponseMonthStatusSuccess>>builder()
                    .status("success")
                    .message("Monthly SUCCESS topup status retrieved successfully!")
                    .data(response)
                    .build();
        } catch (Exception e) {
            log.error("❌ Failed to fetch monthly SUCCESS topup status for card={} month={} year={}", cardNumber, month,
                    year, e);
            throw new ResourceNotFoundException("Failed to fetch monthly SUCCESS topup status", e);
        }
    }

    @Override
    public ApiResponse<List<TopupResponseYearStatusSuccess>> findYearlyStatusSuccess(YearTopupStatusCardNumber req) {
        String cardNumber = req.getCardNumber();
        int year = req.getYear();

        log.info("📊 Fetching yearly SUCCESS topup status for card={} year={}", cardNumber, year);

        validateCard(cardNumber);
        validateYear(year);

        try {
            List<TopupYearStatusSuccess> data = topupStatusByCardRepository.findYearlyTopupStatusSuccessByCard(
                    cardNumber,
                    year);
            List<TopupResponseYearStatusSuccess> response = data.stream()
                    .map(TopupResponseYearStatusSuccess::from)
                    .toList();

            log.info("✅ Retrieved {} yearly SUCCESS records for card={} year={}", response.size(), cardNumber, year);

            return ApiResponse.<List<TopupResponseYearStatusSuccess>>builder()
                    .status("success")
                    .message("Yearly SUCCESS topup status retrieved successfully!")
                    .data(response)
                    .build();
        } catch (Exception e) {
            log.error("❌ Failed to fetch yearly SUCCESS topup status for card={} year={}", cardNumber, year, e);
            throw new ResourceNotFoundException("Failed to fetch yearly SUCCESS topup status", e);
        }
    }

    @Override
    public ApiResponse<List<TopupResponseMonthStatusFailed>> findMonthStatusFailed(MonthTopupStatusCardNumber req) {
        String cardNumber = req.getCardNumber();
        int year = req.getYear();
        int month = req.getMonth();
        log.info("📊 Fetching monthly FAILED topup status for card={} year={} month={}", cardNumber, year, month);

        validateCard(cardNumber);
        validateYearMonth(year, month);

        LocalDate currentMonth = LocalDate.of(req.getYear(), req.getMonth(), 1);
        LocalDate nextMonth = currentMonth.plusMonths(1);

        try {
            List<TopupMonthStatusFailed> data = topupStatusByCardRepository.findMonthTopupStatusFailedByCard(cardNumber,
                    year, month,
                    nextMonth.getYear(), nextMonth.getMonthValue());
            List<TopupResponseMonthStatusFailed> response = data.stream()
                    .map(TopupResponseMonthStatusFailed::from)
                    .toList();

            log.info("✅ Retrieved {} FAILED records for card={} month={} year={}", response.size(), cardNumber, month,
                    year);

            return ApiResponse.<List<TopupResponseMonthStatusFailed>>builder()
                    .status("success")
                    .message("Monthly FAILED topup status retrieved successfully!")
                    .data(response)
                    .build();
        } catch (Exception e) {
            log.error("❌ Failed to fetch monthly FAILED topup status for card={} month={} year={}", cardNumber, month,
                    year, e);
            throw new ResourceNotFoundException("Failed to fetch monthly FAILED topup status", e);
        }
    }

    @Override
    public ApiResponse<List<TopupResponseYearStatusFailed>> findYearlyStatusFailed(YearTopupStatusCardNumber req) {
        String cardNumber = req.getCardNumber();
        int year = req.getYear();
        log.info("📊 Fetching yearly FAILED topup status for card={} year={}", cardNumber, year);

        validateCard(cardNumber);
        validateYear(year);

        try {
            List<TopupYearStatusFailed> data = topupStatusByCardRepository.findYearlyTopupStatusFailedByCard(cardNumber,
                    year);
            List<TopupResponseYearStatusFailed> response = data.stream()
                    .map(TopupResponseYearStatusFailed::from)
                    .toList();

            log.info("✅ Retrieved {} yearly FAILED records for card={} year={}", response.size(), cardNumber, year);

            return ApiResponse.<List<TopupResponseYearStatusFailed>>builder()
                    .status("success")
                    .message("Yearly FAILED topup status retrieved successfully!")
                    .data(response)
                    .build();
        } catch (Exception e) {
            log.error("❌ Failed to fetch yearly FAILED topup status for card={} year={}", cardNumber, year, e);
            throw new ResourceNotFoundException("Failed to fetch yearly FAILED topup status", e);
        }
    }

    private void validateCard(String cardNumber) {
        if (cardNumber == null || cardNumber.isEmpty()) {
            log.error("❌ Card number is required");
            throw new IllegalArgumentException("Card number is required");
        }
    }

    private void validateYearMonth(Integer year, Integer month) {
        if (year < 1 || year > 9999)
            throw new IllegalArgumentException("Invalid year");
        if (month < 1 || month > 12)
            throw new IllegalArgumentException("Invalid month");
    }

    private void validateYear(Integer year) {
        if (year == null || year < 1 || year > 9999) {
            log.error("❌ Invalid year: {}", year);
            throw new IllegalArgumentException("Invalid year");
        }
    }
}
