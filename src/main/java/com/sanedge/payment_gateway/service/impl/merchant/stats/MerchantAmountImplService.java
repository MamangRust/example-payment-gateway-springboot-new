package com.sanedge.payment_gateway.service.impl.merchant.stats;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.sanedge.payment_gateway.domain.responses.api.ApiResponse;
import com.sanedge.payment_gateway.domain.responses.merchant.stats.amount.MerchantResponseMonthlyAmount;
import com.sanedge.payment_gateway.domain.responses.merchant.stats.amount.MerchantResponseYearlyAmount;
import com.sanedge.payment_gateway.models.merchants.MerchantMonthlyAmount;
import com.sanedge.payment_gateway.models.merchants.MerchantYearlyAmount;
import com.sanedge.payment_gateway.repository.merchants.stats.MerchantAmountRepository;
import com.sanedge.payment_gateway.service.merchant.stats.amount.MerchantAmountService;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class MerchantAmountImplService implements MerchantAmountService {
    private MerchantAmountRepository merchantAmountRepository;

    @Autowired
    public MerchantAmountImplService(MerchantAmountRepository merchantAmountRepository) {
        this.merchantAmountRepository = merchantAmountRepository;
    }

    @Override
    public ApiResponse<List<MerchantResponseMonthlyAmount>> findMonthAmount(Integer year) {
        log.info("📊 Fetching monthly merchant amounts for year: {}", year);

        validateYear(year);

        List<MerchantMonthlyAmount> monthlyAmounts = merchantAmountRepository.findMonthlyAmount(year);

        log.info("✅ Found {} monthly amount records for year {}", monthlyAmounts.size(), year);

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
    public ApiResponse<List<MerchantResponseYearlyAmount>> findYearAmount(Integer year) {
        log.info("📊 Fetching yearly merchant amounts for year: {}", year);

        validateYear(year);

        List<MerchantYearlyAmount> yearlyAmounts = merchantAmountRepository.findYearlyAmount(year);

        log.info("✅ Found {} yearly amount records for year {}", yearlyAmounts.size(), year);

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
