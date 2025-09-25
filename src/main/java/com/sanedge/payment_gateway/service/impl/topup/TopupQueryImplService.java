package com.sanedge.payment_gateway.service.impl.topup;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import com.sanedge.payment_gateway.domain.requests.topup.FindAllTopups;
import com.sanedge.payment_gateway.domain.requests.topup.FindAllTopupsByCardNumber;
import com.sanedge.payment_gateway.domain.responses.api.ApiResponse;
import com.sanedge.payment_gateway.domain.responses.api.ApiResponsePagination;
import com.sanedge.payment_gateway.domain.responses.api.PaginationMeta;
import com.sanedge.payment_gateway.domain.responses.topup.TopupResponse;
import com.sanedge.payment_gateway.domain.responses.topup.TopupResponseDeleteAt;
import com.sanedge.payment_gateway.exception.ResourceNotFoundException;
import com.sanedge.payment_gateway.models.topup.Topup;
import com.sanedge.payment_gateway.repository.topup.TopupQueryRepository;
import com.sanedge.payment_gateway.service.topup.TopupQueryService;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class TopupQueryImplService implements TopupQueryService {
        private TopupQueryRepository topupQueryRepository;

        @Autowired
        public TopupQueryImplService(TopupQueryRepository topupQueryRepository) {
                this.topupQueryRepository = topupQueryRepository;
        }

        @Override
        public ApiResponsePagination<List<TopupResponse>> findAll(FindAllTopups req) {
                int page = req.getPage() > 0 ? req.getPage() - 1 : 0;
                int pageSize = req.getPageSize() > 0 ? req.getPageSize() : 10;
                String search = req.getSearch() != null ? req.getSearch() : "";

                log.info("🔍 Searching all topups | Page: {}, Size: {}, Search: {}", page + 1, pageSize,
                                search.isEmpty() ? "None" : search);

                Pageable pageable = PageRequest.of(page, pageSize, Sort.by("createdAt").descending());
                Page<Topup> pageResult = topupQueryRepository.findTopups(search, pageable);

                List<TopupResponse> data = pageResult.getContent().stream()
                                .map(TopupResponse::from)
                                .toList();

                log.info("✅ Found {} topups", data.size());

                return ApiResponsePagination.<List<TopupResponse>>builder()
                                .status("success")
                                .message("Topups retrieved successfully")
                                .data(data)
                                .pagination(PaginationMeta.fromSpringPage(pageResult))
                                .build();
        }

        @Override
        public ApiResponsePagination<List<TopupResponse>> findAllByCardNumber(FindAllTopupsByCardNumber req) {
                int page = req.getPage() > 0 ? req.getPage() - 1 : 0;
                int pageSize = req.getPageSize() > 0 ? req.getPageSize() : 10;
                String cardNumber = req.getCardNumber();
                String keyword = (req.getSearch() != null && !req.getSearch().isEmpty()) ? req.getSearch() : "";

                log.info("🔍 Searching topups by card number: {} | Page: {}, Size: {}, Search: {}", cardNumber,
                                page + 1,
                                pageSize, keyword);

                Pageable pageable = PageRequest.of(page, pageSize);
                Page<Topup> pageResult = topupQueryRepository.findTopupByCard(cardNumber, keyword, pageable);

                List<TopupResponse> data = pageResult.getContent().stream()
                                .map(TopupResponse::from)
                                .toList();

                log.info("✅ Found {} topups for card {}", data.size(), cardNumber);

                return ApiResponsePagination.<List<TopupResponse>>builder()
                                .status("success")
                                .message("Topups retrieved successfully")
                                .data(data)
                                .pagination(PaginationMeta.fromSpringPage(pageResult))
                                .build();
        }

        @Override
        public ApiResponsePagination<List<TopupResponseDeleteAt>> findActive(FindAllTopups req) {
                int page = req.getPage() > 0 ? req.getPage() - 1 : 0;
                int pageSize = req.getPageSize() > 0 ? req.getPageSize() : 10;
                String search = req.getSearch() != null ? req.getSearch() : "";

                Pageable pageable = PageRequest.of(page, pageSize);
                Page<Topup> pageResult = topupQueryRepository.findActiveTopups(search, pageable);

                List<TopupResponseDeleteAt> data = pageResult.getContent().stream()
                                .map(TopupResponseDeleteAt::from)
                                .toList();

                return ApiResponsePagination.<List<TopupResponseDeleteAt>>builder()
                                .status("success")
                                .message("Active topups retrieved successfully")
                                .data(data)
                                .pagination(PaginationMeta.fromSpringPage(pageResult))
                                .build();
        }

        @Override
        public ApiResponsePagination<List<TopupResponseDeleteAt>> findTrashed(FindAllTopups req) {
                int page = req.getPage() > 0 ? req.getPage() - 1 : 0;
                int pageSize = req.getPageSize() > 0 ? req.getPageSize() : 10;
                String search = req.getSearch() != null ? req.getSearch() : "";

                Pageable pageable = PageRequest.of(page, pageSize);
                Page<Topup> pageResult = topupQueryRepository.findTrashedTopups(search, pageable);

                List<TopupResponseDeleteAt> data = pageResult.getContent().stream()
                                .map(TopupResponseDeleteAt::from)
                                .toList();

                return ApiResponsePagination.<List<TopupResponseDeleteAt>>builder()
                                .status("success")
                                .message("Trashed topups retrieved successfully")
                                .data(data)
                                .pagination(PaginationMeta.fromSpringPage(pageResult))
                                .build();
        }

        @Override
        public ApiResponse<List<TopupResponse>> findByCard(String cardNumber) {
                List<Topup> topups = topupQueryRepository.findByCardNumber(cardNumber);
                List<TopupResponse> data = topups.stream()
                                .map(TopupResponse::from)
                                .toList();

                return new ApiResponse<>("success", "Topups retrieved successfully", data);
        }

        @Override
        public ApiResponse<TopupResponse> findById(Integer topupId) {
                Topup topup = topupQueryRepository.findById(topupId.longValue())
                                .orElseThrow(() -> new ResourceNotFoundException("Topup not found"));

                return new ApiResponse<>("success", "Topup retrieved successfully", TopupResponse.from(topup));
        }
}
