package com.sanedge.payment_gateway.service.impl.topup.stats;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.sanedge.payment_gateway.domain.responses.api.ApiResponse;
import com.sanedge.payment_gateway.domain.responses.topup.stats.method.TopupMonthMethodResponse;
import com.sanedge.payment_gateway.domain.responses.topup.stats.method.TopupYearlyMethodResponse;
import com.sanedge.payment_gateway.exception.ResourceNotFoundException;
import com.sanedge.payment_gateway.models.topup.TopupMonthMethod;
import com.sanedge.payment_gateway.models.topup.TopupYearMethod;
import com.sanedge.payment_gateway.repository.topup.stats.TopupMethodRepository;
import com.sanedge.payment_gateway.service.topup.stats.method.TopupMethodService;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class TopupMethodImplService implements TopupMethodService {
    private TopupMethodRepository topupMethodRepository;

    @Autowired
    public TopupMethodImplService(TopupMethodRepository topupMethodRepository) {
        this.topupMethodRepository = topupMethodRepository;
    }

    @Override
    public ApiResponse<List<TopupMonthMethodResponse>> findMonthlyMethods(Integer year) {
        log.info("📊 Fetching monthly topup methods stats for year={}", year);

        validateYear(year);

        try {

            List<TopupMonthMethod> monthlyMethods = topupMethodRepository.findMonthlyTopupMethods(year);

            log.info("✅ Retrieved {} monthly topup method records for year={}", monthlyMethods.size(), year);

            List<TopupMonthMethodResponse> response = monthlyMethods.stream()
                    .map(TopupMonthMethodResponse::from)
                    .toList();

            return ApiResponse.<List<TopupMonthMethodResponse>>builder()
                    .status("success")
                    .message("Monthly topup methods retrieved successfully!")
                    .data(response)
                    .build();
        } catch (Exception e) {
            log.error("❌ Failed to fetch monthly topup methods for year={}", year, e);
            throw new ResourceNotFoundException("Failed to fetch monthly topup methods", e);
        }
    }

    @Override
    public ApiResponse<List<TopupYearlyMethodResponse>> findYearlyMethods(Integer year) {
        log.info("📊 Fetching yearly topup methods stats until year={}", year);

        validateYear(year);

        try {
            List<TopupYearMethod> yearlyMethods = topupMethodRepository.findYearlyTopupMethods(year);

            log.info("✅ Retrieved {} yearly topup method records until year={}", yearlyMethods.size(), year);

            List<TopupYearlyMethodResponse> response = yearlyMethods.stream()
                    .map(TopupYearlyMethodResponse::from)
                    .toList();

            return ApiResponse.<List<TopupYearlyMethodResponse>>builder()
                    .status("success")
                    .message("Yearly topup methods retrieved successfully!")
                    .data(response)
                    .build();
        } catch (Exception e) {
            log.error("❌ Failed to fetch yearly topup methods until year={}", year, e);
            throw new ResourceNotFoundException("Failed to fetch yearly topup methods", e);
        }
    }

    private void validateYear(Integer year) {
        if (year == null || year < 1 || year > 9999) {
            log.error("❌ Invalid year: {}", year);
            throw new IllegalArgumentException("Invalid year");
        }
    }
}
