package com.sanedge.payment_gateway.service.impl.transaction.stats;

import java.time.LocalDate;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.sanedge.payment_gateway.domain.requests.transaction.stats.MonthStatusTransaction;
import com.sanedge.payment_gateway.domain.responses.api.ApiResponse;
import com.sanedge.payment_gateway.domain.responses.transaction.stats.status.TransactionResponseMonthStatusFailed;
import com.sanedge.payment_gateway.domain.responses.transaction.stats.status.TransactionResponseMonthStatusSuccess;
import com.sanedge.payment_gateway.domain.responses.transaction.stats.status.TransactionResponseYearStatusFailed;
import com.sanedge.payment_gateway.domain.responses.transaction.stats.status.TransactionResponseYearStatusSuccess;
import com.sanedge.payment_gateway.models.transaction.TransactionMonthStatusFailed;
import com.sanedge.payment_gateway.models.transaction.TransactionMonthStatusSuccess;
import com.sanedge.payment_gateway.models.transaction.TransactionYearStatusFailed;
import com.sanedge.payment_gateway.models.transaction.TransactionYearStatusSuccess;
import com.sanedge.payment_gateway.repository.transaction.stats.TransactionStatusRepository;
import com.sanedge.payment_gateway.service.transaction.stats.status.TransactionStatusService;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class TransactionStatusImplService implements TransactionStatusService {
        private TransactionStatusRepository transactionStatusRepository;

        @Autowired
        public TransactionStatusImplService(TransactionStatusRepository transactionStatusRepository) {
                this.transactionStatusRepository = transactionStatusRepository;
        }

        @Override
        public ApiResponse<List<TransactionResponseMonthStatusSuccess>> findMonthStatusSuccess(
                        MonthStatusTransaction req) {
                int year = req.getYear();
                int month = req.getMonth();

                log.info("📊 Fetching monthly SUCCESS transaction status for year: {}, month: {}", year, month);

                validateYearMonth(year, month);

                LocalDate currentMonth = LocalDate.of(year, month, 1);
                LocalDate nextMonth = currentMonth.plusMonths(1);

                log.debug("🗓️ Querying data for: {}/{} and {}/{}",
                                year, month,
                                nextMonth.getYear(), nextMonth.getMonthValue());

                List<TransactionMonthStatusSuccess> results = transactionStatusRepository
                                .findMonthTransactionStatusSuccess(
                                                year, month, nextMonth.getYear(), nextMonth.getMonthValue());

                log.info("✅ Found {} monthly SUCCESS transaction status records for year={}, month={}",
                                results.size(), year, month);

                List<TransactionResponseMonthStatusSuccess> response = results.stream()
                                .map(TransactionResponseMonthStatusSuccess::from)
                                .toList();

                return ApiResponse.<List<TransactionResponseMonthStatusSuccess>>builder()
                                .status("success")
                                .message("Monthly SUCCESS transaction status fetched successfully")
                                .data(response)
                                .build();
        }

        @Override
        public ApiResponse<List<TransactionResponseYearStatusSuccess>> findYearlyStatusSuccess(Integer year) {
                log.info("📊 Fetching yearly SUCCESS transaction status for year: {}", year);
                validateYear(year);

                List<TransactionYearStatusSuccess> results = transactionStatusRepository
                                .findYearlyTransactionStatusSuccess(year);

                log.info("✅ Found {} yearly SUCCESS transaction status records for year {}", results.size(), year);

                List<TransactionResponseYearStatusSuccess> response = results.stream()
                                .map(TransactionResponseYearStatusSuccess::from)
                                .toList();

                return ApiResponse.<List<TransactionResponseYearStatusSuccess>>builder()
                                .status("success")
                                .message("Yearly SUCCESS transaction status fetched successfully")
                                .data(response)
                                .build();
        }

        @Override
        public ApiResponse<List<TransactionResponseMonthStatusFailed>> findMonthStatusFailed(
                        MonthStatusTransaction req) {
                int year = req.getYear();
                int month = req.getMonth();

                log.info("📊 Fetching monthly FAILED transaction status for year: {}, month: {}", year, month);
                validateYearMonth(year, month);

                LocalDate currentMonth = LocalDate.of(year, month, 1);
                LocalDate nextMonth = currentMonth.plusMonths(1);

                log.debug("🗓️ Querying data for: {}/{} and {}/{}",
                                year, month,
                                nextMonth.getYear(), nextMonth.getMonthValue());

                List<TransactionMonthStatusFailed> results = transactionStatusRepository
                                .findMonthTransactionStatusFailed(
                                                year, month, nextMonth.getYear(), nextMonth.getMonthValue());

                log.info("✅ Found {} monthly FAILED transaction status records for year={}, month={}",
                                results.size(), year, month);

                List<TransactionResponseMonthStatusFailed> response = results.stream()
                                .map(TransactionResponseMonthStatusFailed::from)
                                .toList();

                return ApiResponse.<List<TransactionResponseMonthStatusFailed>>builder()
                                .status("success")
                                .message("Monthly FAILED transaction status fetched successfully")
                                .data(response)
                                .build();
        }

        @Override
        public ApiResponse<List<TransactionResponseYearStatusFailed>> findYearlyStatusFailed(Integer year) {
                log.info("📊 Fetching yearly FAILED transaction status for year: {}", year);
                validateYear(year);

                List<TransactionYearStatusFailed> results = transactionStatusRepository
                                .findYearlyTransactionStatusFailed(year);

                log.info("✅ Found {} yearly FAILED transaction status records for year {}", results.size(), year);

                List<TransactionResponseYearStatusFailed> response = results.stream()
                                .map(TransactionResponseYearStatusFailed::from)
                                .toList();

                return ApiResponse.<List<TransactionResponseYearStatusFailed>>builder()
                                .status("success")
                                .message("Yearly FAILED transaction status fetched successfully")
                                .data(response)
                                .build();
        }

        private void validateYearMonth(Integer year, Integer month) {
                if (year < 1 || year > 9999 || month < 1 || month > 12) {
                        log.error("❌ Invalid year/month: year={}, month={}", year, month);
                        throw new IllegalArgumentException("❌ Invalid year or month");
                }
        }

        private void validateYear(Integer year) {
                if (year < 1 || year > 9999) {
                        log.error("❌ Invalid year: {}", year);
                        throw new IllegalArgumentException("❌ Invalid year");
                }
        }
}
