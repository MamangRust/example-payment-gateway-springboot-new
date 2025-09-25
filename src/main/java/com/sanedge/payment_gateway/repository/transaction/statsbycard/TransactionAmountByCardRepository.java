package com.sanedge.payment_gateway.repository.transaction.statsbycard;

import com.sanedge.payment_gateway.models.transaction.Transaction;
import com.sanedge.payment_gateway.models.transaction.TransactionMonthAmount;
import com.sanedge.payment_gateway.models.transaction.TransactionYearAmount;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface TransactionAmountByCardRepository extends JpaRepository<Transaction, Long> {
    @Query(value = """
            WITH months AS (
                SELECT generate_series(
                    date_trunc('year', make_date(:year, 1, 1)),
                    date_trunc('year', make_date(:year, 1, 1)) + interval '1 year' - interval '1 month',
                    interval '1 month'
                ) AS month
            )
            SELECT
                TO_CHAR(m.month, 'Mon') AS month,
                COALESCE(SUM(t.amount), 0)::bigint AS totalAmount
            FROM months m
            LEFT JOIN transactions t
                ON EXTRACT(MONTH FROM t.transaction_time) = EXTRACT(MONTH FROM m.month)
                AND EXTRACT(YEAR FROM t.transaction_time) = EXTRACT(YEAR FROM m.month)
                AND t.card_number = :cardNumber
                AND t.deleted_at IS NULL
            GROUP BY m.month
            ORDER BY m.month
            """, nativeQuery = true)
    List<TransactionMonthAmount> findMonthlyAmountsByCard(
            @Param("cardNumber") String cardNumber,
            @Param("year") int year);

    @Query(value = """
            WITH yearly AS (
                SELECT generate_series(:endYear - 4, :endYear, 1) AS year
            )
            SELECT
                y.year::text AS year,
                COALESCE(SUM(t.amount), 0)::bigint AS totalAmount
            FROM yearly y
            LEFT JOIN transactions t
                ON EXTRACT(YEAR FROM t.transaction_time) = y.year
                AND t.card_number = :cardNumber
                AND t.deleted_at IS NULL
            GROUP BY y.year
            ORDER BY y.year
            """, nativeQuery = true)
    List<TransactionYearAmount> findYearlyAmountsByCard(
            @Param("cardNumber") String cardNumber,
            @Param("endYear") int endYear);
}
