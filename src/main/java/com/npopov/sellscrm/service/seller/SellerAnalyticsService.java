package com.npopov.sellscrm.service.seller;

import com.npopov.sellscrm.enums.Period;
import com.npopov.sellscrm.dto.seller.BestPeriodResponse;
import com.npopov.sellscrm.dto.seller.BestSellerResponse;
import com.npopov.sellscrm.dto.seller.SellersBelowSumResponse;
import com.npopov.sellscrm.entity.Seller;
import com.npopov.sellscrm.entity.Transaction;
import com.npopov.sellscrm.repository.SellerRepository;
import com.npopov.sellscrm.repository.TransactionRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
public class SellerAnalyticsService {

    private final TransactionRepository transactionRepository;
    private final SellerRepository sellerRepository;

    public SellerAnalyticsService(TransactionRepository transactionRepository, SellerRepository sellerRepository) {
        this.transactionRepository = transactionRepository;
        this.sellerRepository = sellerRepository;
    }

    public BestSellerResponse getBest(Period period, LocalDateTime date) {
        final LocalDateTime end = getPeriodEnd(period, date);

        Object[] result = transactionRepository.findTopSellerByDateRange(date, end)
            .orElseThrow(() -> new IllegalArgumentException("No transactions found for the given period"));

        if (result.length < 4) {
            throw new IllegalArgumentException("Invalid data returned from database for best seller query");
        }

        return new BestSellerResponse(
            toLong(result[0], "sellerId"),
            toString(result[1], "sellerName"),
            period.name(),
            date,
            end,
            toLong(result[2], "totalRevenue"),
            toLong(result[3], "transactionCount")
        );
    }

    public List<SellersBelowSumResponse> getSellersBelowSum(Long minSum, LocalDateTime start, LocalDateTime end) {
        List<Object[]> results = transactionRepository.findSellersWithRevenueBelow(start, end, minSum);
        return results.stream()
            .map(row -> {
                if (row.length < 4) {
                    throw new IllegalArgumentException("Invalid data returned from database for sellers below sum query");
                }
                return new SellersBelowSumResponse(
                    toLong(row[0], "sellerId"),
                    toString(row[1], "sellerName"),
                    toLong(row[2], "totalRevenue"),
                    toLong(row[3], "transactionCount")
                );
            })
            .toList();
    }

    private Long toLong(Object value, String fieldName) {
        if (value == null) {
            throw new IllegalArgumentException("Field " + fieldName + " is null");
        }
        return ((Number) value).longValue();
    }

    private String toString(Object value, String fieldName) {
        if (value == null) {
            throw new IllegalArgumentException("Field " + fieldName + " is null");
        }
        return (String) value;
    }

    public BestPeriodResponse getBestPeriodById(Long sellerId, int periodDays) {
        Seller seller = sellerRepository.findById(sellerId)
                .orElseThrow(() -> new EntityNotFoundException("Seller not found with id: " + sellerId));

        List<Transaction> transactions = transactionRepository.findBySellerIdOrderByTransactionDateAsc(sellerId);
        if (transactions.isEmpty()) {
            throw new IllegalArgumentException("No transactions found for seller with id: " + sellerId);
        }
        return findBestPeriod(seller, transactions, periodDays);
    }

    // Moves period window day by day, counts transactions, compares with max (by date ascending)
    private BestPeriodResponse findBestPeriod(Seller seller, List<Transaction> transactions, int periodDays) {
        long maxCount = 0;
        LocalDateTime bestStart = transactions.getFirst().getTransactionDate();
        LocalDateTime bestEnd = bestStart;

        int left = 0;
        for (int right = 0; right < transactions.size(); right++) {
            while (ChronoUnit.DAYS.between(transactions.get(left).getTransactionDate(),
                    transactions.get(right).getTransactionDate()) > periodDays) {
                left++;
            }
            long currentCount = right - left + 1L;

            if (currentCount > maxCount) {
                maxCount = currentCount;
                bestStart = transactions.get(left).getTransactionDate();
                bestEnd = transactions.get(right).getTransactionDate();
            }
        }

        return new BestPeriodResponse(
                seller.getId(),
                seller.getName(),
                bestStart,
                bestEnd,
                maxCount,
                periodDays
        );
    }

    private LocalDateTime getPeriodEnd(Period period, LocalDateTime date) {
        return switch (period) {
            case DAY -> date.plusDays(1);
            case MONTH -> date.plusMonths(1);
            case QUARTER -> date.plusMonths(3);
            case YEAR -> date.plusYears(1);
        };
    }
}
