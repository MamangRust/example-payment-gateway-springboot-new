package com.sanedge.payment_gateway.service.impl.merchant.stats;

import java.time.LocalDate;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.sanedge.payment_gateway.domain.responses.api.ApiResponse;
import com.sanedge.payment_gateway.domain.responses.merchant.stats.total_amount.MerchantResponseMonthlyTotalAmount;
import com.sanedge.payment_gateway.domain.responses.merchant.stats.total_amount.MerchantResponseYearlyTotalAmount;
import com.sanedge.payment_gateway.models.merchants.MerchantMonthlyTotalAmount;
import com.sanedge.payment_gateway.models.merchants.MerchantYearlyTotalAmount;
import com.sanedge.payment_gateway.repository.merchants.stats.MerchantTotalAmountRepository;
import com.sanedge.payment_gateway.service.merchant.stats.totalamount.MerchantTotalAmountService;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class MerchantTotalAmountImplService implements MerchantTotalAmountService {
    private MerchantTotalAmountRepository merchantTotalAmountRepository;

    @Autowired
    public MerchantTotalAmountImplService(MerchantTotalAmountRepository merchantTotalAmountRepository) {
        this.merchantTotalAmountRepository = merchantTotalAmountRepository;
    }

    @Override
    public ApiResponse<List<MerchantResponseMonthlyTotalAmount>> findMonthTotalAmount(Integer year) {
        log.info("📊 Fetching monthly total merchant amounts for year: {}", year);

        validateYear(year);

        LocalDate yearDate = LocalDate.of(year, 1, 1);

        List<MerchantMonthlyTotalAmount> monthlyTotals = merchantTotalAmountRepository.findMonthlyTotalAmount(yearDate);

        log.info("✅ Found {} monthly total amount records for year {}", monthlyTotals.size(), year);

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
    public ApiResponse<List<MerchantResponseYearlyTotalAmount>> findYearTotalAmount(Integer year) {
        log.info("📊 Fetching yearly total merchant amounts for year: {}", year);

        validateYear(year);

        Integer prevYear = year - 1;

        List<MerchantYearlyTotalAmount> yearlyTotals = merchantTotalAmountRepository.findYearlyTotalAmount(year,
                prevYear);

        log.info("✅ Found {} yearly total amount records for year {}", yearlyTotals.size(), year);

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
