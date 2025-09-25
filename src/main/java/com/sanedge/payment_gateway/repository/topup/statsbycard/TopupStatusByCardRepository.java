package com.sanedge.payment_gateway.repository.topup.statsbycard;

import com.sanedge.payment_gateway.models.topup.TopupMonthStatusSuccess;
import com.sanedge.payment_gateway.models.topup.Topup;
import com.sanedge.payment_gateway.models.topup.TopupMonthStatusFailed;
import com.sanedge.payment_gateway.models.topup.TopupYearStatusSuccess;
import com.sanedge.payment_gateway.models.topup.TopupYearStatusFailed;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TopupStatusByCardRepository extends JpaRepository<Topup, Long> {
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
                COALESCE(SUM(CASE WHEN t.status = 'success' THEN 1 ELSE 0 END), 0)::int AS total_success,
                COALESCE(SUM(CASE WHEN t.status = 'success' THEN t.topup_amount ELSE 0 END), 0)::bigint AS totalAmount
            FROM months m
            LEFT JOIN topups t
                ON EXTRACT(MONTH FROM t.topup_time) = EXTRACT(MONTH FROM m.month)
                AND EXTRACT(YEAR FROM t.topup_time) = EXTRACT(YEAR FROM m.month)
                AND t.card_number = :cardNumber
                AND t.deleted_at IS NULL
            GROUP BY m.month
            ORDER BY m.month
            """, nativeQuery = true)
    List<TopupMonthStatusSuccess> findMonthTopupStatusSuccessByCard(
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
                COALESCE(SUM(CASE WHEN t.status = 'failed' THEN 1 ELSE 0 END), 0)::int AS total_failed,
                COALESCE(SUM(CASE WHEN t.status = 'failed' THEN t.topup_amount ELSE 0 END), 0)::bigint AS totalAmount
            FROM months m
            LEFT JOIN topups t
                ON EXTRACT(MONTH FROM t.topup_time) = EXTRACT(MONTH FROM m.month)
                AND EXTRACT(YEAR FROM t.topup_time) = EXTRACT(YEAR FROM m.month)
                AND t.card_number = :cardNumber
                AND t.deleted_at IS NULL
            GROUP BY m.month
            ORDER BY m.month
            """, nativeQuery = true)
    List<TopupMonthStatusFailed> findMonthTopupStatusFailedByCard(
            @Param("cardNumber") String cardNumber,
            @Param("startYear") int startYear,
            @Param("startMonth") int startMonth,
            @Param("endYear") int endYear,
            @Param("endMonth") int endMonth);

    @Query(value = """
            WITH yearly_data AS (
                SELECT
                    EXTRACT(YEAR FROM t.topup_time)::text AS year,
                    COUNT(*) AS total_success,
                    COALESCE(SUM(t.topup_amount), 0)::bigint AS totalAmount
                FROM topups t
                WHERE t.deleted_at IS NULL
                  AND t.status = 'success'
                  AND t.card_number = :cardNumber
                  AND (EXTRACT(YEAR FROM t.topup_time) = :year OR EXTRACT(YEAR FROM t.topup_time) = :year - 1)
                GROUP BY EXTRACT(YEAR FROM t.topup_time)
            ), formatted_data AS (
                SELECT year, total_success::int, totalAmount::bigint FROM yearly_data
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
    List<TopupYearStatusSuccess> findYearlyTopupStatusSuccessByCard(
            @Param("cardNumber") String cardNumber,
            @Param("year") int year);

    @Query(value = """
            WITH yearly_data AS (
                SELECT
                    EXTRACT(YEAR FROM t.topup_time)::text AS year,
                    COUNT(*) AS total_failed,
                    COALESCE(SUM(t.topup_amount), 0)::bigint AS totalAmount
                FROM topups t
                WHERE t.deleted_at IS NULL
                  AND t.status = 'failed'
                  AND t.card_number = :cardNumber
                  AND (EXTRACT(YEAR FROM t.topup_time) = :year OR EXTRACT(YEAR FROM t.topup_time) = :year - 1)
                GROUP BY EXTRACT(YEAR FROM t.topup_time)
            ), formatted_data AS (
                SELECT year, total_failed::int, totalAmount::bigint FROM yearly_data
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
    List<TopupYearStatusFailed> findYearlyTopupStatusFailedByCard(
            @Param("cardNumber") String cardNumber,
            @Param("year") int year);
}
