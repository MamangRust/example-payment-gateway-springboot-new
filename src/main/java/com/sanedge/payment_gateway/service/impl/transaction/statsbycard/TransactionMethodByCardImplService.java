package com.sanedge.payment_gateway.service.impl.transaction.statsbycard;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.sanedge.payment_gateway.domain.requests.transaction.stats.MonthYearPaymentMethod;
import com.sanedge.payment_gateway.domain.responses.api.ApiResponse;
import com.sanedge.payment_gateway.domain.responses.transaction.stats.method.TransactionMonthMethodResponse;
import com.sanedge.payment_gateway.domain.responses.transaction.stats.method.TransactionYearMethodResponse;
import com.sanedge.payment_gateway.exception.ResourceNotFoundException;
import com.sanedge.payment_gateway.models.transaction.TransactionMonthMethod;
import com.sanedge.payment_gateway.models.transaction.TransactionYearMethod;
import com.sanedge.payment_gateway.repository.transaction.statsbycard.TransactionMethodByCardRepository;
import com.sanedge.payment_gateway.service.transaction.stats.method.TransactionMethodByCardService;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class TransactionMethodByCardImplService implements TransactionMethodByCardService {
    private TransactionMethodByCardRepository transactionMethodByCardRepository;

    @Autowired
    public TransactionMethodByCardImplService(TransactionMethodByCardRepository transactionMethodByCardRepository) {
        this.transactionMethodByCardRepository = transactionMethodByCardRepository;
    }

    @Override
    public ApiResponse<List<TransactionMonthMethodResponse>> findMonthlyMethod(MonthYearPaymentMethod req) {
        String cardNumber = req.getCardNumber();
        int year = req.getYear();

        log.info("📊 Fetching monthly transaction methods for cardNumber={}, year={}",
                cardNumber, year);

        validateYear(year);
        validateCardNumber(cardNumber);

        try {
            List<TransactionMonthMethod> methods = transactionMethodByCardRepository
                    .findMonthlyPaymentMethodsByCard(cardNumber, year);

            log.info(
                    "✅ Retrieved {} monthly treq.getCardNumber(), startOfYearransaction method records for cardNumber={}, year={}",
                    methods.size(), cardNumber, year);

            List<TransactionMonthMethodResponse> response = methods.stream()
                    .map(TransactionMonthMethodResponse::from)
                    .toList();

            return ApiResponse.<List<TransactionMonthMethodResponse>>builder()
                    .status("success")
                    .message("Monthly transaction methods by card retrieved successfully!")
                    .data(response)
                    .build();

        } catch (Exception e) {
            log.error("❌ Failed to fetch monthly transaction methods for cardNumber={}, year={}",
                    cardNumber, year, e);
            throw new ResourceNotFoundException("Failed to fetch monthly transaction methods by card", e);
        }
    }

    @Override
    public ApiResponse<List<TransactionYearMethodResponse>> findYearlyMethod(MonthYearPaymentMethod req) {
        String cardNumber = req.getCardNumber();
        int year = req.getYear();

        log.info("📊 Fetching yearly transaction methods for cardNumber={}, until year={}",
                cardNumber, year);

        validateYear(year);
        validateCardNumber(cardNumber);

        try {
            List<TransactionYearMethod> methods = transactionMethodByCardRepository
                    .findYearlyPaymentMethodsByCard(cardNumber, year);

            log.info("✅ Retrieved {} yearly transaction method records for cardNumber={}, until year={}",
                    methods.size(), cardNumber, year);

            List<TransactionYearMethodResponse> response = methods.stream()
                    .map(TransactionYearMethodResponse::from)
                    .toList();

            return ApiResponse.<List<TransactionYearMethodResponse>>builder()
                    .status("success")
                    .message("Yearly transaction methods by card retrieved successfully!")
                    .data(response)
                    .build();

        } catch (Exception e) {
            log.error("❌ Failed to fetch yearly transaction methods for cardNumber={}, until year={}",
                    cardNumber, year, e);
            throw new ResourceNotFoundException("Failed to fetch yearly transaction methods by card", e);
        }
    }

    private void validateYear(Integer year) {
        if (year == null || year < 1 || year > 9999) {
            log.error("❌ Invalid year: {}", year);
            throw new IllegalArgumentException("Invalid year");
        }
    }

    private void validateCardNumber(String cardNumber) {
        if (cardNumber == null || cardNumber.isBlank()) {
            log.error("❌ Card number is null or empty");
            throw new IllegalArgumentException("Card number cannot be null or empty");
        }
    }
}
