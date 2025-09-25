package com.sanedge.payment_gateway.service.impl.transfer.stats;

import java.time.LocalDate;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.sanedge.payment_gateway.domain.requests.transfers.stats.MonthStatusTransfer;
import com.sanedge.payment_gateway.domain.responses.api.ApiResponse;
import com.sanedge.payment_gateway.domain.responses.transfer.stats.status.TransferResponseMonthStatusFailed;
import com.sanedge.payment_gateway.domain.responses.transfer.stats.status.TransferResponseMonthStatusSuccess;
import com.sanedge.payment_gateway.domain.responses.transfer.stats.status.TransferResponseYearStatusFailed;
import com.sanedge.payment_gateway.domain.responses.transfer.stats.status.TransferResponseYearStatusSuccess;
import com.sanedge.payment_gateway.models.transfer.TransferMonthStatusFailed;
import com.sanedge.payment_gateway.models.transfer.TransferMonthStatusSuccess;
import com.sanedge.payment_gateway.models.transfer.TransferYearStatusFailed;
import com.sanedge.payment_gateway.models.transfer.TransferYearStatusSuccess;
import com.sanedge.payment_gateway.repository.transfer.stats.TransferStatusRepository;
import com.sanedge.payment_gateway.service.transfer.stats.status.TransferStatusService;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class TransferStatusImplService implements TransferStatusService {
        private TransferStatusRepository transferStatusRepository;

        @Autowired
        public TransferStatusImplService(TransferStatusRepository transferStatusRepository) {
                this.transferStatusRepository = transferStatusRepository;
        }

        @Override
        public ApiResponse<List<TransferResponseMonthStatusSuccess>> findMonthStatusSuccess(MonthStatusTransfer req) {
                int year = req.getYear();
                int month = req.getMonth();

                log.info("📊 Fetching monthly SUCCESS transfer status for year: {}, month: {}", year, month);

                validateYearMonth(year, month);

                LocalDate currentMonth = LocalDate.of(year, month, 1);
                LocalDate nextMonth = currentMonth.plusMonths(1);

                log.debug("🗓️ Querying data for: {}/{} and {}/{}",
                                year, month,
                                nextMonth.getYear(), nextMonth.getMonthValue());

                List<TransferMonthStatusSuccess> results = transferStatusRepository.findMonthTransferStatusSuccess(year,
                                month,
                                nextMonth.getYear(), nextMonth.getMonthValue());

                log.info("✅ Found {} monthly SUCCESS transfer status records for year={}, month={}",
                                results.size(), req.getYear(), req.getMonth());

                List<TransferResponseMonthStatusSuccess> response = results.stream()
                                .map(TransferResponseMonthStatusSuccess::from)
                                .toList();

                return ApiResponse.<List<TransferResponseMonthStatusSuccess>>builder()
                                .status("success")
                                .message("Monthly SUCCESS transfer status fetched successfully")
                                .data(response)
                                .build();
        }

        @Override
        public ApiResponse<List<TransferResponseMonthStatusFailed>> findMonthStatusFailed(MonthStatusTransfer req) {
                int year = req.getYear();
                int month = req.getMonth();

                log.info("📊 Fetching monthly FAILED transfer status for year: {}, month: {}", year, month);

                validateYearMonth(year, month);

                LocalDate currentMonth = LocalDate.of(year, month, 1);
                LocalDate nextMonth = currentMonth.plusMonths(1);

                log.debug("🗓️ Querying data for: {}/{} and {}/{}",
                                year, month,
                                nextMonth.getYear(), nextMonth.getMonthValue());

                List<TransferMonthStatusFailed> results = transferStatusRepository.findMonthTransferStatusFailed(
                                year, month, nextMonth.getYear(),
                                nextMonth.getMonthValue());

                log.info("✅ Found {} monthly FAILED transfer status records for year={}, month={}",
                                results.size(), req.getYear(), req.getMonth());

                List<TransferResponseMonthStatusFailed> response = results.stream()
                                .map(TransferResponseMonthStatusFailed::from)
                                .toList();

                return ApiResponse.<List<TransferResponseMonthStatusFailed>>builder()
                                .status("success")
                                .message("Monthly FAILED transfer status fetched successfully")
                                .data(response)
                                .build();
        }

        @Override
        public ApiResponse<List<TransferResponseYearStatusSuccess>> findYearlyStatusSuccess(Integer year) {
                log.info("📊 Fetching yearly SUCCESS transfer status for year: {}", year);
                validateYear(year);

                List<TransferYearStatusSuccess> results = transferStatusRepository
                                .findYearlyTransferStatusSuccess(year);

                log.info("✅ Found {} yearly SUCCESS transfer status records for year {}", results.size(), year);

                List<TransferResponseYearStatusSuccess> response = results.stream()
                                .map(TransferResponseYearStatusSuccess::from)
                                .toList();

                return ApiResponse.<List<TransferResponseYearStatusSuccess>>builder()
                                .status("success")
                                .message("Yearly SUCCESS transfer status fetched successfully")
                                .data(response)
                                .build();
        }

        @Override
        public ApiResponse<List<TransferResponseYearStatusFailed>> findYearlyStatusFailed(Integer year) {
                log.info("📊 Fetching yearly FAILED transfer status for year: {}", year);
                validateYear(year);

                List<TransferYearStatusFailed> results = transferStatusRepository.findYearlyTransferStatusFailed(year);

                log.info("✅ Found {} yearly FAILED transfer status records for year {}", results.size(), year);

                List<TransferResponseYearStatusFailed> response = results.stream()
                                .map(TransferResponseYearStatusFailed::from)
                                .toList();

                return ApiResponse.<List<TransferResponseYearStatusFailed>>builder()
                                .status("success")
                                .message("Yearly FAILED transfer status fetched successfully")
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
