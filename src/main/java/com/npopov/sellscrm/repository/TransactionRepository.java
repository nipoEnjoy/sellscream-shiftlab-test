package com.npopov.sellscrm.repository;

import com.npopov.sellscrm.entity.Transaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface TransactionRepository extends JpaRepository<Transaction, Long> {

    List<Transaction> findBySellerId(Long sellerId);

    @Query(nativeQuery = true, value = """
        SELECT
            s.id AS seller_id,
            s.name AS seller_name,
            COALESCE(SUM(t.amount), 0) AS total_revenue,
            COUNT(t.id) AS transaction_count
        FROM seller s
        LEFT JOIN transaction t ON s.id = t.seller_id
            AND t.transaction_date BETWEEN :start AND :end
        GROUP BY s.id, s.name
        HAVING COALESCE(SUM(t.amount), 0) < :minSum
        ORDER BY total_revenue ASC
        """)
    List<Object[]> findSellersWithRevenueBelow(
        @Param("start") LocalDateTime start,
        @Param("end") LocalDateTime end,
        @Param("minSum") Long minSum
    );

    /**
     * Finds the seller with the highest revenue in given period. In case of tie undefined behavior
     *
     * @return In order sellerId, sellerName, totalRevenue, transactionCount
    **/
    @Query(nativeQuery = true, value = """
        WITH seller_totals AS (
            SELECT
                s.id AS seller_id,
                s.name AS seller_name,
                SUM(t.amount) AS total_revenue,
                COUNT(t.id) AS transaction_count
            FROM transaction t
            JOIN seller s ON s.id = t.seller_id
            WHERE t.transaction_date BETWEEN :start AND :end
            GROUP BY s.id, s.name
        )
        SELECT
            seller_id,
            seller_name,
            total_revenue,
            transaction_count
        FROM seller_totals
        ORDER BY total_revenue DESC
        LIMIT 1
        """)
    Optional<Object[]> findTopSellerByDateRange(
        @Param("start") LocalDateTime start,
        @Param("end") LocalDateTime end
    );

    // Finds all ordered by date ascending
    @Query("SELECT t FROM Transaction t WHERE t.seller.id = :sellerId ORDER BY t.transactionDate ASC")
    List<Transaction> findBySellerIdOrderByTransactionDateAsc(@Param("sellerId") Long sellerId);
}
