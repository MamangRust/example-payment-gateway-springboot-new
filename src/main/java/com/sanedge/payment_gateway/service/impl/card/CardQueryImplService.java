package com.sanedge.payment_gateway.service.impl.card;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import com.sanedge.payment_gateway.domain.requests.card.FindAllCards;
import com.sanedge.payment_gateway.domain.responses.api.ApiResponse;
import com.sanedge.payment_gateway.domain.responses.api.ApiResponsePagination;
import com.sanedge.payment_gateway.domain.responses.api.PaginationMeta;
import com.sanedge.payment_gateway.domain.responses.card.CardResponse;
import com.sanedge.payment_gateway.domain.responses.card.CardResponseDeleteAt;
import com.sanedge.payment_gateway.exception.ResourceNotFoundException;
import com.sanedge.payment_gateway.models.card.Card;
import com.sanedge.payment_gateway.repository.card.CardQueryRepository;
import com.sanedge.payment_gateway.service.card.CardQueryService;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class CardQueryImplService implements CardQueryService {
        private CardQueryRepository cardQueryRepository;

        @Autowired
        public CardQueryImplService(
                        CardQueryRepository cardQueryRepository) {
                this.cardQueryRepository = cardQueryRepository;
        }

        @Override
        public ApiResponsePagination<List<CardResponse>> findAll(FindAllCards req) {
                int page = req.getPage() > 0 ? req.getPage() - 1 : 0;
                int pageSize = req.getPageSize() > 0 ? req.getPageSize() : 10;
                String keyword = (req.getSearch() != null && !req.getSearch().isEmpty()) ? req.getSearch() : "";

                log.info("🔍 Searching all cards | Page: {}, Size: {}, Search: {}", page + 1, pageSize,
                                keyword.isEmpty() ? "None" : keyword);

                Pageable pageable = PageRequest.of(page, pageSize);
                Page<Card> cardPage = cardQueryRepository.findCards(keyword, pageable);

                List<CardResponse> cardResponses = cardPage.getContent()
                                .stream()
                                .map(CardResponse::from)
                                .toList();

                log.info("✅ Found {} cards", cardResponses.size());

                return ApiResponsePagination.<List<CardResponse>>builder()
                                .status("success")
                                .message("Cards retrieved successfully")
                                .data(cardResponses)
                                .pagination(PaginationMeta.fromSpringPage(cardPage))
                                .build();
        }

        @Override
        public ApiResponsePagination<List<CardResponseDeleteAt>> findByActive(FindAllCards req) {
                int page = req.getPage() > 0 ? req.getPage() - 1 : 0;
                int pageSize = req.getPageSize() > 0 ? req.getPageSize() : 10;
                String keyword = (req.getSearch() != null && !req.getSearch().isEmpty()) ? req.getSearch() : null;

                log.info("🔍 Fetching active cards | Page: {}, Size: {}, Search: {}", page + 1, pageSize,
                                keyword == null ? "None" : keyword);

                Pageable pageable = PageRequest.of(page, pageSize);
                Page<Card> cardPage = cardQueryRepository.findActiveCards(keyword, pageable);

                List<CardResponseDeleteAt> cardResponses = cardPage.getContent()
                                .stream()
                                .map(CardResponseDeleteAt::from)
                                .toList();

                log.info("✅ Retrieved {} active cards", cardResponses.size());

                return ApiResponsePagination.<List<CardResponseDeleteAt>>builder()
                                .status("success")
                                .message("Active cards retrieved successfully")
                                .data(cardResponses)
                                .pagination(PaginationMeta.fromSpringPage(cardPage))
                                .build();
        }

        @Override
        public ApiResponsePagination<List<CardResponseDeleteAt>> findByTrashed(FindAllCards req) {
                int page = req.getPage() > 0 ? req.getPage() - 1 : 0;
                int pageSize = req.getPageSize() > 0 ? req.getPageSize() : 10;
                String keyword = (req.getSearch() != null && !req.getSearch().isEmpty()) ? req.getSearch() : null;

                log.info("🗑️ Fetching trashed cards | Page: {}, Size: {}, Search: {}", page + 1, pageSize,
                                keyword == null ? "None" : keyword);

                Pageable pageable = PageRequest.of(page, pageSize);
                Page<Card> cardPage = cardQueryRepository.findTrashedCards(keyword, pageable);

                List<CardResponseDeleteAt> cardResponses = cardPage.getContent()
                                .stream()
                                .map(CardResponseDeleteAt::from)
                                .toList();

                log.info("🗑️ Found {} trashed cards", cardResponses.size());

                return ApiResponsePagination.<List<CardResponseDeleteAt>>builder()
                                .status("success")
                                .message("Trashed cards retrieved successfully")
                                .data(cardResponses)
                                .pagination(PaginationMeta.fromSpringPage(cardPage))
                                .build();
        }

        @Override
        public ApiResponse<CardResponse> findById(int cardId) {
                log.info("🔍 Fetching card by id={}", cardId);

                Card card = cardQueryRepository.findById((long) cardId)
                                .orElseThrow(() -> {
                                        log.error("❌ Card with id={} not found", cardId);
                                        return new ResourceNotFoundException("Card not found with id=" + cardId);
                                });

                return ApiResponse.<CardResponse>builder()
                                .status("success")
                                .message("✅ Card retrieved successfully!")
                                .data(CardResponse.from(card))
                                .build();
        }

        @Override
        public ApiResponse<CardResponse> findByUserId(int userId) {
                log.info("🔍 Fetching card by user_id={}", userId);

                Card card = cardQueryRepository.findCardByUserId((long) userId)
                                .orElseThrow(() -> {
                                        log.error("❌ Card for user_id={} not found", userId);
                                        return new ResourceNotFoundException("Card not found for user_id=" + userId);
                                });

                return ApiResponse.<CardResponse>builder()
                                .status("success")
                                .message("✅ Card for user retrieved successfully!")
                                .data(CardResponse.from(card))
                                .build();
        }

        @Override
        public ApiResponse<CardResponse> findByCardNumber(String cardNumber) {
                log.info("🔍 Fetching card by card_number={}", cardNumber);

                Card card = cardQueryRepository.findCardByCardNumber(cardNumber)
                                .orElseThrow(() -> {
                                        log.error("❌ Card with card_number={} not found", cardNumber);
                                        return new ResourceNotFoundException(
                                                        "Card not found with card_number=" + cardNumber);
                                });

                return ApiResponse.<CardResponse>builder()
                                .status("success")
                                .message("✅ Card with card_number retrieved successfully!")
                                .data(CardResponse.from(card))
                                .build();
        }

}
