package com.sanedge.payment_gateway.service.impl.withdraw.statsbycard;

import java.time.LocalDate;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.sanedge.payment_gateway.domain.requests.withdraws.statsbycard.MonthStatusWithdrawCardNumber;
import com.sanedge.payment_gateway.domain.requests.withdraws.statsbycard.YearStatusWithdrawCardNumber;
import com.sanedge.payment_gateway.domain.responses.api.ApiResponse;
import com.sanedge.payment_gateway.domain.responses.withdraw.stats.status.WithdrawResponseMonthStatusFailed;
import com.sanedge.payment_gateway.domain.responses.withdraw.stats.status.WithdrawResponseMonthStatusSuccess;
import com.sanedge.payment_gateway.domain.responses.withdraw.stats.status.WithdrawResponseYearStatusFailed;
import com.sanedge.payment_gateway.domain.responses.withdraw.stats.status.WithdrawResponseYearStatusSuccess;
import com.sanedge.payment_gateway.models.withdraw.WithdrawMonthStatusFailed;
import com.sanedge.payment_gateway.models.withdraw.WithdrawMonthStatusSuccess;
import com.sanedge.payment_gateway.models.withdraw.WithdrawYearStatusFailed;
import com.sanedge.payment_gateway.models.withdraw.WithdrawYearStatusSuccess;
import com.sanedge.payment_gateway.repository.withdraw.statsbycard.WithdrawStatusByCardRepository;
import com.sanedge.payment_gateway.service.withdraw.stats.status.WithdrawStatusByCardService;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class WithdrawStatusByCardImplService implements WithdrawStatusByCardService {
        private WithdrawStatusByCardRepository withdrawStatusByCardRepository;

        @Autowired
        public WithdrawStatusByCardImplService(WithdrawStatusByCardRepository withdrawStatusByCardRepository) {
                this.withdrawStatusByCardRepository = withdrawStatusByCardRepository;
        }

        @Override
        public ApiResponse<List<WithdrawResponseMonthStatusSuccess>> findMonthStatusSuccessByCard(
                        MonthStatusWithdrawCardNumber req) {
                String cardNumber = req.getCardNumber();
                int year = req.getYear();
                int month = req.getMonth();

                log.info("📊 Fetching monthly SUCCESS withdraw status for card={}, year={}, month={}",
                                cardNumber, year, month);
                validateYearMonth(year, month);
                validateCardNumber(cardNumber);

                LocalDate currentMonth = LocalDate.of(year, month, 1);
                LocalDate nextMonth = currentMonth.plusMonths(1);

                log.debug("🗓️ Querying data for: {}/{} and {}/{}",
                                year, month,
                                nextMonth.getYear(), nextMonth.getMonthValue());

                List<WithdrawMonthStatusSuccess> results = withdrawStatusByCardRepository
                                .findMonthWithdrawStatusSuccessByCard(cardNumber, year, month,
                                                nextMonth.getYear(), nextMonth.getMonthValue());

                log.info("✅ Found {} monthly SUCCESS withdraw status records for card={}", results.size(),
                                cardNumber);

                List<WithdrawResponseMonthStatusSuccess> response = results.stream()
                                .map(WithdrawResponseMonthStatusSuccess::from)
                                .toList();

                return ApiResponse.<List<WithdrawResponseMonthStatusSuccess>>builder()
                                .status("success")
                                .message("Monthly SUCCESS withdraw status by card fetched successfully")
                                .data(response)
                                .build();
        }

        @Override
        public ApiResponse<List<WithdrawResponseYearStatusSuccess>> findYearlyStatusSuccessByCard(
                        YearStatusWithdrawCardNumber req) {
                String cardNumber = req.getCardNumber();
                int year = req.getYear();

                log.info("📊 Fetching yearly SUCCESS withdraw status for card={}, year={}", cardNumber, year);
                validateYear(year);
                validateCardNumber(cardNumber);

                List<WithdrawYearStatusSuccess> results = withdrawStatusByCardRepository
                                .findYearlyWithdrawStatusSuccessByCard(cardNumber, year);

                log.info("✅ Found {} yearly SUCCESS withdraw status records for card={}", results.size(),
                                cardNumber);

                List<WithdrawResponseYearStatusSuccess> response = results.stream()
                                .map(WithdrawResponseYearStatusSuccess::from)
                                .toList();

                return ApiResponse.<List<WithdrawResponseYearStatusSuccess>>builder()
                                .status("success")
                                .message("Yearly SUCCESS withdraw status by card fetched successfully")
                                .data(response)
                                .build();
        }

        @Override
        public ApiResponse<List<WithdrawResponseMonthStatusFailed>> findMonthStatusFailedByCard(
                        MonthStatusWithdrawCardNumber req) {
                String cardNumber = req.getCardNumber();
                int year = req.getYear();
                int month = req.getMonth();

                log.info("📊 Fetching monthly FAILED withdraw status for card={}, year={}, month={}",
                                cardNumber, year, month);
                validateYearMonth(year, month);
                validateCardNumber(cardNumber);

                LocalDate currentMonth = LocalDate.of(year, month, 1);
                LocalDate nextMonth = currentMonth.plusMonths(1);

                log.debug("🗓️ Querying data for: {}/{} and {}/{}",
                                year, month,
                                nextMonth.getYear(), nextMonth.getMonthValue());

                List<WithdrawMonthStatusFailed> results = withdrawStatusByCardRepository
                                .findMonthWithdrawStatusFailedByCard(cardNumber, year, month, nextMonth.getYear(),
                                                nextMonth.getMonthValue());

                log.info("✅ Found {} monthly FAILED withdraw status records for card={}", results.size(),
                                cardNumber);

                List<WithdrawResponseMonthStatusFailed> response = results.stream()
                                .map(WithdrawResponseMonthStatusFailed::from)
                                .toList();

                return ApiResponse.<List<WithdrawResponseMonthStatusFailed>>builder()
                                .status("success")
                                .message("Monthly FAILED withdraw status by card fetched successfully")
                                .data(response)
                                .build();
        }

        @Override
        public ApiResponse<List<WithdrawResponseYearStatusFailed>> findYearlyStatusFailedByCard(
                        YearStatusWithdrawCardNumber req) {
                String cardNumber = req.getCardNumber();
                int year = req.getYear();

                log.info("📊 Fetching yearly FAILED withdraw status for card={}, year={}", cardNumber, year);

                validateYear(year);
                validateCardNumber(cardNumber);

                List<WithdrawYearStatusFailed> results = withdrawStatusByCardRepository
                                .findYearlyWithdrawStatusFailedByCard(cardNumber, year);

                log.info("✅ Found {} yearly FAILED withdraw status records for card={}", results.size(),
                                cardNumber);

                List<WithdrawResponseYearStatusFailed> response = results.stream()
                                .map(WithdrawResponseYearStatusFailed::from)
                                .toList();

                return ApiResponse.<List<WithdrawResponseYearStatusFailed>>builder()
                                .status("success")
                                .message("Yearly FAILED withdraw status by card fetched successfully")
                                .data(response)
                                .build();
        }

        private void validateYearMonth(Integer year, Integer month) {
                if (year < 1 || year > 9999)
                        throw new IllegalArgumentException("Invalid year");
                if (month < 1 || month > 12)
                        throw new IllegalArgumentException("Invalid month");
        }

        private void validateYear(Integer year) {
                if (year < 1 || year > 9999)
                        throw new IllegalArgumentException("Invalid year");
        }

        private void validateCardNumber(String cardNumber) {
                if (cardNumber == null || cardNumber.isBlank())
                        throw new IllegalArgumentException("Card number must not be null or blank");
        }
}
