package com.sanedge.payment_gateway.repository.saldo.stats;

import com.sanedge.payment_gateway.models.saldo.Saldo;
import com.sanedge.payment_gateway.models.saldo.SaldoMonthBalance;
import com.sanedge.payment_gateway.models.saldo.SaldoYearBalance;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SaldoBalanceRepository extends JpaRepository<Saldo, Long> {
    @Query(value = """
            WITH months AS (
                SELECT generate_series(
                    date_trunc('year', make_date(:year,1,1)),
                    date_trunc('year', make_date(:year,1,1)) + interval '1 year' - interval '1 month',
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
            GROUP BY
                m.month
            ORDER BY
                m.month
            """, nativeQuery = true)
    List<SaldoMonthBalance> findMonthlySaldoBalances(@Param("year") int year);

    @Query(value = """
            WITH last_five_years AS (
                SELECT
                    EXTRACT(YEAR FROM s.created_at)::text AS year,
                    COALESCE(SUM(s.total_balance), 0)::bigint AS totalBalance
                FROM
                    saldos s
                WHERE
                    s.deleted_at IS NULL
                    AND EXTRACT(YEAR FROM s.created_at) BETWEEN :year - 4 AND :year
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
    List<SaldoYearBalance> findYearlySaldoBalances(@Param("year") int year);
}
