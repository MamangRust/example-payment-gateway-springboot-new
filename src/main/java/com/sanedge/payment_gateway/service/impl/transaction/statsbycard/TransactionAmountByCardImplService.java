package com.sanedge.payment_gateway.service.impl.transaction.statsbycard;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.sanedge.payment_gateway.domain.requests.transaction.stats.MonthYearPaymentMethod;
import com.sanedge.payment_gateway.domain.responses.api.ApiResponse;
import com.sanedge.payment_gateway.domain.responses.transaction.stats.amount.TransactionMonthAmountResponse;
import com.sanedge.payment_gateway.domain.responses.transaction.stats.amount.TransactionYearlyAmountResponse;
import com.sanedge.payment_gateway.exception.ResourceNotFoundException;
import com.sanedge.payment_gateway.models.transaction.TransactionMonthAmount;
import com.sanedge.payment_gateway.models.transaction.TransactionYearAmount;
import com.sanedge.payment_gateway.repository.transaction.statsbycard.TransactionAmountByCardRepository;
import com.sanedge.payment_gateway.service.transaction.stats.amount.TransactionAmountByCardService;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class TransactionAmountByCardImplService implements TransactionAmountByCardService {
    private TransactionAmountByCardRepository transactionAmountByCardRepository;

    @Autowired
    public TransactionAmountByCardImplService(TransactionAmountByCardRepository transactionAmountByCardRepository) {
        this.transactionAmountByCardRepository = transactionAmountByCardRepository;
    }

    @Override
    public ApiResponse<List<TransactionMonthAmountResponse>> findMonthlyAmounts(MonthYearPaymentMethod req) {
        String cardNumber = req.getCardNumber();
        int year = req.getYear();

        log.info("📊 Fetching monthly transaction amounts for cardNumber={}, year={}",
                cardNumber, year);

        validateYear(year);
        validateCardNumber(cardNumber);

        try {

            List<TransactionMonthAmount> amounts = transactionAmountByCardRepository
                    .findMonthlyAmountsByCard(cardNumber, year);

            log.info("✅ Retrieved {} monthly transaction amount records for cardNumber={}, year={}",
                    amounts.size(), cardNumber, year);

            List<TransactionMonthAmountResponse> response = amounts.stream()
                    .map(TransactionMonthAmountResponse::from)
                    .toList();

            return ApiResponse.<List<TransactionMonthAmountResponse>>builder()
                    .status("success")
                    .message("Monthly transaction amounts by card retrieved successfully!")
                    .data(response)
                    .build();

        } catch (Exception e) {
            log.error("❌ Failed to fetch monthly transaction amounts for cardNumber={}, year={}",
                    cardNumber, year, e);
            throw new ResourceNotFoundException("Failed to fetch monthly transaction amounts by card", e);
        }
    }

    @Override
    public ApiResponse<List<TransactionYearlyAmountResponse>> findYearlyAmounts(MonthYearPaymentMethod req) {
        String cardNumber = req.getCardNumber();
        int year = req.getYear();

        log.info("📊 Fetching yearly transaction amounts for cardNumber={}, until year={}",
                cardNumber, year);

        validateYear(year);
        validateCardNumber(cardNumber);

        try {
            List<TransactionYearAmount> amounts = transactionAmountByCardRepository
                    .findYearlyAmountsByCard(cardNumber, year);

            log.info("✅ Retrieved {} yearly transaction amount records for cardNumber={}, until year={}",
                    amounts.size(), cardNumber, year);

            List<TransactionYearlyAmountResponse> response = amounts.stream()
                    .map(TransactionYearlyAmountResponse::from)
                    .toList();

            return ApiResponse.<List<TransactionYearlyAmountResponse>>builder()
                    .status("success")
                    .message("Yearly transaction amounts by card retrieved successfully!")
                    .data(response)
                    .build();

        } catch (Exception e) {
            log.error("❌ Failed to fetch yearly transaction amounts for cardNumber={}, until year={}",
                    req.getCardNumber(), req.getYear(), e);
            throw new ResourceNotFoundException("Failed to fetch yearly transaction amounts by card", e);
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
