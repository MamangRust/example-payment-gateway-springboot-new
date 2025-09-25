package com.sanedge.payment_gateway.service.impl.topup.statsbycard;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.sanedge.payment_gateway.domain.requests.topup.stats.YearMonthMethod;
import com.sanedge.payment_gateway.domain.responses.api.ApiResponse;
import com.sanedge.payment_gateway.domain.responses.topup.stats.method.TopupMonthMethodResponse;
import com.sanedge.payment_gateway.domain.responses.topup.stats.method.TopupYearlyMethodResponse;
import com.sanedge.payment_gateway.exception.ResourceNotFoundException;
import com.sanedge.payment_gateway.models.topup.TopupMonthMethod;
import com.sanedge.payment_gateway.models.topup.TopupYearMethod;
import com.sanedge.payment_gateway.repository.topup.statsbycard.TopupMethodByCardRepository;
import com.sanedge.payment_gateway.service.topup.stats.method.TopupMethodByCardService;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class TopupMethodByCardImplService implements TopupMethodByCardService {
    private TopupMethodByCardRepository topupMethodByCardRepository;

    @Autowired
    public TopupMethodByCardImplService(TopupMethodByCardRepository topupMethodByCardRepository) {
        this.topupMethodByCardRepository = topupMethodByCardRepository;
    }

    @Override
    public ApiResponse<List<TopupMonthMethodResponse>> findMonthlyMethods(YearMonthMethod req) {
        String cardNumber = req.getCardNumber();
        int year = req.getYear();
        log.info("📊 Fetching monthly topup methods for card={} year={}", cardNumber, year);

        validateCard(cardNumber);
        validateYear(year);

        try {
            List<TopupMonthMethod> monthlyMethods = topupMethodByCardRepository.findMonthlyTopupMethodsByCard(
                    cardNumber,
                    year);

            log.info("✅ Retrieved {} monthly topup methods for card={} year={}", monthlyMethods.size(), cardNumber,
                    year);

            List<TopupMonthMethodResponse> response = monthlyMethods.stream()
                    .map(TopupMonthMethodResponse::from)
                    .toList();

            return ApiResponse.<List<TopupMonthMethodResponse>>builder()
                    .status("success")
                    .message("Monthly topup methods retrieved successfully!")
                    .data(response)
                    .build();
        } catch (Exception e) {
            log.error("❌ Failed to fetch monthly topup methods for card={} year={}", cardNumber, year, e);
            throw new ResourceNotFoundException("Failed to fetch monthly topup methods", e);
        }
    }

    @Override
    public ApiResponse<List<TopupYearlyMethodResponse>> findYearlyMethods(YearMonthMethod req) {
        String cardNumber = req.getCardNumber();
        int year = req.getYear();
        log.info("📊 Fetching yearly topup methods for card={} until year={}", cardNumber, year);

        validateCard(cardNumber);
        validateYear(year);

        try {
            List<TopupYearMethod> yearlyMethods = topupMethodByCardRepository
                    .findYearlyTopupMethodsByCardId(cardNumber, year);

            log.info("✅ Retrieved {} yearly topup methods for card={} until year={}", yearlyMethods.size(), cardNumber,
                    year);

            List<TopupYearlyMethodResponse> response = yearlyMethods.stream()
                    .map(TopupYearlyMethodResponse::from)
                    .toList();

            return ApiResponse.<List<TopupYearlyMethodResponse>>builder()
                    .status("success")
                    .message("Yearly topup methods retrieved successfully!")
                    .data(response)
                    .build();
        } catch (Exception e) {
            log.error("❌ Failed to fetch yearly topup methods for card={} until year={}", cardNumber, year, e);
            throw new ResourceNotFoundException("Failed to fetch yearly topup methods", e);
        }
    }

    private void validateCard(String cardNumber) {
        if (cardNumber == null || cardNumber.isEmpty()) {
            log.error("❌ Card number is required");
            throw new IllegalArgumentException("Card number is required");
        }
    }

    private void validateYear(Integer year) {
        if (year == null || year < 1 || year > 9999) {
            log.error("❌ Invalid year: {}", year);
            throw new IllegalArgumentException("Invalid year");
        }
    }
}
