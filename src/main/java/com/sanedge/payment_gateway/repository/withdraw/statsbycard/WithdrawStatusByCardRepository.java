package com.sanedge.payment_gateway.repository.withdraw.statsbycard;

import com.sanedge.payment_gateway.models.withdraw.WithdrawMonthStatusSuccess;
import com.sanedge.payment_gateway.models.withdraw.Withdraw;
import com.sanedge.payment_gateway.models.withdraw.WithdrawMonthStatusFailed;
import com.sanedge.payment_gateway.models.withdraw.WithdrawYearStatusSuccess;
import com.sanedge.payment_gateway.models.withdraw.WithdrawYearStatusFailed;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface WithdrawStatusByCardRepository extends JpaRepository<Withdraw, Long> {

    @Query(value = """
            WITH months AS (
                SELECT generate_series(
                    make_date(:startYear, :startMonth, 1),
                    make_date(:endYear, :endMonth, 1),
                    interval '1 month'
                ) AS month
            )
            SELECT
                EXTRACT(YEAR FROM m.month)::text AS year,
                TO_CHAR(m.month, 'Mon') AS month,
                COALESCE(SUM(CASE WHEN w.status = 'success' THEN 1 ELSE 0 END), 0)::int AS totalSuccess,
                COALESCE(SUM(CASE WHEN w.status = 'success' THEN w.withdraw_amount ELSE 0 END), 0)::bigint AS totalAmount
            FROM months m
            LEFT JOIN withdraws w
                ON EXTRACT(MONTH FROM w.withdraw_time) = EXTRACT(MONTH FROM m.month)
                AND EXTRACT(YEAR FROM w.withdraw_time) = EXTRACT(YEAR FROM m.month)
                AND w.card_number = :cardNumber
                AND w.deleted_at IS NULL
            GROUP BY m.month
            ORDER BY m.month
            """, nativeQuery = true)
    List<WithdrawMonthStatusSuccess> findMonthWithdrawStatusSuccessByCard(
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
                EXTRACT(YEAR FROM m.month)::text AS year,
                TO_CHAR(m.month, 'Mon') AS month,
                COALESCE(SUM(CASE WHEN w.status = 'failed' THEN 1 ELSE 0 END), 0)::int AS totalFailed,
                COALESCE(SUM(CASE WHEN w.status = 'failed' THEN w.withdraw_amount ELSE 0 END), 0)::bigint AS totalAmount
            FROM months m
            LEFT JOIN withdraws w
                ON EXTRACT(MONTH FROM w.withdraw_time) = EXTRACT(MONTH FROM m.month)
                AND EXTRACT(YEAR FROM w.withdraw_time) = EXTRACT(YEAR FROM m.month)
                AND w.card_number = :cardNumber
                AND w.deleted_at IS NULL
            GROUP BY m.month
            ORDER BY m.month
            """, nativeQuery = true)
    List<WithdrawMonthStatusFailed> findMonthWithdrawStatusFailedByCard(
            @Param("cardNumber") String cardNumber,
            @Param("startYear") int startYear,
            @Param("startMonth") int startMonth,
            @Param("endYear") int endYear,
            @Param("endMonth") int endMonth);

    @Query(value = """
            WITH yearly_data AS (
                SELECT
                    EXTRACT(YEAR FROM w.withdraw_time)::integer AS year,
                    COUNT(*) AS total_success,
                    COALESCE(SUM(w.withdraw_amount), 0)::bigint AS totalAmount
                FROM withdraws w
                WHERE w.deleted_at IS NULL
                  AND w.status = 'success'
                  AND w.card_number = :cardNumber
                  AND (EXTRACT(YEAR FROM w.withdraw_time) = :year
                       OR EXTRACT(YEAR FROM w.withdraw_time) = :year - 1)
                GROUP BY EXTRACT(YEAR FROM w.withdraw_time)
            ), formatted_data AS (
                SELECT year::text, total_success::int, totalAmount::bigint FROM yearly_data
                UNION ALL
                SELECT CAST(:year AS text), 0, 0 WHERE NOT EXISTS (SELECT 1 FROM yearly_data WHERE year = :year)
                UNION ALL
                SELECT CAST(:year - 1 AS text), 0, 0 WHERE NOT EXISTS (SELECT 1 FROM yearly_data WHERE year = :year - 1)
            )
            SELECT * FROM formatted_data
            ORDER BY year DESC
            """, nativeQuery = true)
    List<WithdrawYearStatusSuccess> findYearlyWithdrawStatusSuccessByCard(
            @Param("cardNumber") String cardNumber,
            @Param("year") int year);

    @Query(value = """
            WITH yearly_data AS (
                SELECT
                    EXTRACT(YEAR FROM w.withdraw_time)::integer AS year,
                    COUNT(*) AS total_failed,
                    COALESCE(SUM(w.withdraw_amount), 0)::bigint AS totalAmount
                FROM withdraws w
                WHERE w.deleted_at IS NULL
                  AND w.status = 'failed'
                  AND w.card_number = :cardNumber
                  AND (EXTRACT(YEAR FROM w.withdraw_time) = :year
                       OR EXTRACT(YEAR FROM w.withdraw_time) = :year - 1)
                GROUP BY EXTRACT(YEAR FROM w.withdraw_time)
            ), formatted_data AS (
                SELECT year::text, total_failed::int, totalAmount::bigint FROM yearly_data
                UNION ALL
                SELECT CAST(:year AS text), 0, 0 WHERE NOT EXISTS (SELECT 1 FROM yearly_data WHERE year = :year)
                UNION ALL
                SELECT CAST(:year - 1 AS text), 0, 0 WHERE NOT EXISTS (SELECT 1 FROM yearly_data WHERE year = :year - 1)
            )
            SELECT * FROM formatted_data
            ORDER BY year DESC
            """, nativeQuery = true)
    List<WithdrawYearStatusFailed> findYearlyWithdrawStatusFailedByCard(
            @Param("cardNumber") String cardNumber,
            @Param("year") int year);

}