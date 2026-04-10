package com.npopov.sellscrm.service.seller;

import com.npopov.sellscrm.entity.Seller;
import com.npopov.sellscrm.entity.Transaction;
import com.npopov.sellscrm.dto.seller.BestPeriodResponse;
import com.npopov.sellscrm.enums.PaymentType;
import com.npopov.sellscrm.repository.SellerRepository;
import com.npopov.sellscrm.repository.TransactionRepository;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BestPeriodServiceTest {

    @Mock
    private TransactionRepository transactionRepository;

    @Mock
    private SellerRepository sellerRepository;

    @InjectMocks
    private SellerAnalyticsService sellerAnalyticsService;

    @Test
    void getBestPeriodById_shouldReturnBestPeriod() {
        // Arrange
        Long sellerId = 1L;
        int periodDays = 7;
        Seller seller = new Seller(sellerId, "Misha", "misha@example.com",
                LocalDateTime.of(2025, 1, 1, 0, 0));

        Transaction t1 = new Transaction(1L, seller, 100L, PaymentType.CASH,
                LocalDateTime.of(2025, 4, 1, 10, 0));
        Transaction t2 = new Transaction(2L, seller, 200L, PaymentType.TRANSFER,
                LocalDateTime.of(2025, 4, 2, 11, 0));
        Transaction t3 = new Transaction(3L, seller, 150L, PaymentType.CASH,
                LocalDateTime.of(2025, 4, 3, 12, 0));
        Transaction t4 = new Transaction(4L, seller, 300L, PaymentType.CARD,
                LocalDateTime.of(2025, 4, 20, 13, 0));
        Transaction t5 = new Transaction(5L, seller, 250L, PaymentType.CASH,
                LocalDateTime.of(2025, 4, 21, 14, 0));

        when(sellerRepository.findById(sellerId)).thenReturn(Optional.of(seller));
        when(transactionRepository.findBySellerIdOrderByTransactionDateAsc(sellerId))
                .thenReturn(List.of(t1, t2, t3, t4, t5));

        // Act
        BestPeriodResponse result = sellerAnalyticsService.getBestPeriodById(sellerId, periodDays);

        // Assert
        assertNotNull(result);
        assertEquals(sellerId, result.sellerId());
        assertEquals("Misha", result.sellerName());
        assertEquals(3L, result.transactionCount());
        assertEquals(7, result.periodDays());
        assertEquals(LocalDateTime.of(2025, 4, 1, 10, 0), result.startDate());
        assertEquals(LocalDateTime.of(2025, 4, 3, 12, 0), result.endDate());
        verify(sellerRepository, times(1)).findById(sellerId);
        verify(transactionRepository, times(1)).findBySellerIdOrderByTransactionDateAsc(sellerId);
    }

    @Test
    void getBestPeriodById_shouldThrowWhenSellerNotFound() {
        // Arrange
        Long sellerId = 999L;
        when(sellerRepository.findById(sellerId)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(EntityNotFoundException.class,
                () -> sellerAnalyticsService.getBestPeriodById(sellerId, 7));
        verify(sellerRepository, times(1)).findById(sellerId);
        verify(transactionRepository, never()).findBySellerIdOrderByTransactionDateAsc(anyLong());
    }
}
