package com.sanedge.payment_gateway.service.impl.transaction.statsbycard;

import java.time.LocalDate;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.sanedge.payment_gateway.domain.requests.transaction.statsbycard.MonthStatusTransactionCardNumber;
import com.sanedge.payment_gateway.domain.requests.transaction.statsbycard.YearStatusTransactionCardNumber;
import com.sanedge.payment_gateway.domain.responses.api.ApiResponse;
import com.sanedge.payment_gateway.domain.responses.transaction.stats.status.TransactionResponseMonthStatusFailed;
import com.sanedge.payment_gateway.domain.responses.transaction.stats.status.TransactionResponseMonthStatusSuccess;
import com.sanedge.payment_gateway.domain.responses.transaction.stats.status.TransactionResponseYearStatusFailed;
import com.sanedge.payment_gateway.domain.responses.transaction.stats.status.TransactionResponseYearStatusSuccess;
import com.sanedge.payment_gateway.models.transaction.TransactionMonthStatusFailed;
import com.sanedge.payment_gateway.models.transaction.TransactionMonthStatusSuccess;
import com.sanedge.payment_gateway.models.transaction.TransactionYearStatusFailed;
import com.sanedge.payment_gateway.models.transaction.TransactionYearStatusSuccess;
import com.sanedge.payment_gateway.repository.transaction.statsbycard.TransactionStatusByCardRepository;
import com.sanedge.payment_gateway.service.transaction.stats.status.TransactionStatusByCardService;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class TransactionStatusByCardImplService implements TransactionStatusByCardService {
        private TransactionStatusByCardRepository transactionStatusByCardRepository;

        @Autowired
        public TransactionStatusByCardImplService(TransactionStatusByCardRepository transactionStatusByCardRepository) {
                this.transactionStatusByCardRepository = transactionStatusByCardRepository;
        }

        @Override
        public ApiResponse<List<TransactionResponseMonthStatusSuccess>> findMonthStatusSuccess(
                        MonthStatusTransactionCardNumber req) {
                String cardNumber = req.getCardNumber();
                int year = req.getYear();
                int month = req.getMonth();

                log.info("📊 Fetching monthly SUCCESS transactions for cardNumber={}, year={}, month={}",
                                cardNumber, year, month);

                validateYearMonth(year, month);
                validateCardNumber(cardNumber);

                LocalDate currentMonth = LocalDate.of(year, month, 1);
                LocalDate nextMonth = currentMonth.plusMonths(1);

                log.debug("🗓️ Querying data for: {}/{} and {}/{}",
                                year, month,
                                nextMonth.getYear(), nextMonth.getMonthValue());

                List<TransactionMonthStatusSuccess> results = transactionStatusByCardRepository
                                .findMonthTransactionStatusSuccessByCard(cardNumber, year, month, nextMonth.getYear(),
                                                nextMonth.getMonthValue());

                log.info("✅ Found {} monthly SUCCESS transaction records for cardNumber={}, year={}, month={}",
                                results.size(), cardNumber, year, month);

                List<TransactionResponseMonthStatusSuccess> response = results.stream()
                                .map(TransactionResponseMonthStatusSuccess::from)
                                .toList();

                return ApiResponse.<List<TransactionResponseMonthStatusSuccess>>builder()
                                .status("success")
                                .message("Monthly SUCCESS transaction status by card fetched successfully")
                                .data(response)
                                .build();
        }

        @Override
        public ApiResponse<List<TransactionResponseYearStatusSuccess>> findYearlyStatusSuccess(
                        YearStatusTransactionCardNumber req) {
                String cardNumber = req.getCardNumber();
                int year = req.getYear();

                log.info("📊 Fetching yearly SUCCESS transactions for cardNumber={}, year={}",
                                cardNumber, year);

                validateYear(year);
                validateCardNumber(cardNumber);

                List<TransactionYearStatusSuccess> results = transactionStatusByCardRepository
                                .findYearlyTransactionStatusSuccessByCard(cardNumber, year);

                log.info("✅ Found {} yearly SUCCESS transaction records for cardNumber={}, year={}",
                                results.size(), cardNumber, year);

                List<TransactionResponseYearStatusSuccess> response = results.stream()
                                .map(TransactionResponseYearStatusSuccess::from)
                                .toList();

                return ApiResponse.<List<TransactionResponseYearStatusSuccess>>builder()
                                .status("success")
                                .message("Yearly SUCCESS transaction status by card fetched successfully")
                                .data(response)
                                .build();
        }

        @Override
        public ApiResponse<List<TransactionResponseMonthStatusFailed>> findMonthStatusFailed(
                        MonthStatusTransactionCardNumber req) {
                String cardNumber = req.getCardNumber();
                int year = req.getYear();
                int month = req.getMonth();

                log.info("📊 Fetching monthly FAILED transactions for cardNumber={}, year={}, month={}",
                                cardNumber, year, month);

                validateYearMonth(year, month);
                validateCardNumber(cardNumber);

                LocalDate currentMonth = LocalDate.of(year, month, 1);
                LocalDate nextMonth = currentMonth.plusMonths(1);

                log.debug("🗓️ Querying data for: {}/{} and {}/{}",
                                year, month,
                                nextMonth.getYear(), nextMonth.getMonthValue());

                List<TransactionMonthStatusFailed> results = transactionStatusByCardRepository
                                .findMonthTransactionStatusFailedByCard(cardNumber, year, month,
                                                currentMonth.getYear(), currentMonth.getMonthValue());

                log.info("✅ Found {} monthly FAILED transaction records for cardNumber={}, year={}, month={}",
                                results.size(), cardNumber, year, month);

                List<TransactionResponseMonthStatusFailed> response = results.stream()
                                .map(TransactionResponseMonthStatusFailed::from)
                                .toList();

                return ApiResponse.<List<TransactionResponseMonthStatusFailed>>builder()
                                .status("success")
                                .message("Monthly FAILED transaction status by card fetched successfully")
                                .data(response)
                                .build();
        }

        @Override
        public ApiResponse<List<TransactionResponseYearStatusFailed>> findYearlyStatusFailed(
                        YearStatusTransactionCardNumber req) {
                String cardNumber = req.getCardNumber();
                int year = req.getYear();

                log.info("📊 Fetching yearly FAILED transactions for cardNumber={}, year={}",
                                cardNumber, year);

                validateYear(year);
                validateCardNumber(cardNumber);

                List<TransactionYearStatusFailed> results = transactionStatusByCardRepository
                                .findYearlyTransactionStatusFailedByCard(cardNumber, year);

                log.info("✅ Found {} yearly FAILED transaction records for cardNumber={}, year={}",
                                results.size(), cardNumber, year);

                List<TransactionResponseYearStatusFailed> response = results.stream()
                                .map(TransactionResponseYearStatusFailed::from)
                                .toList();

                return ApiResponse.<List<TransactionResponseYearStatusFailed>>builder()
                                .status("success")
                                .message("Yearly FAILED transaction status by card fetched successfully")
                                .data(response)
                                .build();
        }

        private void validateYearMonth(Integer year, Integer month) {
                if (year < 1 || year > 9999 || month < 1 || month > 12) {
                        log.error("❌ Invalid year/month: year={}, month={}", year, month);
                        throw new IllegalArgumentException("Invalid year or month");
                }
        }

        private void validateYear(Integer year) {
                if (year < 1 || year > 9999) {
                        log.error("❌ Invalid year: {}", year);
                        throw new IllegalArgumentException("Invalid year");
                }
        }

        private void validateCardNumber(String cardNumber) {
                if (cardNumber == null || cardNumber.isBlank()) {
                        log.error("❌ Card number is null or empty");
                        throw new IllegalArgumentException("Card number cannot be null or empty");
                }
        }
}
