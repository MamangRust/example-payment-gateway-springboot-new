package com.sanedge.payment_gateway.service.impl.saldo;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import com.sanedge.payment_gateway.domain.requests.saldo.FindAllSaldos;
import com.sanedge.payment_gateway.domain.responses.api.ApiResponse;
import com.sanedge.payment_gateway.domain.responses.api.ApiResponsePagination;
import com.sanedge.payment_gateway.domain.responses.api.PaginationMeta;
import com.sanedge.payment_gateway.domain.responses.saldo.SaldoResponse;
import com.sanedge.payment_gateway.domain.responses.saldo.SaldoResponseDeleteAt;
import com.sanedge.payment_gateway.exception.ResourceNotFoundException;
import com.sanedge.payment_gateway.models.saldo.Saldo;
import com.sanedge.payment_gateway.repository.saldo.SaldoQueryRepository;
import com.sanedge.payment_gateway.service.saldo.SaldoQueryService;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class SaldoQueryImplService implements SaldoQueryService {
        private SaldoQueryRepository saldoQueryRepository;

        @Autowired
        public SaldoQueryImplService(SaldoQueryRepository saldoQueryRepository) {
                this.saldoQueryRepository = saldoQueryRepository;
        }

        @Override
        public ApiResponsePagination<List<SaldoResponse>> findAll(FindAllSaldos req) {
                int page = req.getPage() > 0 ? req.getPage() - 1 : 0;
                int pageSize = req.getPageSize() > 0 ? req.getPageSize() : 10;
                String keyword = (req.getSearch() != null && !req.getSearch().isEmpty()) ? req.getSearch() : "";

                log.info("🔍 Searching all saldos | Page: {}, Size: {}, Search: {}", page + 1, pageSize,
                                keyword.isEmpty() ? "None" : keyword);

                Pageable pageable = PageRequest.of(page, pageSize);
                Page<Saldo> saldoPage = saldoQueryRepository.findSaldos(keyword, pageable);

                List<SaldoResponse> saldoResponses = saldoPage.getContent()
                                .stream()
                                .map(SaldoResponse::from)
                                .toList();

                log.info("✅ Found {} saldos", saldoResponses.size());

                return ApiResponsePagination.<List<SaldoResponse>>builder()
                                .status("success")
                                .message("Saldos retrieved successfully")
                                .data(saldoResponses)
                                .pagination(PaginationMeta.fromSpringPage(saldoPage))
                                .build();
        }

        @Override
        public ApiResponsePagination<List<SaldoResponseDeleteAt>> findActive(FindAllSaldos req) {
                int page = req.getPage() > 0 ? req.getPage() - 1 : 0;
                int pageSize = req.getPageSize() > 0 ? req.getPageSize() : 10;
                String keyword = (req.getSearch() != null && !req.getSearch().isEmpty()) ? req.getSearch() : "";

                log.info("🔍 Searching active saldos | Page: {}, Size: {}, Search: {}", page + 1, pageSize,
                                keyword.isEmpty() ? "None" : keyword);

                Pageable pageable = PageRequest.of(page, pageSize);
                Page<Saldo> saldoPage = saldoQueryRepository.findActiveSaldos(keyword, pageable);

                List<SaldoResponseDeleteAt> saldoResponses = saldoPage.getContent()
                                .stream()
                                .map(SaldoResponseDeleteAt::from)
                                .toList();

                log.info("✅ Found {} active saldos", saldoResponses.size());

                return ApiResponsePagination.<List<SaldoResponseDeleteAt>>builder()
                                .status("success")
                                .message("Active saldos retrieved successfully")
                                .data(saldoResponses)
                                .pagination(PaginationMeta.fromSpringPage(saldoPage))
                                .build();
        }

        @Override
        public ApiResponsePagination<List<SaldoResponseDeleteAt>> findTrashed(FindAllSaldos req) {
                int page = req.getPage() > 0 ? req.getPage() - 1 : 0;
                int pageSize = req.getPageSize() > 0 ? req.getPageSize() : 10;
                String keyword = (req.getSearch() != null && !req.getSearch().isEmpty()) ? req.getSearch() : "";

                log.info("🔍 Searching trashed saldos | Page: {}, Size: {}, Search: {}", page + 1, pageSize,
                                keyword.isEmpty() ? "None" : keyword);

                Pageable pageable = PageRequest.of(page, pageSize);
                Page<Saldo> saldoPage = saldoQueryRepository.findTrashedSaldos(keyword, pageable);

                List<SaldoResponseDeleteAt> saldoResponses = saldoPage.getContent()
                                .stream()
                                .map(SaldoResponseDeleteAt::from)
                                .toList();

                log.info("✅ Found {} trashed saldos", saldoResponses.size());

                return ApiResponsePagination.<List<SaldoResponseDeleteAt>>builder()
                                .status("success")
                                .message("Trashed saldos retrieved successfully")
                                .data(saldoResponses)
                                .pagination(PaginationMeta.fromSpringPage(saldoPage))
                                .build();
        }

        @Override
        public ApiResponse<SaldoResponse> findByCard(String cardNumber) {
                log.info("🔍 Fetching saldo by card number: {}", cardNumber);

                Saldo saldo = saldoQueryRepository.findByCardNumber(cardNumber)
                                .orElseThrow(() -> new ResourceNotFoundException(
                                                "Saldo not found for card: " + cardNumber));

                SaldoResponse response = SaldoResponse.from(saldo);

                log.info("✅ Saldo fetched successfully for card number {}", cardNumber);
                return ApiResponse.<SaldoResponse>builder()
                                .status("success")
                                .message("Saldo retrieved successfully")
                                .data(response)
                                .build();
        }

        @Override
        public ApiResponse<SaldoResponse> findById(Integer id) {
                log.info("🔍 Fetching saldo by id: {}", id);

                Saldo saldo = saldoQueryRepository.findById(id.longValue())
                                .orElseThrow(() -> new ResourceNotFoundException("Saldo not found with id: " + id));

                SaldoResponse response = SaldoResponse.from(saldo);

                log.info("✅ Saldo fetched successfully for id {}", id);
                return ApiResponse.<SaldoResponse>builder()
                                .status("success")
                                .message("Saldo retrieved successfully")
                                .data(response)
                                .build();
        }

}
