package com.sanedge.payment_gateway.service.impl.merchant.statsbyapikey;

import java.time.LocalDate;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.sanedge.payment_gateway.domain.requests.merchant.statsbyapikey.MonthYearTotalAmountApiKey;
import com.sanedge.payment_gateway.domain.responses.api.ApiResponse;
import com.sanedge.payment_gateway.domain.responses.merchant.stats.total_amount.MerchantResponseMonthlyTotalAmount;
import com.sanedge.payment_gateway.domain.responses.merchant.stats.total_amount.MerchantResponseYearlyTotalAmount;
import com.sanedge.payment_gateway.models.merchants.MerchantMonthlyTotalAmount;
import com.sanedge.payment_gateway.models.merchants.MerchantYearlyTotalAmount;
import com.sanedge.payment_gateway.repository.merchants.statsbyapikey.MerchantTotalAmountByApiKeyRepository;
import com.sanedge.payment_gateway.service.merchant.stats.totalamount.MerchantTotalAmountByApiKeyService;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class MerchantTotalAmountByApikeyImplService implements MerchantTotalAmountByApiKeyService {
        private MerchantTotalAmountByApiKeyRepository merchantTotalAmountByApiKeyRepository;

        @Autowired
        public MerchantTotalAmountByApikeyImplService(
                        MerchantTotalAmountByApiKeyRepository merchantTotalAmountByApiKeyRepository) {
                this.merchantTotalAmountByApiKeyRepository = merchantTotalAmountByApiKeyRepository;
        }

        @Override
        public ApiResponse<List<MerchantResponseMonthlyTotalAmount>> findMonthTotalAmountByApiKey(
                        MonthYearTotalAmountApiKey req) {
                String apiKey = req.getApiKey();
                int year = req.getYear();

                log.info("📊 Fetching monthly total merchant amounts for year: {} with apiKey: {}", year, apiKey);

                validateYear(year);

                LocalDate yearDate = LocalDate.of(year, 1, 1);

                List<MerchantMonthlyTotalAmount> monthlyTotals = merchantTotalAmountByApiKeyRepository
                                .findMonthlyTotalAmountByApiKey(apiKey, yearDate);

                log.info("✅ Found {} monthly total amount records for year {} with apiKey {}",
                                monthlyTotals.size(), year, apiKey);

                List<MerchantResponseMonthlyTotalAmount> response = monthlyTotals.stream()
                                .map(MerchantResponseMonthlyTotalAmount::from)
                                .toList();

                return ApiResponse.<List<MerchantResponseMonthlyTotalAmount>>builder()
                                .status("success")
                                .message("Monthly total merchant amounts fetched successfully")
                                .data(response)
                                .build();
        }

        @Override
        public ApiResponse<List<MerchantResponseYearlyTotalAmount>> findYearTotalAmountByApiKey(
                        MonthYearTotalAmountApiKey req) {
                String apiKey = req.getApiKey();
                int year = req.getYear();

                log.info("📊 Fetching yearly total merchant amounts for year: {} with apiKey: {}", year, apiKey);

                validateYear(req.getYear());

                Integer prevYear = year - 1;

                List<MerchantYearlyTotalAmount> yearlyTotals = merchantTotalAmountByApiKeyRepository
                                .findYearlyTotalAmountByApiKey(apiKey, year, prevYear);

                log.info("✅ Found {} yearly total amount records for year {} with apiKey {}",
                                yearlyTotals.size(), year, apiKey);

                List<MerchantResponseYearlyTotalAmount> response = yearlyTotals.stream()
                                .map(MerchantResponseYearlyTotalAmount::from)
                                .toList();

                return ApiResponse.<List<MerchantResponseYearlyTotalAmount>>builder()
                                .status("success")
                                .message("Yearly total merchant amounts fetched successfully")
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
