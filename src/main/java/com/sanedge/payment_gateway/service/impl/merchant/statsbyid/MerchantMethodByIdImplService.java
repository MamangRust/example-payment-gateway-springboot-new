package com.sanedge.payment_gateway.service.impl.merchant.statsbyid;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.sanedge.payment_gateway.domain.requests.merchant.statsbyid.MonthYearPaymentMethodMerchant;
import com.sanedge.payment_gateway.domain.responses.api.ApiResponse;
import com.sanedge.payment_gateway.domain.responses.merchant.stats.method.MerchantResponseMonthlyPaymentMethod;
import com.sanedge.payment_gateway.domain.responses.merchant.stats.method.MerchantResponseYearlyPaymentMethod;
import com.sanedge.payment_gateway.models.merchants.MerchantMonthlyPaymentMethod;
import com.sanedge.payment_gateway.models.merchants.MerchantYearlyPaymentMethod;
import com.sanedge.payment_gateway.repository.merchants.statsbyid.MerchantMethodByIdRepository;
import com.sanedge.payment_gateway.service.merchant.stats.method.MerchantMethodByIdService;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class MerchantMethodByIdImplService implements MerchantMethodByIdService {
        private MerchantMethodByIdRepository merchantMethodByIdRepository;

        @Autowired
        public MerchantMethodByIdImplService(MerchantMethodByIdRepository merchantMethodByIdRepository) {
                this.merchantMethodByIdRepository = merchantMethodByIdRepository;
        }

        @Override
        public ApiResponse<List<MerchantResponseMonthlyPaymentMethod>> findMonthMethodById(
                        MonthYearPaymentMethodMerchant req) {
                Integer merchantId = req.getMerchantId();
                int year = req.getYear();

                log.info("📊 Fetching monthly payment method stats for merchantId: {} and year: {}",
                                merchantId, year);

                validateYear(req.getYear());

                List<MerchantMonthlyPaymentMethod> monthlyMethods = merchantMethodByIdRepository
                                .findMonthlyPaymentMethodsById(merchantId.longValue(), year);

                log.info("✅ Found {} monthly payment method records for merchantId {} in year {}",
                                monthlyMethods.size(), merchantId, year);

                List<MerchantResponseMonthlyPaymentMethod> response = monthlyMethods.stream()
                                .map(MerchantResponseMonthlyPaymentMethod::from)
                                .toList();

                return ApiResponse.<List<MerchantResponseMonthlyPaymentMethod>>builder()
                                .status("success")
                                .message("Monthly merchant payment methods fetched successfully by merchantId")
                                .data(response)
                                .build();
        }

        @Override
        public ApiResponse<List<MerchantResponseYearlyPaymentMethod>> findYearMethodById(
                        MonthYearPaymentMethodMerchant req) {
                Integer merchantId = req.getMerchantId();
                int year = req.getYear();

                log.info("📊 Fetching yearly payment method stats for merchantId: {} and year: {}",
                                merchantId, year);

                validateYear(req.getYear());

                List<MerchantYearlyPaymentMethod> yearlyMethods = merchantMethodByIdRepository
                                .findYearlyPaymentMethodsById(merchantId.longValue(), year);

                log.info("✅ Found {} yearly payment method records for merchantId {} in year {}",
                                yearlyMethods.size(), merchantId, year);

                List<MerchantResponseYearlyPaymentMethod> response = yearlyMethods.stream()
                                .map(MerchantResponseYearlyPaymentMethod::from)
                                .toList();

                return ApiResponse.<List<MerchantResponseYearlyPaymentMethod>>builder()
                                .status("success")
                                .message("Yearly merchant payment methods fetched successfully by merchantId")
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
