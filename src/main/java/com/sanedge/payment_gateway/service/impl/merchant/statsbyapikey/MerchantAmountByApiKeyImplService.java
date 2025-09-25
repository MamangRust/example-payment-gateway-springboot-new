package com.sanedge.payment_gateway.service.impl.merchant.statsbyapikey;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.sanedge.payment_gateway.domain.requests.merchant.statsbyapikey.MonthYearAmountApiKey;
import com.sanedge.payment_gateway.domain.responses.api.ApiResponse;
import com.sanedge.payment_gateway.domain.responses.merchant.stats.amount.MerchantResponseMonthlyAmount;
import com.sanedge.payment_gateway.domain.responses.merchant.stats.amount.MerchantResponseYearlyAmount;
import com.sanedge.payment_gateway.models.merchants.MerchantMonthlyAmount;
import com.sanedge.payment_gateway.models.merchants.MerchantYearlyAmount;
import com.sanedge.payment_gateway.repository.merchants.statsbyapikey.MerchantAmountByApiKeyRepository;
import com.sanedge.payment_gateway.service.merchant.stats.amount.MerchantAmountByApiKeyService;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class MerchantAmountByApiKeyImplService implements MerchantAmountByApiKeyService {
        private MerchantAmountByApiKeyRepository merchantAmountByApiKeyRepository;

        @Autowired
        public MerchantAmountByApiKeyImplService(MerchantAmountByApiKeyRepository merchantAmountByApiKeyRepository) {
                this.merchantAmountByApiKeyRepository = merchantAmountByApiKeyRepository;
        }

        @Override
        public ApiResponse<List<MerchantResponseMonthlyAmount>> findMonthAmountByApiKey(MonthYearAmountApiKey req) {
                String apiKey = req.getApiKey();
                int year = req.getYear();

                log.info("📊 Fetching monthly merchant amounts for year: {} with apiKey: {}", year, apiKey);

                validateYear(year);

                List<MerchantMonthlyAmount> monthlyAmounts = merchantAmountByApiKeyRepository.findMonthlyAmountByApiKey(
                                apiKey, year);

                log.info("✅ Found {} monthly amount records for year {} with apiKey {}",
                                monthlyAmounts.size(), year, apiKey);

                List<MerchantResponseMonthlyAmount> response = monthlyAmounts.stream()
                                .map(MerchantResponseMonthlyAmount::from)
                                .toList();

                return ApiResponse.<List<MerchantResponseMonthlyAmount>>builder()
                                .status("success")
                                .message("Monthly merchant amounts fetched successfully")
                                .data(response)
                                .build();
        }

        @Override
        public ApiResponse<List<MerchantResponseYearlyAmount>> findYearAmountByApiKey(MonthYearAmountApiKey req) {
                String apiKey = req.getApiKey();
                int year = req.getYear();

                log.info("📊 Fetching yearly merchant amounts for year: {} with apiKey: {}", year, apiKey);

                validateYear(year);

                List<MerchantYearlyAmount> yearlyAmounts = merchantAmountByApiKeyRepository
                                .findYearlyAmountByApiKey(apiKey, year);

                log.info("✅ Found {} yearly amount records for year {} with apiKey {}",
                                yearlyAmounts.size(), apiKey, year);

                List<MerchantResponseYearlyAmount> response = yearlyAmounts.stream()
                                .map(MerchantResponseYearlyAmount::from)
                                .toList();

                return ApiResponse.<List<MerchantResponseYearlyAmount>>builder()
                                .status("success")
                                .message("Yearly merchant amounts fetched successfully")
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
