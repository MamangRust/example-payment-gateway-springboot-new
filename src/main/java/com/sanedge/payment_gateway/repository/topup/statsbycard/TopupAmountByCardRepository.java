package com.sanedge.payment_gateway.repository.topup.statsbycard;

import com.sanedge.payment_gateway.models.topup.Topup;
import com.sanedge.payment_gateway.models.topup.TopupMonthAmount;
import com.sanedge.payment_gateway.models.topup.TopupYearAmount;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface TopupAmountByCardRepository extends JpaRepository<Topup, Long> {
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
                COALESCE(SUM(t.topup_amount), 0)::bigint AS totalAmount
            FROM months m
            LEFT JOIN topups t
                ON EXTRACT(MONTH FROM t.topup_time) = EXTRACT(MONTH FROM m.month)
                AND EXTRACT(YEAR FROM t.topup_time) = EXTRACT(YEAR FROM m.month)
                AND t.card_number = :cardNumber
                AND t.deleted_at IS NULL
            GROUP BY m.month
            ORDER BY m.month
            """, nativeQuery = true)
    List<TopupMonthAmount> findMonthlyTopupAmountsByCard(
            @Param("cardNumber") String cardNumber,
            @Param("year") int year);

    @Query(value = """
            WITH yearly AS (
                SELECT generate_series(:endYear - 4, :endYear, 1) AS year
            )
            SELECT
                y.year::text AS year,
                COALESCE(SUM(t.topup_amount), 0)::bigint AS totalAmount
            FROM yearly y
            LEFT JOIN topups t
                ON EXTRACT(YEAR FROM t.topup_time) = y.year
                AND t.card_number = :cardNumber
                AND t.deleted_at IS NULL
            GROUP BY y.year
            ORDER BY y.year
            """, nativeQuery = true)
    List<TopupYearAmount> findYearlyTopupAmountsByCard(
            @Param("cardNumber") String cardNumber,
            @Param("endYear") int endYear);
}
