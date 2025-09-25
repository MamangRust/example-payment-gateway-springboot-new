package com.sanedge.payment_gateway.service.impl.merchant.statsbyapikey;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.sanedge.payment_gateway.domain.requests.merchant.statsbyapikey.MonthYearPaymentMethodApiKey;
import com.sanedge.payment_gateway.domain.responses.api.ApiResponse;
import com.sanedge.payment_gateway.domain.responses.merchant.stats.method.MerchantResponseMonthlyPaymentMethod;
import com.sanedge.payment_gateway.domain.responses.merchant.stats.method.MerchantResponseYearlyPaymentMethod;
import com.sanedge.payment_gateway.models.merchants.MerchantMonthlyPaymentMethod;
import com.sanedge.payment_gateway.models.merchants.MerchantYearlyPaymentMethod;
import com.sanedge.payment_gateway.repository.merchants.statsbyapikey.MerchantMethodByApiKeyRepository;
import com.sanedge.payment_gateway.service.merchant.stats.method.MerchantMethodByApiKeyService;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class MerchantMethodByApiKeyImplService implements MerchantMethodByApiKeyService {
        private MerchantMethodByApiKeyRepository merchantMethodByApiKeyRepository;

        @Autowired
        public MerchantMethodByApiKeyImplService(MerchantMethodByApiKeyRepository merchantMethodByApiKeyRepository) {
                this.merchantMethodByApiKeyRepository = merchantMethodByApiKeyRepository;
        }

        @Override
        public ApiResponse<List<MerchantResponseMonthlyPaymentMethod>> findMonthMethod(
                        MonthYearPaymentMethodApiKey req) {
                String apiKey = req.getApiKey();
                int year = req.getYear();

                log.info("📊 Fetching monthly payment method stats for year: {} with apiKey: {}", year, apiKey);

                validateYear(year);

                List<MerchantMonthlyPaymentMethod> monthlyMethods = merchantMethodByApiKeyRepository
                                .findMonthlyPaymentMethodsByApiKey(apiKey, year);

                log.info("✅ Found {} monthly payment method records for year {} with apiKey {}",
                                monthlyMethods.size(), apiKey, year);

                List<MerchantResponseMonthlyPaymentMethod> response = monthlyMethods.stream()
                                .map(MerchantResponseMonthlyPaymentMethod::from)
                                .toList();

                return ApiResponse.<List<MerchantResponseMonthlyPaymentMethod>>builder()
                                .status("success")
                                .message("Monthly merchant payment methods fetched successfully")
                                .data(response)
                                .build();
        }

        @Override
        public ApiResponse<List<MerchantResponseYearlyPaymentMethod>> findYearMethod(MonthYearPaymentMethodApiKey req) {
                String apiKey = req.getApiKey();
                int year = req.getYear();

                log.info("📊 Fetching yearly payment method stats for year: {} with apiKey: {}", year, apiKey);

                validateYear(year);

                List<MerchantYearlyPaymentMethod> yearlyMethods = merchantMethodByApiKeyRepository
                                .findYearlyPaymentMethodsByApiKey(apiKey, year);

                log.info("✅ Found {} yearly payment method records for year {} with apiKey {}",
                                yearlyMethods.size(), apiKey, year);

                List<MerchantResponseYearlyPaymentMethod> response = yearlyMethods.stream()
                                .map(MerchantResponseYearlyPaymentMethod::from)
                                .toList();

                return ApiResponse.<List<MerchantResponseYearlyPaymentMethod>>builder()
                                .status("success")
                                .message("Yearly merchant payment methods fetched successfully")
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
