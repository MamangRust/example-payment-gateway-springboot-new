package com.sanedge.payment_gateway.service.impl.saldo.stats;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.sanedge.payment_gateway.domain.responses.api.ApiResponse;
import com.sanedge.payment_gateway.domain.responses.saldo.stats.balance.SaldoMonthBalanceResponse;
import com.sanedge.payment_gateway.domain.responses.saldo.stats.balance.SaldoYearBalanceResponse;
import com.sanedge.payment_gateway.models.saldo.SaldoMonthBalance;
import com.sanedge.payment_gateway.models.saldo.SaldoYearBalance;
import com.sanedge.payment_gateway.repository.saldo.stats.SaldoBalanceRepository;
import com.sanedge.payment_gateway.service.saldo.stats.SaldoBalanceService;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class SaldoBalanceImplService implements SaldoBalanceService {
    private SaldoBalanceRepository saldoBalanceRepository;

    @Autowired
    public SaldoBalanceImplService(SaldoBalanceRepository saldoBalanceRepository) {
        this.saldoBalanceRepository = saldoBalanceRepository;
    }

    @Override
    public ApiResponse<List<SaldoMonthBalanceResponse>> getMonthBalance(Integer year) {
        log.info("📊 Fetching monthly saldo balance for year: {}", year);

        validateYear(year);

        List<SaldoMonthBalance> monthBalances = saldoBalanceRepository.findMonthlySaldoBalances(year);

        log.info("✅ Found {} monthly saldo balance records for year {}", monthBalances.size(), year);

        List<SaldoMonthBalanceResponse> response = monthBalances.stream()
                .map(SaldoMonthBalanceResponse::from)
                .toList();

        return ApiResponse.<List<SaldoMonthBalanceResponse>>builder()
                .status("success")
                .message("Monthly saldo balance fetched successfully")
                .data(response)
                .build();
    }

    @Override
    public ApiResponse<List<SaldoYearBalanceResponse>> getYearBalance(Integer year) {
        log.info("📊 Fetching yearly saldo balance for year: {}", year);

        validateYear(year);

        List<SaldoYearBalance> yearBalances = saldoBalanceRepository.findYearlySaldoBalances(year);

        log.info("✅ Found {} yearly saldo balance records for year {}", yearBalances.size(), year);

        List<SaldoYearBalanceResponse> response = yearBalances.stream()
                .map(SaldoYearBalanceResponse::from)
                .toList();

        return ApiResponse.<List<SaldoYearBalanceResponse>>builder()
                .status("success")
                .message("Yearly saldo balance fetched successfully")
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
