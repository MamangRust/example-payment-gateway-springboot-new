package com.sanedge.payment_gateway.service.impl.merchant.stats;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.sanedge.payment_gateway.domain.responses.api.ApiResponse;
import com.sanedge.payment_gateway.domain.responses.merchant.stats.method.MerchantResponseMonthlyPaymentMethod;
import com.sanedge.payment_gateway.domain.responses.merchant.stats.method.MerchantResponseYearlyPaymentMethod;
import com.sanedge.payment_gateway.models.merchants.MerchantMonthlyPaymentMethod;
import com.sanedge.payment_gateway.models.merchants.MerchantYearlyPaymentMethod;
import com.sanedge.payment_gateway.repository.merchants.stats.MerchantMethodRepository;
import com.sanedge.payment_gateway.service.merchant.stats.method.MerchantMethodService;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class MerchantMethodImplService implements MerchantMethodService {
    private MerchantMethodRepository merchantMethodRepository;

    @Autowired
    public MerchantMethodImplService(MerchantMethodRepository merchantMethodRepository) {
        this.merchantMethodRepository = merchantMethodRepository;
    }

    @Override
    public ApiResponse<List<MerchantResponseMonthlyPaymentMethod>> findMonthMethod(Integer year) {
        log.info("📊 Fetching monthly payment method stats for year: {}", year);

        validateYear(year);

        List<MerchantMonthlyPaymentMethod> monthlyMethods = merchantMethodRepository.findMonthlyPaymentMethods(year);

        log.info("✅ Found {} monthly payment method records for year {}", monthlyMethods.size(), year);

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
    public ApiResponse<List<MerchantResponseYearlyPaymentMethod>> findYearMethod(Integer year) {
        log.info("📊 Fetching yearly payment method stats for year: {}", year);

        validateYear(year);

        List<MerchantYearlyPaymentMethod> yearlyMethods = merchantMethodRepository.findYearlyPaymentMethods(year);

        log.info("✅ Found {} yearly payment method records for year {}", yearlyMethods.size(), year);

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
