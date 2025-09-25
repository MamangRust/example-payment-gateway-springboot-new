package com.sanedge.payment_gateway.repository.topup.stats;

import com.sanedge.payment_gateway.models.topup.Topup;
import com.sanedge.payment_gateway.models.topup.TopupMonthMethod;
import com.sanedge.payment_gateway.models.topup.TopupYearMethod;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TopupMethodRepository extends JpaRepository<Topup, Long> {
    @Query(value = """
            WITH months AS (
                SELECT generate_series(
                    make_date(:year, 1, 1),
                    make_date(:year, 12, 1),
                    interval '1 month'
                ) AS month
            ),
            topup_methods AS (
                SELECT DISTINCT topup_method
                FROM topups
                WHERE deleted_at IS NULL
            )
            SELECT
                TO_CHAR(m.month, 'Mon') AS month,
                tm.topup_method AS topupMethod,
                COALESCE(COUNT(t.topup_id), 0)::int AS totalTopups,
                COALESCE(SUM(t.topup_amount), 0)::bigint AS totalAmount
            FROM months m
            CROSS JOIN topup_methods tm
            LEFT JOIN topups t
                ON EXTRACT(MONTH FROM t.topup_time) = EXTRACT(MONTH FROM m.month)
                AND EXTRACT(YEAR FROM t.topup_time) = EXTRACT(YEAR FROM m.month)
                AND t.topup_method = tm.topup_method
                AND t.deleted_at IS NULL
            GROUP BY m.month, tm.topup_method
            ORDER BY m.month, tm.topup_method
            """, nativeQuery = true)
    List<TopupMonthMethod> findMonthlyTopupMethods(@Param("year") int year);

    @Query(value = """
            WITH years AS (
                SELECT generate_series(:year - 4, :year, 1) AS year
            ),
            topup_methods AS (
                SELECT DISTINCT topup_method
                FROM topups
                WHERE deleted_at IS NULL
            )
            SELECT
                y.year::text AS year,
                tm.topup_method AS topupMethod,
                COALESCE(COUNT(t.topup_id), 0)::int AS totalTopups,
                COALESCE(SUM(t.topup_amount), 0)::bigint AS totalAmount
            FROM years y
            CROSS JOIN topup_methods tm
            LEFT JOIN topups t
                ON EXTRACT(YEAR FROM t.topup_time) = y.year
                AND t.topup_method = tm.topup_method
                AND t.deleted_at IS NULL
            GROUP BY y.year, tm.topup_method
            ORDER BY y.year, tm.topup_method
            """, nativeQuery = true)
    List<TopupYearMethod> findYearlyTopupMethods(@Param("year") int year);
}
