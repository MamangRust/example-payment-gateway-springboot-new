package com.sanedge.payment_gateway.repository.transfer.statsbycard;

import com.sanedge.payment_gateway.models.transfer.Transfer;
import com.sanedge.payment_gateway.models.transfer.TransferMonthAmount;
import com.sanedge.payment_gateway.models.transfer.TransferYearAmount;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TransferAmountByCardRepository extends JpaRepository<Transfer, Long> {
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
                COALESCE(SUM(t.transfer_amount), 0)::bigint AS totalAmount
            FROM months m
            LEFT JOIN transfers t
                ON EXTRACT(MONTH FROM t.transfer_time) = EXTRACT(MONTH FROM m.month)
                AND EXTRACT(YEAR FROM t.transfer_time) = EXTRACT(YEAR FROM m.month)
                AND t.transfer_from = :transferFrom
                AND t.deleted_at IS NULL
            GROUP BY m.month
            ORDER BY m.month
            """, nativeQuery = true)
    List<TransferMonthAmount> findMonthlyTransferAmountsBySender(
            @Param("transferFrom") String transferFrom,
            @Param("year") int year);

    @Query(value = """
            WITH yearly AS (
                SELECT generate_series(:endYear - 4, :endYear, 1) AS year
            )
            SELECT
                y.year::text AS year,
                COALESCE(SUM(t.transfer_amount), 0)::bigint AS totalAmount
            FROM yearly y
            LEFT JOIN transfers t
                ON EXTRACT(YEAR FROM t.transfer_time) = y.year
                AND t.transfer_from = :transferFrom
                AND t.deleted_at IS NULL
            GROUP BY y.year
            ORDER BY y.year
            """, nativeQuery = true)
    List<TransferYearAmount> findYearlyTransferAmountsBySender(
            @Param("transferFrom") String transferFrom,
            @Param("endYear") int endYear);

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
                COALESCE(SUM(t.transfer_amount), 0)::bigint AS totalAmount
            FROM months m
            LEFT JOIN transfers t
                ON EXTRACT(MONTH FROM t.transfer_time) = EXTRACT(MONTH FROM m.month)
                AND EXTRACT(YEAR FROM t.transfer_time) = EXTRACT(YEAR FROM m.month)
                AND t.transfer_to = :transferTo
                AND t.deleted_at IS NULL
            GROUP BY m.month
            ORDER BY m.month
            """, nativeQuery = true)
    List<TransferMonthAmount> findMonthlyTransferAmountsByReceiver(
            @Param("transferTo") String transferTo,
            @Param("year") int year);

    @Query(value = """
            WITH yearly AS (
                SELECT generate_series(:endYear - 4, :endYear, 1) AS year
            )
            SELECT
                y.year::text AS year,
                COALESCE(SUM(t.transfer_amount), 0)::bigint AS totalAmount
            FROM yearly y
            LEFT JOIN transfers t
                ON EXTRACT(YEAR FROM t.transfer_time) = y.year
                AND t.transfer_to = :transferTo
                AND t.deleted_at IS NULL
            GROUP BY y.year
            ORDER BY y.year
            """, nativeQuery = true)
    List<TransferYearAmount> findYearlyTransferAmountsByReceiver(
            @Param("transferTo") String transferTo,
            @Param("endYear") int endYear);
}
