package com.sanedge.payment_gateway.service.impl.withdraw.statsbycard;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.sanedge.payment_gateway.domain.requests.withdraws.statsbycard.YearMonthCardNumber;
import com.sanedge.payment_gateway.domain.responses.api.ApiResponse;
import com.sanedge.payment_gateway.domain.responses.withdraw.stats.amount.WithdrawMonthlyAmountResponse;
import com.sanedge.payment_gateway.domain.responses.withdraw.stats.amount.WithdrawYearlyAmountResponse;
import com.sanedge.payment_gateway.exception.ResourceNotFoundException;
import com.sanedge.payment_gateway.models.withdraw.WithdrawMonthlyAmount;
import com.sanedge.payment_gateway.models.withdraw.WithdrawYearlyAmount;
import com.sanedge.payment_gateway.repository.withdraw.statsbycard.WithdrawAmountByCardRepository;
import com.sanedge.payment_gateway.service.withdraw.stats.amount.WithdrawAmountByCardService;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class WithdrawAmountByCardImplService implements WithdrawAmountByCardService {
        private WithdrawAmountByCardRepository withdrawAmountByCardRepository;

        @Autowired
        public WithdrawAmountByCardImplService(WithdrawAmountByCardRepository withdrawAmountByCardRepository) {
                this.withdrawAmountByCardRepository = withdrawAmountByCardRepository;
        }

        @Override
        public ApiResponse<List<WithdrawMonthlyAmountResponse>> findMonthlyByCardNumber(YearMonthCardNumber req) {
                String cardNumber = req.getCardNumber();
                int year = req.getYear();

                log.info("📊 Fetching monthly withdraw amounts for card={} in year={}", cardNumber, year);

                validateYear(year);
                validateCardNumber(cardNumber);

                try {
                        List<WithdrawMonthlyAmount> amounts = withdrawAmountByCardRepository
                                        .findMonthlyWithdrawsByCard(cardNumber, year);

                        log.info("✅ Retrieved {} monthly withdraw amount records for card={} year={}",
                                        amounts.size(), cardNumber, year);

                        List<WithdrawMonthlyAmountResponse> response = amounts.stream()
                                        .map(WithdrawMonthlyAmountResponse::from)
                                        .toList();

                        return ApiResponse.<List<WithdrawMonthlyAmountResponse>>builder()
                                        .status("success")
                                        .message("Monthly withdraw amounts by card retrieved successfully!")
                                        .data(response)
                                        .build();

                } catch (Exception e) {
                        log.error("❌ Failed to fetch monthly withdraw amounts for card={} year={}", cardNumber, year,
                                        e);
                        throw new ResourceNotFoundException("Failed to fetch monthly withdraw amounts by card", e);
                }
        }

        @Override
        public ApiResponse<List<WithdrawYearlyAmountResponse>> findYearlyByCardNumber(YearMonthCardNumber req) {
                String cardNumber = req.getCardNumber();
                int year = req.getYear();

                log.info("📊 Fetching yearly withdraw amounts for card={} until year={}", cardNumber, year);

                validateYear(year);
                validateCardNumber(cardNumber);

                try {
                        List<WithdrawYearlyAmount> amounts = withdrawAmountByCardRepository
                                        .findYearlyWithdrawsByCard(cardNumber, year);

                        log.info("✅ Retrieved {} yearly withdraw amount records for card={} year={}",
                                        amounts.size(), cardNumber, year);

                        List<WithdrawYearlyAmountResponse> response = amounts.stream()
                                        .map(WithdrawYearlyAmountResponse::from)
                                        .toList();

                        return ApiResponse.<List<WithdrawYearlyAmountResponse>>builder()
                                        .status("success")
                                        .message("Yearly withdraw amounts by card retrieved successfully!")
                                        .data(response)
                                        .build();

                } catch (Exception e) {
                        log.error("❌ Failed to fetch yearly withdraw amounts for card={} year={}", cardNumber, year, e);
                        throw new ResourceNotFoundException("Failed to fetch yearly withdraw amounts by card", e);
                }
        }

        private void validateYear(Integer year) {
                if (year < 1 || year > 9999) {
                        throw new IllegalArgumentException("Invalid year");
                }
        }

        private void validateCardNumber(String cardNumber) {
                if (cardNumber == null || cardNumber.isBlank()) {
                        throw new IllegalArgumentException("Card number must not be null or blank");
                }
        }
}
