package com.sanedge.payment_gateway.service.impl.withdraw.stats;

import java.time.LocalDate;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.sanedge.payment_gateway.domain.requests.withdraws.MonthStatusWithdraw;
import com.sanedge.payment_gateway.domain.responses.api.ApiResponse;
import com.sanedge.payment_gateway.domain.responses.withdraw.stats.status.WithdrawResponseMonthStatusFailed;
import com.sanedge.payment_gateway.domain.responses.withdraw.stats.status.WithdrawResponseMonthStatusSuccess;
import com.sanedge.payment_gateway.domain.responses.withdraw.stats.status.WithdrawResponseYearStatusFailed;
import com.sanedge.payment_gateway.domain.responses.withdraw.stats.status.WithdrawResponseYearStatusSuccess;
import com.sanedge.payment_gateway.models.withdraw.WithdrawMonthStatusFailed;
import com.sanedge.payment_gateway.models.withdraw.WithdrawMonthStatusSuccess;
import com.sanedge.payment_gateway.models.withdraw.WithdrawYearStatusFailed;
import com.sanedge.payment_gateway.models.withdraw.WithdrawYearStatusSuccess;
import com.sanedge.payment_gateway.repository.withdraw.stats.WithdrawStatusRepository;
import com.sanedge.payment_gateway.service.withdraw.stats.status.WithdrawStatusService;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class WithdrawStatusImplService implements WithdrawStatusService {
        private WithdrawStatusRepository withdrawStatusRepository;

        @Autowired
        public WithdrawStatusImplService(WithdrawStatusRepository withdrawStatusRepository) {
                this.withdrawStatusRepository = withdrawStatusRepository;
        }

        @Override
        public ApiResponse<List<WithdrawResponseMonthStatusSuccess>> findMonthStatusSuccess(MonthStatusWithdraw req) {
                int year = req.getYear();
                int month = req.getMonth();

                log.info("📊 Fetching monthly SUCCESS withdraw status for year: {}, month: {}", year, month);
                validateYearMonth(year, month);

                LocalDate currentMonth = LocalDate.of(year, month, 1);
                LocalDate nextMonth = currentMonth.plusMonths(1);

                log.debug("🗓️ Querying data for: {}/{} and {}/{}",
                                year, month,
                                nextMonth.getYear(), nextMonth.getMonthValue());

                List<WithdrawMonthStatusSuccess> results = withdrawStatusRepository.findMonthWithdrawStatusSuccess(year,
                                month, nextMonth.getYear(), nextMonth.getMonthValue());
                log.info("✅ Found {} monthly SUCCESS withdraw status records", results.size());

                List<WithdrawResponseMonthStatusSuccess> response = results.stream()
                                .map(WithdrawResponseMonthStatusSuccess::from)
                                .toList();

                return ApiResponse.<List<WithdrawResponseMonthStatusSuccess>>builder()
                                .status("success")
                                .message("Monthly SUCCESS withdraw status fetched successfully")
                                .data(response)
                                .build();
        }

        @Override
        public ApiResponse<List<WithdrawResponseYearStatusSuccess>> findYearlyStatusSuccess(Integer year) {
                log.info("📊 Fetching yearly SUCCESS withdraw status for year: {}", year);
                validateYear(year);

                List<WithdrawYearStatusSuccess> results = withdrawStatusRepository
                                .findYearlyWithdrawStatusSuccess(year);

                log.info("✅ Found {} yearly SUCCESS withdraw status records", results.size());

                List<WithdrawResponseYearStatusSuccess> response = results.stream()
                                .map(WithdrawResponseYearStatusSuccess::from)
                                .toList();

                return ApiResponse.<List<WithdrawResponseYearStatusSuccess>>builder()
                                .status("success")
                                .message("Yearly SUCCESS withdraw status fetched successfully")
                                .data(response)
                                .build();
        }

        @Override
        public ApiResponse<List<WithdrawResponseMonthStatusFailed>> findMonthStatusFailed(MonthStatusWithdraw req) {
                int year = req.getYear();
                int month = req.getMonth();

                log.info("📊 Fetching monthly FAILED withdraw status for year: {}, month: {}", year, month);
                validateYearMonth(year, month);

                LocalDate currentMonth = LocalDate.of(year, month, 1);
                LocalDate nextMonth = currentMonth.plusMonths(1);

                log.debug("🗓️ Querying data for: {}/{} and {}/{}",
                                year, month,
                                nextMonth.getYear(), nextMonth.getMonthValue());

                List<WithdrawMonthStatusFailed> results = withdrawStatusRepository.findMonthWithdrawStatusFailed(year,
                                month, nextMonth.getYear(), nextMonth.getMonthValue());

                List<WithdrawResponseMonthStatusFailed> response = results.stream()
                                .map(WithdrawResponseMonthStatusFailed::from)
                                .toList();

                return ApiResponse.<List<WithdrawResponseMonthStatusFailed>>builder()
                                .status("success")
                                .message("Monthly FAILED withdraw status fetched successfully")
                                .data(response)
                                .build();
        }

        @Override
        public ApiResponse<List<WithdrawResponseYearStatusFailed>> findYearlyStatusFailed(Integer year) {
                log.info("📊 Fetching yearly FAILED withdraw status for year: {}", year);
                validateYear(year);

                List<WithdrawYearStatusFailed> results = withdrawStatusRepository.findYearlyWithdrawStatusFailed(year);

                log.info("✅ Found {} yearly FAILED withdraw status records", results.size());

                List<WithdrawResponseYearStatusFailed> response = results.stream()
                                .map(WithdrawResponseYearStatusFailed::from)
                                .toList();

                return ApiResponse.<List<WithdrawResponseYearStatusFailed>>builder()
                                .status("success")
                                .message("Yearly FAILED withdraw status fetched successfully")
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
}
