package com.npopov.sellscrm.service.transaction;

import com.npopov.sellscrm.enums.PaymentType;
import com.npopov.sellscrm.dto.transaction.TransactionCreateRequest;
import com.npopov.sellscrm.dto.transaction.TransactionResponse;
import com.npopov.sellscrm.entity.Seller;
import com.npopov.sellscrm.entity.Transaction;
import com.npopov.sellscrm.repository.TransactionRepository;
import com.npopov.sellscrm.service.seller.SellerService;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TransactionServiceTest {

    @Mock
    private TransactionRepository transactionRepository;

    @Mock
    private SellerService sellerService;

    @InjectMocks
    private TransactionService transactionService;

    // CREATE Tests

    @Test
    void create_shouldSaveAndReturnTransaction() {
        // Arrange
        Long sellerId = 1L;
        var seller = new Seller(sellerId, "Misha", "misha@example.com",
                LocalDateTime.of(2025, 3, 6, 0, 0));
        var request = new TransactionCreateRequest(
                sellerId,
                4221L,
                PaymentType.CARD,
                LocalDateTime.of(2025, 4, 1, 10, 0)
        );
        var savedTransaction = new Transaction(
                1L,
                seller,
                request.amount(),
                request.paymentType(),
                request.transactionDate()
        );

        when(sellerService.getReferenceById(sellerId)).thenReturn(seller);
        when(transactionRepository.save(any(Transaction.class))).thenReturn(savedTransaction);

        // Act
        TransactionResponse result = transactionService.create(request);

        // Assert
        assertNotNull(result);
        assertEquals(1L, result.id());
        assertEquals(sellerId, result.sellerId());
        assertEquals(4221L, result.amount());
        assertEquals(PaymentType.CARD, result.paymentType());
        verify(transactionRepository, times(1)).save(any(Transaction.class));
    }

    // DELETE Tests

    @Test
    void deleteById_shouldDeleteWhenExists() {
        // Arrange
        Long transactionId = 1L;
        when(transactionRepository.existsById(transactionId)).thenReturn(true);
        doNothing().when(transactionRepository).deleteById(transactionId);

        // Act
        transactionService.deleteById(transactionId);

        // Assert
        verify(transactionRepository, times(1)).existsById(transactionId);
        verify(transactionRepository, times(1)).deleteById(transactionId);
    }

    @Test
    void deleteById_shouldThrowWhenNotFound() {
        // Arrange
        Long transactionId = 999L;
        when(transactionRepository.existsById(transactionId)).thenReturn(false);

        // Act & Assert
        assertThrows(EntityNotFoundException.class, () -> transactionService.deleteById(transactionId));
        verify(transactionRepository, times(1)).existsById(transactionId);
        verify(transactionRepository, never()).deleteById(anyLong());
    }
}
