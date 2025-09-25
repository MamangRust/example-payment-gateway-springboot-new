package com.sanedge.payment_gateway.service.impl.merchant.statsbyid;

import java.time.LocalDate;
import java.util.List;

import org.springframework.stereotype.Service;

import com.sanedge.payment_gateway.domain.requests.merchant.statsbyid.MonthYearTotalAmountMerchant;
import com.sanedge.payment_gateway.domain.responses.api.ApiResponse;
import com.sanedge.payment_gateway.domain.responses.merchant.stats.total_amount.MerchantResponseMonthlyTotalAmount;
import com.sanedge.payment_gateway.domain.responses.merchant.stats.total_amount.MerchantResponseYearlyTotalAmount;
import com.sanedge.payment_gateway.models.merchants.MerchantMonthlyTotalAmount;
import com.sanedge.payment_gateway.models.merchants.MerchantYearlyTotalAmount;
import com.sanedge.payment_gateway.repository.merchants.statsbyid.MerchantTotalAmountByIdRepository;
import com.sanedge.payment_gateway.service.merchant.stats.totalamount.MerchantTotalAmountByIdService;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class MerchantTotalAmountByIdImplService implements MerchantTotalAmountByIdService {
        private MerchantTotalAmountByIdRepository merchantTotalAmountByIdRepository;

        @Override
        public ApiResponse<List<MerchantResponseMonthlyTotalAmount>> findMonthTotalAmountById(
                        MonthYearTotalAmountMerchant req) {
                Integer merchantId = req.getMerchantId();
                int year = req.getYear();

                log.info("📊 Fetching monthly total merchant amounts for merchantId: {} and year: {}",
                                merchantId, year);

                validateYear(year);

                LocalDate yearDate = LocalDate.of(year, 1, 1);

                List<MerchantMonthlyTotalAmount> monthlyTotals = merchantTotalAmountByIdRepository
                                .findMonthlyTotalAmountById(merchantId.longValue(), yearDate);

                log.info("✅ Found {} monthly total amount records for merchantId {} in year {}",
                                monthlyTotals.size(), merchantId, year);

                List<MerchantResponseMonthlyTotalAmount> response = monthlyTotals.stream()
                                .map(MerchantResponseMonthlyTotalAmount::from)
                                .toList();

                return ApiResponse.<List<MerchantResponseMonthlyTotalAmount>>builder()
                                .status("success")
                                .message("Monthly total merchant amounts fetched successfully by merchantId")
                                .data(response)
                                .build();
        }

        @Override
        public ApiResponse<List<MerchantResponseYearlyTotalAmount>> findYearTotalAmountById(
                        MonthYearTotalAmountMerchant req) {
                Integer merchantId = req.getMerchantId();
                int year = req.getYear();

                log.info("📊 Fetching yearly total merchant amounts for merchantId: {} and year: {}",
                                merchantId, year);

                validateYear(req.getYear());

                Integer prevYear = year - 1;

                List<MerchantYearlyTotalAmount> yearlyTotals = merchantTotalAmountByIdRepository
                                .findYearlyTotalAmountById(merchantId.longValue(), year, prevYear);

                log.info("✅ Found {} yearly total amount records for merchantId {} in year {}",
                                yearlyTotals.size(), merchantId, year);

                List<MerchantResponseYearlyTotalAmount> response = yearlyTotals.stream()
                                .map(MerchantResponseYearlyTotalAmount::from)
                                .toList();

                return ApiResponse.<List<MerchantResponseYearlyTotalAmount>>builder()
                                .status("success")
                                .message("Yearly total merchant amounts fetched successfully by merchantId")
                                .data(response)
                                .build();
        }

        private void validateYear(Integer year) {
                if (year == null || year < 1 || year > 9999) {
                        log.error("❌ Invalid year: {}", year);
                        throw new IllegalArgumentException("Invalid year");
                }
        }

}
