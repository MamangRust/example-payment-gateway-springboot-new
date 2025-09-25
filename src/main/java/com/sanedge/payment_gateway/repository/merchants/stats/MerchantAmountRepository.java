package com.sanedge.payment_gateway.repository.merchants.stats;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.sanedge.payment_gateway.models.merchants.Merchant;
import com.sanedge.payment_gateway.models.merchants.MerchantMonthlyAmount;
import com.sanedge.payment_gateway.models.merchants.MerchantYearlyAmount;

@Repository
public interface MerchantAmountRepository extends JpaRepository<Merchant, Long> {

    @Query(value = """
            WITH months AS (
                SELECT generate_series(
                    make_date(:year, 1, 1),
                    make_date(:year, 1, 1) + interval '1 year' - interval '1 month',
                    interval '1 month'
                ) AS month
            )
            SELECT
                TO_CHAR(m.month, 'Mon') AS month,
                COALESCE(SUM(t.amount), 0)::bigint AS totalAmount
            FROM
                months m
            LEFT JOIN
                transactions t ON EXTRACT(MONTH FROM t.transaction_time) = EXTRACT(MONTH FROM m.month)
                AND EXTRACT(YEAR FROM t.transaction_time) = EXTRACT(YEAR FROM m.month)
                AND t.deleted_at IS NULL
            LEFT JOIN
                merchants mch ON t.merchant_id = mch.merchant_id
                AND mch.deleted_at IS NULL
            GROUP BY
                m.month
            ORDER BY
                m.month
            """, nativeQuery = true)
    List<MerchantMonthlyAmount> findMonthlyAmount(@Param("year") int year);

    @Query(value = """
            WITH years AS (
                SELECT generate_series(:year - 4, :year, 1) AS year
            )
            SELECT
                y.year::text AS year,
                COALESCE(SUM(t.amount), 0)::bigint AS totalAmount
            FROM years y
            LEFT JOIN transactions t
                ON EXTRACT(YEAR FROM t.transaction_time)::int = y.year
                AND t.deleted_at IS NULL
            LEFT JOIN merchants m
                ON t.merchant_id = m.merchant_id
                AND m.deleted_at IS NULL
            GROUP BY y.year
            ORDER BY y.year
            """, nativeQuery = true)
    List<MerchantYearlyAmount> findYearlyAmount(@Param("year") int year);
}
