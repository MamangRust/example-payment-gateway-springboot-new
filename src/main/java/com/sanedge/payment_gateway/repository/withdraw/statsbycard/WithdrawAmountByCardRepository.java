package com.sanedge.payment_gateway.repository.withdraw.statsbycard;

import com.sanedge.payment_gateway.models.withdraw.Withdraw;
import com.sanedge.payment_gateway.models.withdraw.WithdrawMonthlyAmount;
import com.sanedge.payment_gateway.models.withdraw.WithdrawYearlyAmount;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface WithdrawAmountByCardRepository extends JpaRepository<Withdraw, Long> {
    @Query(value = """
            WITH months AS (
                SELECT generate_series(
                    make_date(:year, 1, 1),
                    make_date(:year, 12, 1),
                    interval '1 month'
                ) AS month
            )
            SELECT
                TO_CHAR(m.month, 'Mon') AS month,
                COALESCE(SUM(w.withdraw_amount), 0)::bigint AS totalAmount
            FROM months m
            LEFT JOIN withdraws w
                ON EXTRACT(MONTH FROM w.withdraw_time) = EXTRACT(MONTH FROM m.month)
                AND EXTRACT(YEAR FROM w.withdraw_time) = EXTRACT(YEAR FROM m.month)
                AND w.card_number = :cardNumber
                AND w.deleted_at IS NULL
            GROUP BY m.month
            ORDER BY m.month
            """, nativeQuery = true)
    List<WithdrawMonthlyAmount> findMonthlyWithdrawsByCard(
            @Param("cardNumber") String cardNumber,
            @Param("year") int year);

    @Query(value = """
            SELECT
                EXTRACT(YEAR FROM w.withdraw_time)::text AS year,
                COALESCE(SUM(w.withdraw_amount), 0)::bigint AS totalAmount
            FROM withdraws w
            WHERE w.deleted_at IS NULL
              AND w.card_number = :cardNumber
              AND EXTRACT(YEAR FROM w.withdraw_time) >= :year - 4
              AND EXTRACT(YEAR FROM w.withdraw_time) <= :year
            GROUP BY EXTRACT(YEAR FROM w.withdraw_time)
            ORDER BY year
            """, nativeQuery = true)
    List<WithdrawYearlyAmount> findYearlyWithdrawsByCard(
            @Param("cardNumber") String cardNumber,
            @Param("year") Integer year);
}
