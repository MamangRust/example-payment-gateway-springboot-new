package com.sanedge.payment_gateway.repository.card.stats;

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
public interface CardTransferAmountRepository extends JpaRepository<Card, Long> {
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
                COALESCE(SUM(t.transfer_amount), 0)::bigint AS totalAmount
            FROM months m
            LEFT JOIN transfers t
                ON EXTRACT(MONTH FROM t.transfer_time) = EXTRACT(MONTH FROM m.month)
               AND EXTRACT(YEAR FROM t.transfer_time) = EXTRACT(YEAR FROM m.month)
               AND t.deleted_at IS NULL
            GROUP BY m.month
            ORDER BY m.month
            """, nativeQuery = true)
    List<CardMonthAmount> getMonthlyTransferAmountSender(@Param("yearDate") LocalDate yearDate);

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
                COALESCE(SUM(t.transfer_amount), 0)::bigint AS totalAmount
            FROM months m
            LEFT JOIN transfers t
                ON EXTRACT(MONTH FROM t.transfer_time) = EXTRACT(MONTH FROM m.month)
               AND EXTRACT(YEAR FROM t.transfer_time) = EXTRACT(YEAR FROM m.month)
               AND t.deleted_at IS NULL
            GROUP BY m.month
            ORDER BY m.month
            """, nativeQuery = true)
    List<CardMonthAmount> getMonthlyTransferAmountReceiver(@Param("yearDate") LocalDate yearDate);

    @Query(value = """
            WITH last_five_years AS (
                SELECT
                    EXTRACT(YEAR FROM t.transfer_time)::text AS year,
                    COALESCE(SUM(t.transfer_amount), 0)::bigint AS totalAmount
                FROM transfers t
                WHERE t.deleted_at IS NULL
                  AND EXTRACT(YEAR FROM t.transfer_time) >= :year - 4
                  AND EXTRACT(YEAR FROM t.transfer_time) <= :year
                GROUP BY EXTRACT(YEAR FROM t.transfer_time)
            )
            SELECT year, totalAmount FROM last_five_years ORDER BY year
            """, nativeQuery = true)
    List<CardYearAmount> getYearlyTransferAmountSender(@Param("year") Integer year);

    @Query(value = """
            WITH last_five_years AS (
                SELECT
                    EXTRACT(YEAR FROM t.transfer_time)::text AS year,
                    COALESCE(SUM(t.transfer_amount), 0)::bigint AS totalAmount
                FROM transfers t
                WHERE t.deleted_at IS NULL
                  AND EXTRACT(YEAR FROM t.transfer_time) >= :year - 4
                  AND EXTRACT(YEAR FROM t.transfer_time) <= :year
                GROUP BY EXTRACT(YEAR FROM t.transfer_time)
            )
            SELECT year, totalAmount FROM last_five_years ORDER BY year
            """, nativeQuery = true)
    List<CardYearAmount> getYearlyTransferAmountReceiver(@Param("year") Integer year);
}