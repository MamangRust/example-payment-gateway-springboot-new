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
public interface CardWithdrawAmountByCardRepository extends JpaRepository<Card, Long> {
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
                COALESCE(SUM(w.withdraw_amount), 0)::bigint AS totalWithdrawAmount
            FROM
                months m
            LEFT JOIN
                withdraws w ON EXTRACT(MONTH FROM w.withdraw_time) = EXTRACT(MONTH FROM m.month)
                AND EXTRACT(YEAR FROM w.withdraw_time) = EXTRACT(YEAR FROM m.month)
                AND w.deleted_at IS NULL
            LEFT JOIN
                cards c ON w.card_number = c.card_number
                AND c.deleted_at IS NULL
                AND w.card_number = :cardNumber
            GROUP BY
                m.month
            ORDER BY
                m.month
            """, nativeQuery = true)
    List<CardMonthAmount> getMonthlyWithdrawAmountByCard(
            @Param("cardNumber") String cardNumber,
            @Param("yearDate") LocalDate yearDate);

    @Query(value = """
            WITH last_five_years AS (
                SELECT
                    EXTRACT(YEAR FROM w.withdraw_time)::text AS year,
                    COALESCE(SUM(w.withdraw_amount), 0)::bigint AS totalAmount
                FROM
                    withdraws w
                JOIN
                    cards c ON w.card_number = c.card_number
                WHERE
                    w.deleted_at IS NULL
                    AND c.deleted_at IS NULL
                    AND w.card_number = :cardNumber
                    AND EXTRACT(YEAR FROM w.withdraw_time) >= :year - 4
                    AND EXTRACT(YEAR FROM w.withdraw_time) <= :year
                GROUP BY
                    EXTRACT(YEAR FROM w.withdraw_time)
            )
            SELECT
                year,
                totalWithdrawAmount
            FROM
                last_five_years
            ORDER BY
                year
            """, nativeQuery = true)
    List<CardYearAmount> getYearlyWithdrawAmountByCard(@Param("cardNumber") String cardNumber,
            @Param("year") Integer year);
}
