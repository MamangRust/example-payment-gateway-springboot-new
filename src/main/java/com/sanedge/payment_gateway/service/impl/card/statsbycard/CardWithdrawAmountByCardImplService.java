package com.sanedge.payment_gateway.service.impl.card.statsbycard;

import java.time.LocalDate;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.sanedge.payment_gateway.domain.requests.card.MonthYearCardNumberCard;
import com.sanedge.payment_gateway.domain.responses.api.ApiResponse;
import com.sanedge.payment_gateway.domain.responses.card.stats.amount.CardResponseMonthAmount;
import com.sanedge.payment_gateway.domain.responses.card.stats.amount.CardResponseYearAmount;
import com.sanedge.payment_gateway.exception.ResourceNotFoundException;
import com.sanedge.payment_gateway.models.card.CardMonthAmount;
import com.sanedge.payment_gateway.models.card.CardYearAmount;
import com.sanedge.payment_gateway.repository.card.statsbycard.CardWithdrawAmountByCardRepository;
import com.sanedge.payment_gateway.service.card.stats.withdraw.CardWithdrawAmountByCardService;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class CardWithdrawAmountByCardImplService implements CardWithdrawAmountByCardService {
    private CardWithdrawAmountByCardRepository cardWithdrawAmountByCardRepository;

    @Autowired
    public CardWithdrawAmountByCardImplService(CardWithdrawAmountByCardRepository cardWithdrawAmountByCardRepository) {
        this.cardWithdrawAmountByCardRepository = cardWithdrawAmountByCardRepository;
    }

    @Override
    public ApiResponse<List<CardResponseMonthAmount>> findMonthAmountByCard(MonthYearCardNumberCard req) {
        log.info("📊 Fetching monthly withdraw amount for card={} year={}", req.getCardNumber(), req.getYear());
        LocalDate yearDate = LocalDate.of(req.getYear(), 1, 1);

        try {
            List<CardMonthAmount> amounts = cardWithdrawAmountByCardRepository.getMonthlyWithdrawAmountByCard(
                    req.getCardNumber(),
                    yearDate);
            List<CardResponseMonthAmount> response = amounts.stream().map(CardResponseMonthAmount::from).toList();

            log.info("✅ Retrieved {} monthly withdraw records", response.size());

            return ApiResponse.<List<CardResponseMonthAmount>>builder()
                    .status("success")
                    .message("✅ Monthly withdraw amounts retrieved successfully!")
                    .data(response)
                    .build();
        } catch (Exception e) {
            log.error("❌ Failed to fetch monthly withdraw amounts", e);
            throw new ResourceNotFoundException("Failed to fetch monthly withdraw amounts", e);
        }
    }

    @Override
    public ApiResponse<List<CardResponseYearAmount>> findYearAmountByCard(MonthYearCardNumberCard req) {
        log.info("📊 Fetching yearly withdraw amount for card={} year={}", req.getCardNumber(), req.getYear());

        try {
            List<CardYearAmount> amounts = cardWithdrawAmountByCardRepository.getYearlyWithdrawAmountByCard(
                    req.getCardNumber(),
                    req.getYear());
            List<CardResponseYearAmount> response = amounts.stream().map(CardResponseYearAmount::from).toList();

            log.info("✅ Retrieved {} yearly withdraw records", response.size());

            return ApiResponse.<List<CardResponseYearAmount>>builder()
                    .status("success")
                    .message("✅ Yearly withdraw amounts retrieved successfully!")
                    .data(response)
                    .build();
        } catch (Exception e) {
            log.error("❌ Failed to fetch yearly withdraw amounts", e);
            throw new ResourceNotFoundException("Failed to fetch yearly withdraw amounts", e);
        }
    }
}
