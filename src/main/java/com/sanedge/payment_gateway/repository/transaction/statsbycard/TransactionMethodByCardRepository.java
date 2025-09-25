package com.sanedge.payment_gateway.repository.transaction.statsbycard;

import com.sanedge.payment_gateway.models.transaction.Transaction;
import com.sanedge.payment_gateway.models.transaction.TransactionMonthMethod;
import com.sanedge.payment_gateway.models.transaction.TransactionYearMethod;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface TransactionMethodByCardRepository extends JpaRepository<Transaction, Long> {
    @Query(value = """
            WITH months AS (
                SELECT generate_series(
                    make_date(:year, 1, 1),
                    make_date(:year, 12, 1),
                    interval '1 month'
                ) AS month
            ),
            payment_methods AS (
                SELECT DISTINCT payment_method
                FROM transactions t
                WHERE t.deleted_at IS NULL
                  AND t.card_number = :cardNumber
            )
            SELECT
                TO_CHAR(m.month, 'Mon') AS month,
                pm.payment_method AS paymentMethod,
                COALESCE(COUNT(t.transaction_id), 0)::int AS totalTransactions,
                COALESCE(SUM(t.amount), 0)::bigint AS totalAmount
            FROM months m
            CROSS JOIN payment_methods pm
            LEFT JOIN transactions t
                ON EXTRACT(MONTH FROM t.transaction_time) = EXTRACT(MONTH FROM m.month)
                AND EXTRACT(YEAR FROM t.transaction_time) = EXTRACT(YEAR FROM m.month)
                AND t.payment_method = pm.payment_method
                AND t.card_number = :cardNumber
                AND t.deleted_at IS NULL
            GROUP BY m.month, pm.payment_method
            ORDER BY m.month, pm.payment_method
            """, nativeQuery = true)
    List<TransactionMonthMethod> findMonthlyPaymentMethodsByCard(
            @Param("cardNumber") String cardNumber,
            @Param("year") int year);

    @Query(value = """
            WITH years AS (
                SELECT generate_series(:endYear - 4, :endYear, 1) AS year
            ),
            payment_methods AS (
                SELECT DISTINCT payment_method
                FROM transactions t
                WHERE t.deleted_at IS NULL
                  AND t.card_number = :cardNumber
            )
            SELECT
                y.year::text AS year,
                pm.payment_method AS paymentMethod,
                COALESCE(COUNT(t.transaction_id), 0)::int AS totalTransactions,
                COALESCE(SUM(t.amount), 0)::bigint AS totalAmount
            FROM years y
            CROSS JOIN payment_methods pm
            LEFT JOIN transactions t
                ON EXTRACT(YEAR FROM t.transaction_time) = y.year
                AND t.payment_method = pm.payment_method
                AND t.card_number = :cardNumber
                AND t.deleted_at IS NULL
            GROUP BY y.year, pm.payment_method
            ORDER BY y.year, pm.payment_method
            """, nativeQuery = true)
    List<TransactionYearMethod> findYearlyPaymentMethodsByCard(
            @Param("cardNumber") String cardNumber,
            @Param("endYear") int endYear);
}
