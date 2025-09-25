package com.sanedge.payment_gateway.repository.saldo.stats;

import com.sanedge.payment_gateway.models.saldo.Saldo;
import com.sanedge.payment_gateway.models.saldo.SaldoMonthTotalBalance;
import com.sanedge.payment_gateway.models.saldo.SaldoYearTotalBalance;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SaldoTotalAmountRepository extends JpaRepository<Saldo, Long> {
    @Query(value = """
            WITH date_range AS (
                SELECT
                    make_date(:startYear, :startMonth, 1) AS start_date,
                    make_date(:endYear, :endMonth, 1) AS end_date
            ),
            complete_months AS (
                SELECT
                    EXTRACT(YEAR FROM m)::int AS year,
                    EXTRACT(MONTH FROM m)::int AS month
                FROM date_range,
                LATERAL generate_series(
                    date_range.start_date,
                    date_range.end_date,
                    interval '1 month'
                ) AS m
            ),
            monthly_totals AS (
                SELECT
                    EXTRACT(YEAR FROM s.created_at)::int AS year,
                    EXTRACT(MONTH FROM s.created_at)::int AS month,
                    COALESCE(SUM(s.total_balance), 0)::bigint AS total_balance
                FROM saldos s
                WHERE s.deleted_at IS NULL
                  AND s.created_at >= (SELECT start_date FROM date_range)
                  AND s.created_at <= (SELECT end_date FROM date_range) + interval '1 month' - interval '1 second'
                GROUP BY EXTRACT(YEAR FROM s.created_at), EXTRACT(MONTH FROM s.created_at)
            )
            SELECT
                cm.year::text AS year,
                TO_CHAR(TO_DATE(cm.month::text, 'MM'), 'Mon') AS month,
                COALESCE(mt.total_balance, 0)::bigint AS total_balance
            FROM complete_months cm
            LEFT JOIN monthly_totals mt
                ON cm.year = mt.year
                AND cm.month = mt.month
            ORDER BY cm.year DESC, cm.month DESC
            """, nativeQuery = true)
    List<SaldoMonthTotalBalance> findMonthlyTotalSaldoBalance(
            @Param("startYear") Integer startYear,
            @Param("startMonth") Integer startMonth,
            @Param("endYear") Integer endYear,
            @Param("endMonth") Integer endMonth);

    @Query(value = """
            WITH years AS (
                SELECT generate_series(:year - 1, :year) AS y
            )
            SELECT
                y::text AS year,
                COALESCE(SUM(s.total_balance), 0)::bigint AS totalBalance
            FROM years y
            LEFT JOIN saldos s
                ON EXTRACT(YEAR FROM s.created_at) = y
                AND s.deleted_at IS NULL
            GROUP BY y
            ORDER BY y DESC
            """, nativeQuery = true)
    List<SaldoYearTotalBalance> findYearlyTotalSaldoBalance(@Param("year") int year);
}
