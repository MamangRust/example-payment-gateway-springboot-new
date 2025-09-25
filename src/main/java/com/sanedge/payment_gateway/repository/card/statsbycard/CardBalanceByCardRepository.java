package com.sanedge.payment_gateway.repository.card.statsbycard;

import com.sanedge.payment_gateway.models.card.Card;
import com.sanedge.payment_gateway.models.card.CardMonthBalance;
import com.sanedge.payment_gateway.models.card.CardYearBalance;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface CardBalanceByCardRepository extends JpaRepository<Card, Long> {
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
                COALESCE(SUM(s.total_balance), 0)::bigint AS totalBalance
            FROM
                months m
            LEFT JOIN
                saldos s ON EXTRACT(MONTH FROM s.created_at) = EXTRACT(MONTH FROM m.month)
                AND EXTRACT(YEAR FROM s.created_at) = EXTRACT(YEAR FROM m.month)
                AND s.deleted_at IS NULL
            LEFT JOIN
                cards c ON s.card_number = c.card_number
                AND c.deleted_at IS NULL
                AND c.card_number = :cardNumber
            GROUP BY
                m.month
            ORDER BY
                m.month
            """, nativeQuery = true)
    List<CardMonthBalance> getMonthlyBalancesByCard(
            @Param("yearDate") LocalDate yearDate,
            @Param("cardNumber") String cardNumber);

    @Query(value = """
            WITH last_five_years AS (
                SELECT
                    EXTRACT(YEAR FROM s.created_at) AS year,
                    COALESCE(SUM(s.total_balance), 0)::bigint AS totalBalance
                FROM
                    saldos s
                JOIN
                    cards c ON s.card_number = c.card_number
                WHERE
                    s.deleted_at IS NULL AND c.deleted_at IS NULL
                    AND EXTRACT(YEAR FROM s.created_at) >= :year - 4
                    AND EXTRACT(YEAR FROM s.created_at) <= :year
                    AND c.card_number = :cardNumber
                GROUP BY
                    EXTRACT(YEAR FROM s.created_at)
            )
            SELECT
                year,
                totalBalance
            FROM
                last_five_years
            ORDER BY
                year
            """, nativeQuery = true)
    List<CardYearBalance> getYearlyBalancesByCard(
            @Param("year") Integer year,
            @Param("cardNumber") String cardNumber);
}