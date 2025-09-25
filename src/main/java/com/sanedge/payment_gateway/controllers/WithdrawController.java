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

import com.sanedge.payment_gateway.domain.requests.withdraws.CreateWithdrawRequest;
import com.sanedge.payment_gateway.domain.requests.withdraws.FindAllWithdraws;
import com.sanedge.payment_gateway.domain.requests.withdraws.MonthStatusWithdraw;
import com.sanedge.payment_gateway.domain.requests.withdraws.UpdateWithdrawRequest;
import com.sanedge.payment_gateway.domain.requests.withdraws.statsbycard.MonthStatusWithdrawCardNumber;
import com.sanedge.payment_gateway.domain.requests.withdraws.statsbycard.YearMonthCardNumber;
import com.sanedge.payment_gateway.domain.requests.withdraws.statsbycard.YearStatusWithdrawCardNumber;
import com.sanedge.payment_gateway.domain.responses.api.ApiResponse;
import com.sanedge.payment_gateway.domain.responses.api.ApiResponsePagination;
import com.sanedge.payment_gateway.domain.responses.withdraw.WithdrawResponse;
import com.sanedge.payment_gateway.domain.responses.withdraw.WithdrawResponseDeleteAt;
import com.sanedge.payment_gateway.domain.responses.withdraw.stats.amount.WithdrawMonthlyAmountResponse;
import com.sanedge.payment_gateway.domain.responses.withdraw.stats.amount.WithdrawYearlyAmountResponse;
import com.sanedge.payment_gateway.domain.responses.withdraw.stats.status.WithdrawResponseMonthStatusFailed;
import com.sanedge.payment_gateway.domain.responses.withdraw.stats.status.WithdrawResponseMonthStatusSuccess;
import com.sanedge.payment_gateway.domain.responses.withdraw.stats.status.WithdrawResponseYearStatusFailed;
import com.sanedge.payment_gateway.domain.responses.withdraw.stats.status.WithdrawResponseYearStatusSuccess;
import com.sanedge.payment_gateway.service.withdraw.WithdrawCommandService;
import com.sanedge.payment_gateway.service.withdraw.WithdrawQueryService;
import com.sanedge.payment_gateway.service.withdraw.stats.amount.WithdrawAmountByCardService;
import com.sanedge.payment_gateway.service.withdraw.stats.amount.WithdrawAmountService;
import com.sanedge.payment_gateway.service.withdraw.stats.status.WithdrawStatusByCardService;
import com.sanedge.payment_gateway.service.withdraw.stats.status.WithdrawStatusService;

@RestController
@RequestMapping("/api/withdraws")
public class WithdrawController {

    private final WithdrawQueryService withdrawQueryService;
    private final WithdrawCommandService withdrawCommandService;

    private final WithdrawAmountService withdrawAmountService;
    private final WithdrawStatusService withdrawStatusService;

    private final WithdrawAmountByCardService withdrawAmountByCardService;
    private final WithdrawStatusByCardService withdrawStatusByCardService;

    @Autowired
    public WithdrawController(
            WithdrawQueryService withdrawQueryService,
            WithdrawCommandService withdrawCommandService,
            WithdrawAmountService withdrawAmountService,
            WithdrawStatusService withdrawStatusService,
            WithdrawAmountByCardService withdrawAmountByCardService,
            WithdrawStatusByCardService withdrawStatusByCardService) {
        this.withdrawQueryService = withdrawQueryService;
        this.withdrawCommandService = withdrawCommandService;
        this.withdrawAmountService = withdrawAmountService;
        this.withdrawStatusService = withdrawStatusService;
        this.withdrawAmountByCardService = withdrawAmountByCardService;
        this.withdrawStatusByCardService = withdrawStatusByCardService;
    }

    @GetMapping
    public ResponseEntity<ApiResponsePagination<List<WithdrawResponse>>> findAll(
            @ModelAttribute FindAllWithdraws req) {
        return ResponseEntity.ok(withdrawQueryService.findAll(req));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<WithdrawResponse>> findById(@PathVariable Integer id) {
        return ResponseEntity.ok(withdrawQueryService.findById(id));
    }

    @GetMapping("/by-card/{cardNumber}")
    public ResponseEntity<ApiResponse<List<WithdrawResponse>>> findByCard(@PathVariable String cardNumber) {
        return ResponseEntity.ok(withdrawQueryService.findByCard(cardNumber));
    }

    @GetMapping("/active")
    public ResponseEntity<ApiResponsePagination<List<WithdrawResponseDeleteAt>>> findActive(
            @ModelAttribute FindAllWithdraws req) {
        return ResponseEntity.ok(withdrawQueryService.findByActive(req));
    }

    @GetMapping("/trashed")
    public ResponseEntity<ApiResponsePagination<List<WithdrawResponseDeleteAt>>> findTrashed(
            @ModelAttribute FindAllWithdraws req) {
        return ResponseEntity.ok(withdrawQueryService.findByTrashed(req));
    }

    // ==================== COMMAND ====================
    @PostMapping("/create")
    public ResponseEntity<ApiResponse<WithdrawResponse>> create(@RequestBody CreateWithdrawRequest req) {
        return ResponseEntity.ok(withdrawCommandService.create(req));
    }

    @PostMapping("/update")
    public ResponseEntity<ApiResponse<WithdrawResponse>> update(@RequestBody UpdateWithdrawRequest req) {
        return ResponseEntity.ok(withdrawCommandService.update(req));
    }

    @PostMapping("/trash/{id}")
    public ResponseEntity<ApiResponse<WithdrawResponseDeleteAt>> trash(@PathVariable Integer id) {
        return ResponseEntity.ok(withdrawCommandService.trashed(id));
    }

    @PostMapping("/restore/{id}")
    public ResponseEntity<ApiResponse<WithdrawResponseDeleteAt>> restore(@PathVariable Integer id) {
        return ResponseEntity.ok(withdrawCommandService.restore(id));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Boolean>> deletePermanent(@PathVariable Integer id) {
        return ResponseEntity.ok(withdrawCommandService.deletePermanent(id));
    }

    @PostMapping("/restore-all")
    public ResponseEntity<ApiResponse<Boolean>> restoreAll() {
        return ResponseEntity.ok(withdrawCommandService.restoreAll());
    }

    @PostMapping("/delete-all")
    public ResponseEntity<ApiResponse<Boolean>> deleteAll() {
        return ResponseEntity.ok(withdrawCommandService.deleteAll());
    }

    @GetMapping("/stats/amount/monthly")
    public ResponseEntity<ApiResponse<List<WithdrawMonthlyAmountResponse>>> findMonthlyAmounts(
            @RequestParam Integer year) {
        return ResponseEntity.ok(withdrawAmountService.findMonthlyWithdraws(year));
    }

    @GetMapping("/stats/amount/yearly")
    public ResponseEntity<ApiResponse<List<WithdrawYearlyAmountResponse>>> findYearlyAmounts(
            @RequestParam Integer year) {
        return ResponseEntity.ok(withdrawAmountService.findYearlyWithdraws(year));
    }

    @GetMapping("/stats/amount/monthly/by-card")
    public ResponseEntity<ApiResponse<List<WithdrawMonthlyAmountResponse>>> findMonthlyByCard(
            @ModelAttribute YearMonthCardNumber req) {
        return ResponseEntity.ok(withdrawAmountByCardService.findMonthlyByCardNumber(req));
    }

    @GetMapping("/stats/amount/yearly/by-card")
    public ResponseEntity<ApiResponse<List<WithdrawYearlyAmountResponse>>> findYearlyByCard(
            @ModelAttribute YearMonthCardNumber req) {
        return ResponseEntity.ok(withdrawAmountByCardService.findYearlyByCardNumber(req));
    }

    @GetMapping("/stats/status/monthly/success")
    public ResponseEntity<ApiResponse<List<WithdrawResponseMonthStatusSuccess>>> findMonthlyStatusSuccess(
            @ModelAttribute MonthStatusWithdraw req) {
        return ResponseEntity.ok(withdrawStatusService.findMonthStatusSuccess(req));
    }

    @GetMapping("/stats/status/yearly/success")
    public ResponseEntity<ApiResponse<List<WithdrawResponseYearStatusSuccess>>> findYearlyStatusSuccess(
            @RequestParam Integer year) {
        return ResponseEntity.ok(withdrawStatusService.findYearlyStatusSuccess(year));
    }

    @GetMapping("/stats/status/monthly/failed")
    public ResponseEntity<ApiResponse<List<WithdrawResponseMonthStatusFailed>>> findMonthlyStatusFailed(
            @ModelAttribute MonthStatusWithdraw req) {
        return ResponseEntity.ok(withdrawStatusService.findMonthStatusFailed(req));
    }

    @GetMapping("/stats/status/yearly/failed")
    public ResponseEntity<ApiResponse<List<WithdrawResponseYearStatusFailed>>> findYearlyStatusFailed(
            @RequestParam Integer year) {
        return ResponseEntity.ok(withdrawStatusService.findYearlyStatusFailed(year));
    }

    @GetMapping("/stats/status/monthly/success/by-card")
    public ResponseEntity<ApiResponse<List<WithdrawResponseMonthStatusSuccess>>> findMonthlyStatusSuccessByCard(
            @ModelAttribute MonthStatusWithdrawCardNumber req) {
        return ResponseEntity.ok(withdrawStatusByCardService.findMonthStatusSuccessByCard(req));
    }

    @GetMapping("/stats/status/yearly/success/by-card")
    public ResponseEntity<ApiResponse<List<WithdrawResponseYearStatusSuccess>>> findYearlyStatusSuccessByCard(
            @ModelAttribute YearStatusWithdrawCardNumber req) {
        return ResponseEntity.ok(withdrawStatusByCardService.findYearlyStatusSuccessByCard(req));
    }

    @GetMapping("/stats/status/monthly/failed/by-card")
    public ResponseEntity<ApiResponse<List<WithdrawResponseMonthStatusFailed>>> findMonthlyStatusFailedByCard(
            @ModelAttribute MonthStatusWithdrawCardNumber req) {
        return ResponseEntity.ok(withdrawStatusByCardService.findMonthStatusFailedByCard(req));
    }

    @GetMapping("/stats/status/yearly/failed/by-card")
    public ResponseEntity<ApiResponse<List<WithdrawResponseYearStatusFailed>>> findYearlyStatusFailedByCard(
            @ModelAttribute YearStatusWithdrawCardNumber req) {
        return ResponseEntity.ok(withdrawStatusByCardService.findYearlyStatusFailedByCard(req));
    }
}
