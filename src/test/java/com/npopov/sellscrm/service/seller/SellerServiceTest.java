package com.npopov.sellscrm.service.seller;

import com.npopov.sellscrm.dto.seller.SellerCreateRequest;
import com.npopov.sellscrm.dto.seller.SellerResponse;
import com.npopov.sellscrm.entity.Seller;
import com.npopov.sellscrm.repository.SellerRepository;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SellerServiceTest {

    @Mock
    private SellerRepository sellerRepository;

    @InjectMocks
    private SellerService sellerService;

    // CREATE Tests

    @Test
    void create_shouldSaveAndReturnSeller() {
        System.out.println();
        // Arrange
        var request = new SellerCreateRequest(
                "Misha",
                "misha@example.com",
                LocalDateTime.of(2025, 3, 6, 0, 0)
        );
        var savedSeller = new Seller(1L, "Misha", "misha@example.com", request.registrationDate());

        when(sellerRepository.save(any(Seller.class))).thenReturn(savedSeller);

        // Act
        SellerResponse result = sellerService.create(request);

        // Assert
        assertNotNull(result);
        assertEquals(1L, result.id());
        assertEquals("Misha", result.name());
        assertEquals("misha@example.com", result.contactInfo());
        verify(sellerRepository, times(1)).save(any(Seller.class));
    }

    // GET Tests

    @Test
    void getById_shouldReturnSellerWhenExists() {
        // Arrange
        Long sellerId = 1L;
        var seller = new Seller(sellerId, "Van", "van@example.com",
                LocalDateTime.of(2025, 6, 1, 0, 0));
        when(sellerRepository.findById(sellerId)).thenReturn(Optional.of(seller));

        // Act
        SellerResponse result = sellerService.getById(sellerId);

        // Assert
        assertNotNull(result);
        assertEquals(sellerId, result.id());
        assertEquals("Van", result.name());
        assertEquals("van@example.com", result.contactInfo());
        verify(sellerRepository, times(1)).findById(sellerId);
    }

    @Test
    void getById_shouldThrowWhenNotFound() {
        // Arrange
        Long sellerId = 99999L;
        when(sellerRepository.findById(sellerId)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(EntityNotFoundException.class, () -> sellerService.getById(sellerId));
        verify(sellerRepository, times(1)).findById(sellerId);
    }

    @Test
    void getPaginated_shouldReturnAllSellers() {
        // Arrange
        int page = 0;
        int size = 10;
        var seller1 = new Seller(1L, "Tim", "tim@example.ru",
                LocalDateTime.of(2021, 1, 1, 0, 0));
        var seller2 = new Seller(2L, "Alya", "alya@exanple.com",
                LocalDateTime.of(2022, 2, 1, 0, 0));
        Page<Seller> sellerPage = new PageImpl<>(List.of(seller1, seller2));

        when(sellerRepository.findAll(any(PageRequest.class))).thenReturn(sellerPage);

        // Act
        List<SellerResponse> result = sellerService.getPaginated(page, size);

        // Assert
        assertEquals(2, result.size());
        assertEquals("Tim", result.get(0).name());
        assertEquals("Alya", result.get(1).name());
        verify(sellerRepository, times(1)).findAll(any(PageRequest.class));
    }

    @Test
    void getReferenceById_shouldReturnSellerWhenExists() {
        // Arrange
        Long sellerId = 1L;
        Seller seller = new Seller(sellerId, "Alice", "alice@example.com",
                LocalDateTime.of(2024, 1, 1, 0, 0));

        when(sellerRepository.getReferenceById(sellerId)).thenReturn(seller);

        // Act
        Seller result = sellerService.getReferenceById(sellerId);

        // Assert
        assertNotNull(result);
        assertEquals(sellerId, result.getId());
        verify(sellerRepository, times(1)).getReferenceById(sellerId);
    }

    @Test
    void getReferenceById_shouldThrowWhenNotFound() {
        // Arrange
        Long sellerId = 999L;
        when(sellerRepository.getReferenceById(sellerId))
                .thenThrow(new EntityNotFoundException("Seller not found with id: " + sellerId));

        // Act & Assert
        assertThrows(EntityNotFoundException.class, () -> sellerService.getReferenceById(sellerId));
        verify(sellerRepository, times(1)).getReferenceById(sellerId);
    }

    // UPDATE Tests

    @Test
    void update_shouldUpdateAndReturnSeller() {
        // Arrange
        Long sellerId = 1L;
        var existingSeller = new Seller(sellerId, "ItIsOld", "old@example.com", LocalDateTime.of(2024, 1, 1, 0, 0));
        var request = new SellerCreateRequest(
                "ItIsNew",
                "new@example.com",
                LocalDateTime.of(2024, 6, 1, 0, 0)
        );

        when(sellerRepository.findById(sellerId)).thenReturn(Optional.of(existingSeller));
        when(sellerRepository.save(any(Seller.class))).thenReturn(existingSeller);

        // Act
        SellerResponse result = sellerService.update(sellerId, request);

        // Assert
        assertNotNull(result);
        assertEquals(sellerId, result.id());
        assertEquals("ItIsNew", result.name());
        assertEquals("new@example.com", result.contactInfo());
        verify(sellerRepository, times(1)).findById(sellerId);
        verify(sellerRepository, times(1)).save(existingSeller);
    }

    @Test
    void update_shouldThrowWhenNotFound() {
        // Arrange
        Long sellerId = 999999L;
        var request = new SellerCreateRequest(
                "ItsNew",
                "new@example.com",
                LocalDateTime.of(2026, 2, 1, 0, 0)
        );
        when(sellerRepository.findById(sellerId)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(EntityNotFoundException.class, () -> sellerService.update(sellerId, request));
        verify(sellerRepository, times(1)).findById(sellerId);
        verify(sellerRepository, never()).save(any());
    }

    // DELETE Tests

    @Test
    void deactivateById_shouldDeactivateWhenExists() {
        // Arrange
        Long sellerId = 1L;
        var seller = new Seller(sellerId, "Tim", "tim@example.ru",
                LocalDateTime.of(2021, 1, 1, 0, 0));

        when(sellerRepository.findById(sellerId)).thenReturn(Optional.of(seller));
        when(sellerRepository.save(any(Seller.class))).thenReturn(seller);

        // Act
        sellerService.deactivateById(sellerId);

        // Assert
        verify(sellerRepository, times(1)).findById(sellerId);
        verify(sellerRepository, times(1)).save(seller);
        assertFalse(seller.isActive());
    }

    @Test
    void deactivateById_shouldThrowWhenNotFound() {
        // Arrange
        Long sellerId = 999L;
        when(sellerRepository.findById(sellerId)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(EntityNotFoundException.class, () -> sellerService.deactivateById(sellerId));
        verify(sellerRepository, times(1)).findById(sellerId);
        verify(sellerRepository, never()).save(any());
    }
}
