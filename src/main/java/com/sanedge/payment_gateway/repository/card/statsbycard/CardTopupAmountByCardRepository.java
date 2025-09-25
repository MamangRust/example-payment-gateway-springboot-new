package com.sanedge.payment_gateway.repository.card.statsbycard;

import com.sanedge.payment_gateway.models.card.Card;
import com.sanedge.payment_gateway.models.card.CardMonthAmount;
import com.sanedge.payment_gateway.models.card.CardYearAmount;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface CardTopupAmountByCardRepository extends JpaRepository<Card, Long> {
    @Query(value = """
            WITH months AS (
                SELECT generate_series(
                    date_trunc('year', CAST(:yearDate AS timestamp)),
                    date_trunc('year', CAST(:yearDate AS timestamp)) + interval '1 year' - interval '1 month',
                    interval '1 month'
                ) AS month
            )
            SELECT
                TO_CHAR(m.month, 'Mon') AS month,
                COALESCE(SUM(t.topup_amount), 0)::bigint AS totalAmount
            FROM
                months m
            LEFT JOIN
                topups t ON EXTRACT(MONTH FROM t.topup_time) = EXTRACT(MONTH FROM m.month)
                AND EXTRACT(YEAR FROM t.topup_time) = EXTRACT(YEAR FROM m.month)
                AND t.deleted_at IS NULL
                AND t.card_number = :cardNumber
            LEFT JOIN
                cards c ON t.card_number = c.card_number
                AND c.deleted_at IS NULL
            GROUP BY
                m.month
            ORDER BY
                m.month
            """, nativeQuery = true)
    List<CardMonthAmount> getMonthlyTopupAmountByCard(
            @Param("cardNumber") String cardNumber,
            @Param("yearDate") LocalDate yearDate);

    @Query(value = """
            WITH last_five_years AS (
                SELECT
                    EXTRACT(YEAR FROM t.topup_time)::text AS year,
                    SUM(t.topup_amount)::bigint AS totalAmount
                FROM
                    topups t
                JOIN
                    cards c ON t.card_number = c.card_number
                WHERE
                    t.deleted_at IS NULL
                    AND c.deleted_at IS NULL
                    AND t.card_number = :cardNumber
                    AND EXTRACT(YEAR FROM t.topup_time) >= :year - 4
                    AND EXTRACT(YEAR FROM t.topup_time) <= :year
                GROUP BY
                    EXTRACT(YEAR FROM t.topup_time)
            )
            SELECT
                year,
                totalAmount
            FROM
                last_five_years
            ORDER BY
                year
            """, nativeQuery = true)
    List<CardYearAmount> getYearlyTopupAmountByCard(
            @Param("cardNumber") String cardNumber,
            @Param("year") Integer year);
}
