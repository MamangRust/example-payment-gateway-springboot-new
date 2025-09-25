package com.sanedge.payment_gateway.controllers;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.sanedge.payment_gateway.domain.requests.card.CreateCardRequest;
import com.sanedge.payment_gateway.domain.requests.card.FindAllCards;
import com.sanedge.payment_gateway.domain.requests.card.MonthYearCardNumberCard;
import com.sanedge.payment_gateway.domain.requests.card.UpdateCardRequest;
import com.sanedge.payment_gateway.domain.responses.api.ApiResponse;
import com.sanedge.payment_gateway.domain.responses.api.ApiResponsePagination;
import com.sanedge.payment_gateway.domain.responses.card.CardResponse;
import com.sanedge.payment_gateway.domain.responses.card.CardResponseDeleteAt;
import com.sanedge.payment_gateway.domain.responses.card.dashboard.CardDashboard;
import com.sanedge.payment_gateway.domain.responses.card.dashboard.CardDashboardCard;
import com.sanedge.payment_gateway.domain.responses.card.stats.amount.CardResponseMonthAmount;
import com.sanedge.payment_gateway.domain.responses.card.stats.amount.CardResponseYearAmount;
import com.sanedge.payment_gateway.domain.responses.card.stats.balance.CardResponseMonthBalance;
import com.sanedge.payment_gateway.domain.responses.card.stats.balance.CardResponseYearBalance;
import com.sanedge.payment_gateway.service.card.CardCommandService;
import com.sanedge.payment_gateway.service.card.CardDashboardService;
import com.sanedge.payment_gateway.service.card.CardQueryService;
import com.sanedge.payment_gateway.service.card.stats.balance.CardBalanceByCardService;
import com.sanedge.payment_gateway.service.card.stats.balance.CardBalanceService;
import com.sanedge.payment_gateway.service.card.stats.topup.CardTopupAmountByCardService;
import com.sanedge.payment_gateway.service.card.stats.topup.CardTopupAmountService;
import com.sanedge.payment_gateway.service.card.stats.transaction.CardTransactionAmountByCardService;
import com.sanedge.payment_gateway.service.card.stats.transaction.CardTransactionAmountService;
import com.sanedge.payment_gateway.service.card.stats.transfer.CardTransferAmountByCardService;
import com.sanedge.payment_gateway.service.card.stats.transfer.CardTransferAmountService;
import com.sanedge.payment_gateway.service.card.stats.withdraw.CardWithdrawAmountByCardService;
import com.sanedge.payment_gateway.service.card.stats.withdraw.CardWithdrawAmountService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/cards")
public class CardController {
    private CardQueryService cardQueryService;
    private CardCommandService cardCommandService;
    private CardBalanceService cardBalanceService;
    private CardTopupAmountService cardTopupAmountService;
    private CardTransactionAmountService cardTransactionAmountService;
    private CardTransferAmountService cardTransferAmountService;
    private CardWithdrawAmountService cardWithdrawAmountService;

    private CardDashboardService cardDashboardService;

    private CardBalanceByCardService cardBalanceByCardService;
    private CardTopupAmountByCardService cardTopupAmountByCardService;
    private CardTransactionAmountByCardService cardTransactionAmountByCardService;
    private CardTransferAmountByCardService cardTransferAmountByCardService;
    private CardWithdrawAmountByCardService cardWithdrawAmountByCardService;

    @Autowired
    public CardController(
            CardQueryService cardQueryService,
            CardCommandService cardCommandService,
            CardBalanceService cardBalanceService,
            CardTopupAmountService cardTopupAmountService,
            CardTransactionAmountService cardTransactionAmountService,
            CardTransferAmountService cardTransferAmountService,
            CardWithdrawAmountService cardWithdrawAmountService,
            CardBalanceByCardService cardBalanceByCardService,
            CardTopupAmountByCardService cardTopupAmountByCardService,
            CardTransactionAmountByCardService cardTransactionAmountByCardService,
            CardTransferAmountByCardService cardTransferAmountByCardService,
            CardWithdrawAmountByCardService cardWithdrawAmountByCardService,
            CardDashboardService cardDashboardService) {
        this.cardQueryService = cardQueryService;
        this.cardCommandService = cardCommandService;
        this.cardBalanceService = cardBalanceService;
        this.cardTopupAmountService = cardTopupAmountService;
        this.cardTransactionAmountService = cardTransactionAmountService;
        this.cardTransferAmountService = cardTransferAmountService;
        this.cardWithdrawAmountService = cardWithdrawAmountService;
        this.cardBalanceByCardService = cardBalanceByCardService;
        this.cardTopupAmountByCardService = cardTopupAmountByCardService;
        this.cardTransactionAmountByCardService = cardTransactionAmountByCardService;
        this.cardTransferAmountByCardService = cardTransferAmountByCardService;
        this.cardWithdrawAmountByCardService = cardWithdrawAmountByCardService;
        this.cardDashboardService = cardDashboardService;
    }

    @GetMapping
    public ResponseEntity<ApiResponsePagination<List<CardResponse>>> findCards(
            @Valid @ModelAttribute FindAllCards req) {
        return ResponseEntity.ok(cardQueryService.findAll(req));
    }

    @GetMapping("/active")
    public ResponseEntity<ApiResponsePagination<List<CardResponseDeleteAt>>> findActiveCards(
            @Valid @ModelAttribute FindAllCards req) {
        return ResponseEntity.ok(cardQueryService.findByActive(req));
    }

    @GetMapping("/trashed")
    public ResponseEntity<ApiResponsePagination<List<CardResponseDeleteAt>>> findTrashedCards(
            @Valid @ModelAttribute FindAllCards req) {
        return ResponseEntity.ok(cardQueryService.findByTrashed(req));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<CardResponse>> findCard(@PathVariable Long id) {
        return ResponseEntity.ok(cardQueryService.findById(id.intValue()));
    }

    @GetMapping("/by-user/{user_id}")
    public ResponseEntity<ApiResponse<CardResponse>> findCardByUser(@PathVariable Long user_id) {
        return ResponseEntity.ok(cardQueryService.findByUserId(user_id.intValue()));
    }

    @GetMapping("/by-number/{card_number}")
    public ResponseEntity<ApiResponse<CardResponse>> findCardByNumber(@PathVariable String card_number) {
        return ResponseEntity.ok(cardQueryService.findByCardNumber(card_number));
    }

    @PostMapping("/create")
    public ResponseEntity<ApiResponse<CardResponse>> createCard(
            @Valid @RequestBody CreateCardRequest request) {
        return ResponseEntity.ok(cardCommandService.createCard(request));
    }

    @PostMapping("/update")
    public ResponseEntity<ApiResponse<CardResponse>> updateCard(
            @Valid @RequestBody UpdateCardRequest request) {
        return ResponseEntity.ok(cardCommandService.updateCard(request));
    }

    @PostMapping("/trash/{id}")
    public ResponseEntity<ApiResponse<CardResponseDeleteAt>> trashCard(
            @PathVariable Long id) {
        return ResponseEntity.ok(cardCommandService.trashCard(id.intValue()));
    }

    @PostMapping("/restore/{id}")
    public ResponseEntity<ApiResponse<CardResponseDeleteAt>> restoreCard(
            @PathVariable Long id) {
        return ResponseEntity.ok(cardCommandService.restoreCard(id.intValue()));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Boolean>> deleteCard(@PathVariable Long id) {
        return ResponseEntity.ok(cardCommandService.deleteCard(id.intValue()));
    }

    @PostMapping("/restore-all")
    public ResponseEntity<ApiResponse<Boolean>> restoreAllCards() {
        return ResponseEntity.ok(cardCommandService.restoreAll());
    }

    @PostMapping("/delete-all")
    public ResponseEntity<ApiResponse<Boolean>> deleteAllCards() {
        return ResponseEntity.ok(cardCommandService.restoreAll());
    }

    // --- Stats: Balance ---
    @GetMapping("/stats/balance/monthly")
    public ResponseEntity<ApiResponse<List<CardResponseMonthBalance>>> findMonthlyBalance(
            @RequestParam Integer year) {
        return ResponseEntity.ok(cardBalanceService.findMonthBalance(year));
    }

    @GetMapping("/stats/balance/yearly")
    public ResponseEntity<ApiResponse<List<CardResponseYearBalance>>> findYearlyBalance(
            @RequestParam Integer year) {
        return ResponseEntity.ok(cardBalanceService.findYearBalance(year));
    }

    // --- Stats: Topup ---
    @GetMapping("/stats/topup/monthly")
    public ResponseEntity<ApiResponse<List<CardResponseMonthAmount>>> findMonthlyTopupAmount(
            @RequestParam Integer year) {
        return ResponseEntity.ok(cardTopupAmountService.findMonthAmount(year));
    }

    @GetMapping("/stats/topup/yearly")
    public ResponseEntity<ApiResponse<List<CardResponseYearAmount>>> findYearlyTopupAmount(
            @RequestParam Integer year) {
        return ResponseEntity.ok(cardTopupAmountService.findYearAmount(year));
    }

    // --- Stats: Transaction ---
    @GetMapping("/stats/transaction/monthly")
    public ResponseEntity<ApiResponse<List<CardResponseMonthAmount>>> findMonthlyTransactionAmount(
            @RequestParam Integer year) {
        return ResponseEntity.ok(cardTransactionAmountService.findMonthAmount(year));
    }

    @GetMapping("/stats/transaction/yearly")
    public ResponseEntity<ApiResponse<List<CardResponseYearAmount>>> findYearlyTransactionAmount(
            @RequestParam Integer year) {
        return ResponseEntity.ok(cardTransactionAmountService.findYearAmount(year));
    }

    // --- Stats: Transfer (Sender/Receiver) ---
    @GetMapping("/stats/transfer/monthly/sender")
    public ResponseEntity<ApiResponse<List<CardResponseMonthAmount>>> findMonthlyTransferAmountSender(
            @RequestParam Integer year) {
        return ResponseEntity.ok(cardTransferAmountService.findMonthAmountSender(year));
    }

    @GetMapping("/stats/transfer/monthly/receiver")
    public ResponseEntity<ApiResponse<List<CardResponseMonthAmount>>> findMonthlyTransferAmountReceiver(
            @RequestParam Integer year) {
        return ResponseEntity.ok(cardTransferAmountService.findMonthAmountReceiver(year));
    }

    @GetMapping("/stats/transfer/yearly/sender")
    public ResponseEntity<ApiResponse<List<CardResponseYearAmount>>> findYearlyTransferAmountSender(
            @RequestParam Integer year) {
        return ResponseEntity.ok(cardTransferAmountService.findYearAmountSender(year));
    }

    @GetMapping("/stats/transfer/yearly/receiver")
    public ResponseEntity<ApiResponse<List<CardResponseYearAmount>>> findYearlyTransferAmountReceiver(
            @RequestParam Integer year) {
        return ResponseEntity.ok(cardTransferAmountService.findYearAmountReceiver(year));
    }

    // --- Stats: Withdraw ---
    @GetMapping("/stats/withdraw/monthly")
    public ResponseEntity<ApiResponse<List<CardResponseMonthAmount>>> findMonthlyWithdrawAmount(
            @RequestParam Integer year) {
        return ResponseEntity.ok(cardWithdrawAmountService.findMonthAmount(year));
    }

    @GetMapping("/stats/withdraw/yearly")
    public ResponseEntity<ApiResponse<List<CardResponseYearAmount>>> findYearlyWithdrawAmount(
            @RequestParam Integer year) {
        return ResponseEntity.ok(cardWithdrawAmountService.findYearAmount(year));
    }

    // --- Stats By Card: Balance ---
    @GetMapping("/stats/balance/monthly/by-card")
    public ResponseEntity<ApiResponse<List<CardResponseMonthBalance>>> getMonthlyBalanceByCard(
            @RequestParam Integer year,
            @RequestParam String cardNumber) {
        MonthYearCardNumberCard req = new MonthYearCardNumberCard(cardNumber, year);
        return ResponseEntity.ok(cardBalanceByCardService.findMonthBalanceByCard(req));
    }

    @GetMapping("/stats/balance/yearly/by-card")
    public ResponseEntity<ApiResponse<List<CardResponseYearBalance>>> getYearlyBalanceByCard(
            @RequestParam Integer year,
            @RequestParam String cardNumber) {
        MonthYearCardNumberCard req = new MonthYearCardNumberCard(cardNumber, year);
        return ResponseEntity.ok(cardBalanceByCardService.findYearBalanceByCard(req));
    }

    // --- Stats By Card: Topup ---
    @GetMapping("/stats/topup/monthly/by-card")
    public ResponseEntity<ApiResponse<List<CardResponseMonthAmount>>> getMonthlyTopupAmountByCard(
            @RequestParam Integer year,
            @RequestParam String cardNumber) {
        MonthYearCardNumberCard req = new MonthYearCardNumberCard(cardNumber, year);
        return ResponseEntity.ok(cardTopupAmountByCardService.findMonthAmountByCard(req));
    }

    @GetMapping("/stats/topup/yearly/by-card")
    public ResponseEntity<ApiResponse<List<CardResponseYearAmount>>> getYearlyTopupAmountByCard(
            @RequestParam Integer year,
            @RequestParam String cardNumber) {
        MonthYearCardNumberCard req = new MonthYearCardNumberCard(cardNumber, year);
        return ResponseEntity.ok(cardTopupAmountByCardService.findYearAmountByCard(req));
    }

    // --- Stats By Card: Transaction ---
    @GetMapping("/stats/transaction/monthly/by-card")
    public ResponseEntity<ApiResponse<List<CardResponseMonthAmount>>> getMonthlyTransactionAmountByCard(
            @RequestParam Integer year,
            @RequestParam String cardNumber) {
        MonthYearCardNumberCard req = new MonthYearCardNumberCard(cardNumber, year);
        return ResponseEntity.ok(cardTransactionAmountByCardService.findMonthAmountByCard(req));
    }

    @GetMapping("/stats/transaction/yearly/by-card")
    public ResponseEntity<ApiResponse<List<CardResponseYearAmount>>> getYearlyTransactionAmountByCard(
            @RequestParam Integer year,
            @RequestParam String cardNumber) {
        MonthYearCardNumberCard req = new MonthYearCardNumberCard(cardNumber, year);
        return ResponseEntity.ok(cardTransactionAmountByCardService.findYearAmountByCard(req));
    }

    // --- Stats By Card: Transfer (Sender/Receiver) ---
    @GetMapping("/stats/transfer/monthly/by-card/sender")
    public ResponseEntity<ApiResponse<List<CardResponseMonthAmount>>> getMonthlyTransferAmountByCardSender(
            @RequestParam Integer year,
            @RequestParam(required = false) Integer month,
            @RequestParam String cardNumber) {
        MonthYearCardNumberCard req = new MonthYearCardNumberCard(cardNumber, year);
        return ResponseEntity.ok(cardTransferAmountByCardService.findMonthAmountSender(req));
    }

    @GetMapping("/stats/transfer/monthly/by-card/receiver")
    public ResponseEntity<ApiResponse<List<CardResponseMonthAmount>>> getMonthlyTransferAmountByCardReceiver(
            @RequestParam Integer year,
            @RequestParam(required = false) Integer month,
            @RequestParam String cardNumber) {
        MonthYearCardNumberCard req = new MonthYearCardNumberCard(cardNumber, year);
        return ResponseEntity.ok(cardTransferAmountByCardService.findMonthAmountReceiver(req));
    }

    @GetMapping("/stats/transfer/yearly/by-card/sender")
    public ResponseEntity<ApiResponse<List<CardResponseYearAmount>>> getYearlyTransferAmountByCardSender(
            @RequestParam Integer year,
            @RequestParam String cardNumber) {
        MonthYearCardNumberCard req = new MonthYearCardNumberCard(cardNumber, year);
        return ResponseEntity.ok(cardTransferAmountByCardService.findYearAmountSender(req));
    }

    @GetMapping("/stats/transfer/yearly/by-card/receiver")
    public ResponseEntity<ApiResponse<List<CardResponseYearAmount>>> getYearlyTransferAmountByCardReceiver(
            @RequestParam Integer year,
            @RequestParam String cardNumber) {
        MonthYearCardNumberCard req = new MonthYearCardNumberCard(cardNumber, year);
        return ResponseEntity.ok(cardTransferAmountByCardService.findYearAmountReceiver(req));
    }

    @GetMapping("/stats/withdraw/monthly/by-card")
    public ResponseEntity<ApiResponse<List<CardResponseMonthAmount>>> getMonthlyWithdrawAmountByCard(
            @RequestParam Integer year,
            @RequestParam String cardNumber) {
        MonthYearCardNumberCard req = new MonthYearCardNumberCard(cardNumber, year);
        return ResponseEntity.ok(cardWithdrawAmountByCardService.findMonthAmountByCard(req));
    }

    @GetMapping("/stats/withdraw/yearly/by-card")
    public ResponseEntity<ApiResponse<List<CardResponseYearAmount>>> getYearlyWithdrawAmountByCard(
            @RequestParam Integer year,
            @RequestParam String cardNumber) {
        MonthYearCardNumberCard req = new MonthYearCardNumberCard(cardNumber, year);
        return ResponseEntity.ok(cardWithdrawAmountByCardService.findYearAmountByCard(req));
    }

    @GetMapping("/dashboard")
    public ResponseEntity<ApiResponse<CardDashboard>> findCardDashboard() {
        ApiResponse<CardDashboard> response = cardDashboardService.dashboard();

        return ResponseEntity.ok(response);
    }

    @GetMapping("/dashboard/{card_number}")
    public ResponseEntity<ApiResponse<CardDashboardCard>> findCardDashboardByCardNumber(
            @PathVariable String card_number) {
        ApiResponse<CardDashboardCard> response = cardDashboardService.dashboardByCard(card_number);

        return ResponseEntity.ok(response);
    }

}
