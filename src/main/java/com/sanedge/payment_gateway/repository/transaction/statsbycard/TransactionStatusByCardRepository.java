package com.sanedge.payment_gateway.repository.transaction.statsbycard;

import com.sanedge.payment_gateway.models.transaction.TransactionMonthStatusSuccess;
import com.sanedge.payment_gateway.models.transaction.Transaction;
import com.sanedge.payment_gateway.models.transaction.TransactionMonthStatusFailed;
import com.sanedge.payment_gateway.models.transaction.TransactionYearStatusSuccess;
import com.sanedge.payment_gateway.models.transaction.TransactionYearStatusFailed;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TransactionStatusByCardRepository extends JpaRepository<Transaction, Long> {
    @Query(value = """
            WITH months AS (
                SELECT generate_series(
                    make_date(:startYear, :startMonth, 1),
                    make_date(:endYear, :endMonth, 1),
                    interval '1 month'
                ) AS month
            )
            SELECT
                TO_CHAR(m.month, 'YYYY') AS year,
                TO_CHAR(m.month, 'Mon') AS month,
                COALESCE(SUM(CASE WHEN t.status = 'success' THEN 1 ELSE 0 END), 0)::int AS totalSuccess,
                COALESCE(SUM(CASE WHEN t.status = 'success' THEN t.amount ELSE 0 END), 0)::bigint AS totalAmount
            FROM months m
            LEFT JOIN transactions t
                ON EXTRACT(MONTH FROM t.transaction_time) = EXTRACT(MONTH FROM m.month)
                AND EXTRACT(YEAR FROM t.transaction_time) = EXTRACT(YEAR FROM m.month)
                AND t.card_number = :cardNumber
                AND t.deleted_at IS NULL
            GROUP BY m.month
            ORDER BY m.month
            """, nativeQuery = true)
    List<TransactionMonthStatusSuccess> findMonthTransactionStatusSuccessByCard(
            @Param("cardNumber") String cardNumber,
            @Param("startYear") int startYear,
            @Param("startMonth") int startMonth,
            @Param("endYear") int endYear,
            @Param("endMonth") int endMonth);

    @Query(value = """
            WITH months AS (
                SELECT generate_series(
                    make_date(:startYear, :startMonth, 1),
                    make_date(:endYear, :endMonth, 1),
                    interval '1 month'
                ) AS month
            )
            SELECT
                TO_CHAR(m.month, 'YYYY') AS year,
                TO_CHAR(m.month, 'Mon') AS month,
                COALESCE(SUM(CASE WHEN t.status = 'failed' THEN 1 ELSE 0 END), 0)::int AS totalFailed,
                COALESCE(SUM(CASE WHEN t.status = 'failed' THEN t.amount ELSE 0 END), 0)::bigint AS totalAmount
            FROM months m
            LEFT JOIN transactions t
                ON EXTRACT(MONTH FROM t.transaction_time) = EXTRACT(MONTH FROM m.month)
                AND EXTRACT(YEAR FROM t.transaction_time) = EXTRACT(YEAR FROM m.month)
                AND t.card_number = :cardNumber
                AND t.deleted_at IS NULL
            GROUP BY m.month
            ORDER BY m.month
            """, nativeQuery = true)
    List<TransactionMonthStatusFailed> findMonthTransactionStatusFailedByCard(
            @Param("cardNumber") String cardNumber,
            @Param("startYear") int startYear,
            @Param("startMonth") int startMonth,
            @Param("endYear") int endYear,
            @Param("endMonth") int endMonth);

    @Query(value = """
            WITH yearly_data AS (
                SELECT
                    EXTRACT(YEAR FROM t.transaction_time)::text AS year,
                    COUNT(*) AS total_success,
                    COALESCE(SUM(t.amount), 0)::bigint AS totalAmount
                FROM transactions t
                WHERE t.deleted_at IS NULL
                  AND t.status = 'success'
                  AND t.card_number = :cardNumber
                  AND (EXTRACT(YEAR FROM t.transaction_time) = :year OR EXTRACT(YEAR FROM t.transaction_time) = :year - 1)
                GROUP BY EXTRACT(YEAR FROM t.transaction_time)
            ), formatted_data AS (
                SELECT year::text, total_success::int, totalAmount::bigint FROM yearly_data
                UNION ALL
                SELECT CAST(:year AS text), 0, 0
                WHERE NOT EXISTS (SELECT 1 FROM yearly_data WHERE year = CAST(:year AS text))
                UNION ALL
                SELECT CAST(:year - 1 AS text), 0, 0
                WHERE NOT EXISTS (SELECT 1 FROM yearly_data WHERE year = CAST(:year - 1 AS text))
            )
            SELECT * FROM formatted_data
            ORDER BY year DESC
            """, nativeQuery = true)
    List<TransactionYearStatusSuccess> findYearlyTransactionStatusSuccessByCard(
            @Param("cardNumber") String cardNumber,
            @Param("year") int year);

    @Query(value = """
            WITH yearly_data AS (
                SELECT
                    EXTRACT(YEAR FROM t.transaction_time)::text AS year,
                    COUNT(*) AS total_failed,
                    COALESCE(SUM(t.amount), 0)::bigint AS totalAmount
                FROM transactions t
                WHERE t.deleted_at IS NULL
                  AND t.status = 'failed'
                  AND t.card_number = :cardNumber
                  AND (EXTRACT(YEAR FROM t.transaction_time) = :year OR EXTRACT(YEAR FROM t.transaction_time) = :year - 1)
                GROUP BY EXTRACT(YEAR FROM t.transaction_time)
            ), formatted_data AS (
                SELECT year::text, total_failed::int, totalAmount::bigint FROM yearly_data
                UNION ALL
                SELECT CAST(:year AS text), 0, 0
                WHERE NOT EXISTS (SELECT 1 FROM yearly_data WHERE year = CAST(:year AS text))
                UNION ALL
                SELECT CAST(:year - 1 AS text), 0, 0
                WHERE NOT EXISTS (SELECT 1 FROM yearly_data WHERE year = CAST(:year - 1 AS text))
            )
            SELECT * FROM formatted_data
            ORDER BY year DESC
            """, nativeQuery = true)
    List<TransactionYearStatusFailed> findYearlyTransactionStatusFailedByCard(
            @Param("cardNumber") String cardNumber,
            @Param("year") int year);
}
