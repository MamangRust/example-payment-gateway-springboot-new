package com.sanedge.payment_gateway.service.impl.merchant.statsbyid;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.sanedge.payment_gateway.domain.requests.merchant.statsbyid.MonthYearAmountMerchant;
import com.sanedge.payment_gateway.domain.responses.api.ApiResponse;
import com.sanedge.payment_gateway.domain.responses.merchant.stats.amount.MerchantResponseMonthlyAmount;
import com.sanedge.payment_gateway.domain.responses.merchant.stats.amount.MerchantResponseYearlyAmount;
import com.sanedge.payment_gateway.models.merchants.MerchantMonthlyAmount;
import com.sanedge.payment_gateway.models.merchants.MerchantYearlyAmount;
import com.sanedge.payment_gateway.repository.merchants.statsbyid.MerchantAmountByIdRepository;
import com.sanedge.payment_gateway.service.merchant.stats.amount.MerchantAmountByIdService;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class MerchantAmountByIdImplService implements MerchantAmountByIdService {
        private MerchantAmountByIdRepository merchantAmountByIdRepository;

        @Autowired
        public MerchantAmountByIdImplService(MerchantAmountByIdRepository merchantAmountByIdRepository) {
                this.merchantAmountByIdRepository = merchantAmountByIdRepository;
        }

        @Override
        public ApiResponse<List<MerchantResponseMonthlyAmount>> findMonthAmountById(MonthYearAmountMerchant req) {
                Integer merchantId = req.getMerchantId();
                int year = req.getYear();

                log.info("📊 Fetching monthly merchant amounts for merchantId: {} and year: {}", merchantId, year);

                validateYear(req.getYear());

                List<MerchantMonthlyAmount> monthlyAmounts = merchantAmountByIdRepository
                                .findMonthlyAmountById(merchantId.longValue(), year);

                log.info("✅ Found {} monthly amount records for merchantId {} in year {}",
                                monthlyAmounts.size(), merchantId, year);

                List<MerchantResponseMonthlyAmount> response = monthlyAmounts.stream()
                                .map(MerchantResponseMonthlyAmount::from)
                                .toList();

                return ApiResponse.<List<MerchantResponseMonthlyAmount>>builder()
                                .status("success")
                                .message("Monthly merchant amounts fetched successfully by merchantId")
                                .data(response)
                                .build();
        }

        @Override
        public ApiResponse<List<MerchantResponseYearlyAmount>> findYearAmountById(MonthYearAmountMerchant req) {
                Integer merchantId = req.getMerchantId();
                int year = req.getYear();

                log.info("📊 Fetching yearly merchant amounts for merchantId: {} and year: {}", merchantId, year);

                validateYear(year);

                List<MerchantYearlyAmount> yearlyAmounts = merchantAmountByIdRepository
                                .findYearlyAmountById(merchantId.longValue(), year);

                log.info("✅ Found {} yearly amount records for merchantId {} in year {}",
                                yearlyAmounts.size(), merchantId, year);

                List<MerchantResponseYearlyAmount> response = yearlyAmounts.stream()
                                .map(MerchantResponseYearlyAmount::from)
                                .toList();

                return ApiResponse.<List<MerchantResponseYearlyAmount>>builder()
                                .status("success")
                                .message("Yearly merchant amounts fetched successfully by merchantId")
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
