package com.sanedge.payment_gateway.repository.transfer.statsbycard;

import com.sanedge.payment_gateway.models.transfer.TransferMonthStatusSuccess;
import com.sanedge.payment_gateway.models.transfer.Transfer;
import com.sanedge.payment_gateway.models.transfer.TransferMonthStatusFailed;
import com.sanedge.payment_gateway.models.transfer.TransferYearStatusSuccess;
import com.sanedge.payment_gateway.models.transfer.TransferYearStatusFailed;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TransferStatusByCardRepository extends JpaRepository<Transfer, Long> {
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
                COALESCE(SUM(CASE WHEN t.status = 'success' THEN t.transfer_amount ELSE 0 END), 0)::bigint AS totalAmount
            FROM months m
            LEFT JOIN transfers t
                ON EXTRACT(MONTH FROM t.transfer_time) = EXTRACT(MONTH FROM m.month)
                AND EXTRACT(YEAR FROM t.transfer_time) = EXTRACT(YEAR FROM m.month)
                AND (t.transfer_from = :cardNumber OR t.transfer_to = :cardNumber)
                AND t.deleted_at IS NULL
            GROUP BY m.month
            ORDER BY m.month
            """, nativeQuery = true)
    List<TransferMonthStatusSuccess> findMonthTransferStatusSuccessByCard(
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
                COALESCE(SUM(CASE WHEN t.status = 'failed' THEN t.transfer_amount ELSE 0 END), 0)::bigint AS totalAmount
            FROM months m
            LEFT JOIN transfers t
                ON EXTRACT(MONTH FROM t.transfer_time) = EXTRACT(MONTH FROM m.month)
                AND EXTRACT(YEAR FROM t.transfer_time) = EXTRACT(YEAR FROM m.month)
                AND (t.transfer_from = :cardNumber OR t.transfer_to = :cardNumber)
                AND t.deleted_at IS NULL
            GROUP BY m.month
            ORDER BY m.month
            """, nativeQuery = true)
    List<TransferMonthStatusFailed> findMonthTransferStatusFailedByCard(
            @Param("cardNumber") String cardNumber,
            @Param("startYear") int startYear,
            @Param("startMonth") int startMonth,
            @Param("endYear") int endYear,
            @Param("endMonth") int endMonth);

    @Query(value = """
            WITH yearly_data AS (
                SELECT
                    EXTRACT(YEAR FROM t.transfer_time)::text AS year,
                    COUNT(*) AS total_success,
                    COALESCE(SUM(t.transfer_amount), 0)::bigint AS totalAmount
                FROM transfers t
                WHERE t.deleted_at IS NULL
                  AND t.status = 'success'
                  AND (t.transfer_from = :cardNumber OR t.transfer_to = :cardNumber)
                  AND (EXTRACT(YEAR FROM t.transfer_time) = :year OR EXTRACT(YEAR FROM t.transfer_time) = :year - 1)
                GROUP BY EXTRACT(YEAR FROM t.transfer_time)
            ), formatted_data AS (
                SELECT year::text, total_success::int, totalAmount::bigint FROM yearly_data
                UNION ALL
                SELECT CAST(:year AS text), 0, 0 WHERE NOT EXISTS (SELECT 1 FROM yearly_data WHERE year = CAST(:year AS text))
                UNION ALL
                SELECT CAST(:year - 1 AS text), 0, 0 WHERE NOT EXISTS (SELECT 1 FROM yearly_data WHERE year = CAST(:year - 1 AS text))
            )
            SELECT * FROM formatted_data
            ORDER BY year DESC
            """, nativeQuery = true)
    List<TransferYearStatusSuccess> findYearlyTransferStatusSuccessByCard(
            @Param("cardNumber") String cardNumber,
            @Param("year") int year);

    @Query(value = """
            WITH yearly_data AS (
                SELECT
                    EXTRACT(YEAR FROM t.transfer_time)::text AS year,
                    COUNT(*) AS total_failed,
                    COALESCE(SUM(t.transfer_amount), 0)::bigint AS totalAmount
                FROM transfers t
                WHERE t.deleted_at IS NULL
                  AND t.status = 'failed'
                  AND (t.transfer_from = :cardNumber OR t.transfer_to = :cardNumber)
                  AND (EXTRACT(YEAR FROM t.transfer_time) = :year OR EXTRACT(YEAR FROM t.transfer_time) = :year - 1)
                GROUP BY EXTRACT(YEAR FROM t.transfer_time)
            ), formatted_data AS (
                SELECT year::text, total_failed::int, totalAmount::bigint FROM yearly_data
                UNION ALL
                SELECT CAST(:year AS text), 0, 0 WHERE NOT EXISTS (SELECT 1 FROM yearly_data WHERE year = CAST(:year AS text))
                UNION ALL
                SELECT CAST(:year - 1 AS text), 0, 0 WHERE NOT EXISTS (SELECT 1 FROM yearly_data WHERE year = CAST(:year - 1 AS text))
            )
            SELECT * FROM formatted_data
            ORDER BY year DESC
            """, nativeQuery = true)
    List<TransferYearStatusFailed> findYearlyTransferStatusFailedByCard(
            @Param("cardNumber") String cardNumber,
            @Param("year") int year);

}
