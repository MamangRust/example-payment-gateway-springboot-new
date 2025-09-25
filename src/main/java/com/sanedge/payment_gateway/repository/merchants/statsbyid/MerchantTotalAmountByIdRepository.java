package com.sanedge.payment_gateway.repository.merchants.statsbyid;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.sanedge.payment_gateway.models.merchants.Merchant;
import com.sanedge.payment_gateway.models.merchants.MerchantMonthlyTotalAmount;
import com.sanedge.payment_gateway.models.merchants.MerchantYearlyTotalAmount;

@Repository
public interface MerchantTotalAmountByIdRepository extends JpaRepository<Merchant, Long> {

    @Query(value = """
            WITH monthly_data AS (
                SELECT
                    EXTRACT(YEAR FROM t.transaction_time)::text AS year,
                    TO_CHAR(t.transaction_time, 'Mon') AS month,
                    COALESCE(SUM(t.amount), 0)::bigint AS totalAmount,
                    date_trunc('month', t.transaction_time) AS month_date
                FROM
                    transactions t
                INNER JOIN
                    merchants m ON t.merchant_id = m.merchant_id
                WHERE
                    t.deleted_at IS NULL
                    AND m.deleted_at IS NULL
                    AND m.merchant_id = :merchantId
                    AND t.transaction_time >= date_trunc('month', CAST(:date AS timestamp)) - interval '1 month'
                    AND t.transaction_time < date_trunc('month', CAST(:date AS timestamp)) + interval '1 month'
                GROUP BY
                    date_trunc('month', t.transaction_time),
                    EXTRACT(YEAR FROM t.transaction_time),
                    TO_CHAR(t.transaction_time, 'Mon')
            ),
            missing_months AS (
                SELECT
                    EXTRACT(YEAR FROM CAST(:date AS timestamp))::text AS year,
                    TO_CHAR(CAST(:date AS timestamp), 'Mon') AS month,
                    0::bigint AS totalAmount,
                    date_trunc('month', CAST(:date AS timestamp)) AS month_date
                WHERE NOT EXISTS (
                    SELECT 1 FROM monthly_data
                    WHERE month_date = date_trunc('month', CAST(:date AS timestamp))
                )
                UNION ALL
                SELECT
                    EXTRACT(YEAR FROM (date_trunc('month', CAST(:date AS timestamp)) - interval '1 month'))::text AS year,
                    TO_CHAR(date_trunc('month', CAST(:date AS timestamp)) - interval '1 month', 'Mon') AS month,
                    0::bigint AS totalAmount,
                    date_trunc('month', CAST(:date AS timestamp)) - interval '1 month' AS month_date
                WHERE NOT EXISTS (
                    SELECT 1 FROM monthly_data
                    WHERE month_date = date_trunc('month', CAST(:date AS timestamp)) - interval '1 month'
                )
            )
            SELECT year, month, totalAmount
            FROM (
                SELECT year, month, totalAmount, month_date FROM monthly_data
                UNION ALL
                SELECT year, month, totalAmount, month_date FROM missing_months
            ) combined
            ORDER BY month_date DESC
            """, nativeQuery = true)
    List<MerchantMonthlyTotalAmount> findMonthlyTotalAmountById(
            @Param("merchantId") Long merchantId,
            @Param("date") LocalDate date);

    @Query(value = """
            WITH yearly_data AS (
                SELECT
                    EXTRACT(YEAR FROM t.transaction_time)::text AS year,
                    COALESCE(SUM(t.amount), 0)::bigint AS totalAmount
                FROM
                    transactions t
                INNER JOIN
                    merchants m ON t.merchant_id = m.merchant_id
                WHERE
                    t.deleted_at IS NULL
                    AND m.deleted_at IS NULL
                    AND m.merchant_id = :merchantId
                    AND EXTRACT(YEAR FROM t.transaction_time)::int IN (:year, :previousYear)
                GROUP BY
                    EXTRACT(YEAR FROM t.transaction_time)
            ), formatted_data AS (
                SELECT year, totalAmount FROM yearly_data
                UNION ALL
                SELECT CAST(:year AS text) AS year, 0::bigint AS totalAmount
                WHERE NOT EXISTS (SELECT 1 FROM yearly_data WHERE year = CAST(:year AS text))
                UNION ALL
                SELECT CAST(:previousYear AS text) AS year, 0::bigint AS totalAmount
                WHERE NOT EXISTS (SELECT 1 FROM yearly_data WHERE year = CAST(:previousYear AS text))
            )
            SELECT year, totalAmount
            FROM formatted_data
            ORDER BY year DESC
            """, nativeQuery = true)
    List<MerchantYearlyTotalAmount> findYearlyTotalAmountById(
            @Param("merchantId") Long merchantId,
            @Param("year") int year,
            @Param("previousYear") int previousYear);

}
