package com.sanedge.payment_gateway.repository.merchants.statsbyapikey;

import com.sanedge.payment_gateway.models.merchants.Merchant;
import com.sanedge.payment_gateway.models.merchants.MerchantMonthlyPaymentMethod;
import com.sanedge.payment_gateway.models.merchants.MerchantYearlyPaymentMethod;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MerchantMethodByApiKeyRepository extends JpaRepository<Merchant, Long> {

    @Query(value = """
            WITH months AS (
                SELECT generate_series(
                    make_date(:year, 1, 1),
                    make_date(:year, 1, 1) + interval '1 year' - interval '1 month',
                    interval '1 month'
                ) AS month
            ),
            payment_methods AS (
                SELECT DISTINCT payment_method
                FROM transactions t
                INNER JOIN merchants mch ON t.merchant_id = mch.merchant_id
                WHERE t.deleted_at IS NULL
                  AND mch.deleted_at IS NULL
                  AND mch.api_key = :apiKey
            )
            SELECT
                TO_CHAR(m.month, 'Mon') AS month,
                pm.payment_method AS paymentMethod,
                COALESCE(SUM(t.amount), 0)::bigint AS totalAmount
            FROM
                months m
            CROSS JOIN
                payment_methods pm
            LEFT JOIN
                transactions t ON EXTRACT(MONTH FROM t.transaction_time) = EXTRACT(MONTH FROM m.month)
                AND EXTRACT(YEAR FROM t.transaction_time) = EXTRACT(YEAR FROM m.month)
                AND t.payment_method = pm.payment_method
                AND t.deleted_at IS NULL
            LEFT JOIN
                merchants mch ON t.merchant_id = mch.merchant_id
                AND mch.deleted_at IS NULL
                AND mch.api_key = :apiKey
            GROUP BY
                m.month,
                pm.payment_method
            ORDER BY
                m.month,
                pm.payment_method
            """, nativeQuery = true)
    List<MerchantMonthlyPaymentMethod> findMonthlyPaymentMethodsByApiKey(
            @Param("apiKey") String apiKey,
            @Param("year") int year);

    @Query(value = """
            WITH years AS (
                SELECT generate_series(:endYear - 4, :endYear, 1) AS year
            ),
            payment_methods AS (
                SELECT DISTINCT payment_method
                FROM transactions t
                INNER JOIN merchants mch ON t.merchant_id = mch.merchant_id
                WHERE t.deleted_at IS NULL
                  AND mch.deleted_at IS NULL
                  AND mch.api_key = :apiKey
            )
            SELECT
                y.year::text AS year,
                pm.payment_method AS paymentMethod,
                COALESCE(SUM(t.amount), 0)::bigint AS totalAmount
            FROM years y
            CROSS JOIN payment_methods pm
            LEFT JOIN transactions t
                ON EXTRACT(YEAR FROM t.transaction_time)::int = y.year
                AND t.payment_method = pm.payment_method
                AND t.deleted_at IS NULL
            LEFT JOIN merchants m
                ON t.merchant_id = m.merchant_id
                AND m.deleted_at IS NULL
                AND m.api_key = :apiKey
            GROUP BY y.year, pm.payment_method
            ORDER BY y.year ASC, pm.payment_method ASC
            """, nativeQuery = true)
    List<MerchantYearlyPaymentMethod> findYearlyPaymentMethodsByApiKey(
            @Param("apiKey") String apiKey,
            @Param("endYear") int endYear);
}
