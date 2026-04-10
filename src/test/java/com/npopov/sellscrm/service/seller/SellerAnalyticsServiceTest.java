package com.npopov.sellscrm.service.seller;

import com.npopov.sellscrm.enums.Period;
import com.npopov.sellscrm.dto.seller.BestSellerResponse;
import com.npopov.sellscrm.dto.seller.SellersBelowSumResponse;
import com.npopov.sellscrm.repository.TransactionRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SellerAnalyticsServiceTest {

    @Mock
    private TransactionRepository transactionRepository;

    @InjectMocks
    private SellerAnalyticsService sellerAnalyticsService;

    @Test
    void getBest_shouldReturnBestSellerForDay() {
        // Arrange
        LocalDateTime date = LocalDateTime.of(2025, 4, 1, 0, 0);
        Period period = Period.DAY;
        Object[] result = {1L, "Misha", 42000L, 10L};

        when(transactionRepository.findTopSellerByDateRange(
                eq(date),
                any(LocalDateTime.class)
        )).thenReturn(Optional.of(result));

        // Act
        BestSellerResponse response = sellerAnalyticsService.getBest(period, date);

        // Assert
        assertNotNull(response);
        assertEquals(1L, response.sellerId());
        assertEquals("Misha", response.sellerName());
        assertEquals(42000L, response.totalRevenue());
        assertEquals(10L, response.transactionCount());
        assertEquals(Period.DAY.name(), response.period());
        verify(transactionRepository, times(1)).findTopSellerByDateRange(any(), any());
    }

    @Test
    void getBest_shouldThrowWhenNoTransactionsFound() {
        // Arrange
        LocalDateTime date = LocalDateTime.of(2025, 4, 1, 0, 0);
        Period period = Period.MONTH;

        when(transactionRepository.findTopSellerByDateRange(
                eq(date),
                any(LocalDateTime.class)
        )).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> 
            sellerAnalyticsService.getBest(period, date));
        verify(transactionRepository, times(1)).findTopSellerByDateRange(any(), any());
    }

    @Test
    void getSellersBelowSum_shouldReturnEmptyListWhenNoSellers() {
        // Arrange
        Long minSum = 1000L;
        LocalDateTime start = LocalDateTime.of(2025, 1, 1, 0, 0);
        LocalDateTime end = LocalDateTime.of(2025, 3, 31, 23, 23);

        when(transactionRepository.findSellersWithRevenueBelow(start, end, minSum))
                .thenReturn(List.of());

        // Act
        List<SellersBelowSumResponse> result = sellerAnalyticsService.getSellersBelowSum(minSum, start, end);

        // Assert
        assertTrue(result.isEmpty());
        verify(transactionRepository, times(1)).findSellersWithRevenueBelow(start, end, minSum);
    }
}
