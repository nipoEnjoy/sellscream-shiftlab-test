package com.npopov.sellscrm.service.seller;

import com.npopov.sellscrm.dto.seller.SellerCreateRequest;
import com.npopov.sellscrm.dto.seller.SellerResponse;
import com.npopov.sellscrm.entity.Seller;
import com.npopov.sellscrm.entity.SellerNameHistory;
import com.npopov.sellscrm.repository.SellerRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class SellerService {

    private final SellerRepository repository;

    public SellerService(SellerRepository repository) {
        this.repository = repository;
    }

    public List<SellerResponse> getPaginated(int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        return repository.findAll(pageable)
                .map(this::toResponse)
                .toList();
    }

    public SellerResponse getById(Long id) {
        Seller seller = repository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Seller not found with id: " + id));
        return toResponse(seller);
    }

    public Seller getReferenceById(Long id) {
        return repository.getReferenceById(id);
    }

    @Transactional
    public SellerResponse create(SellerCreateRequest request) {
        Seller seller = new Seller(
                request.name(),
                request.contactInfo(),
                request.registrationDate()
        );
        seller = repository.save(seller);
        return toResponse(seller);
    }

    @Transactional
    public SellerResponse update(Long id, SellerCreateRequest request) {
        Seller seller = repository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Seller not found with id: " + id));

        if (!seller.getName().equals(request.name())) {
            LocalDateTime now = LocalDateTime.now();
            SellerNameHistory history = new SellerNameHistory(
                    seller,
                    seller.getName(),
                    now,
                    now,
                    null
            );
            seller.addNameHistory(history);
        }
        seller.setName(request.name());
        seller.setContactInfo(request.contactInfo());
        seller = repository.save(seller);
        return toResponse(seller);
    }

    @Transactional
    public void deactivateById(Long id) {
        Seller seller = repository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Seller not found with id: " + id));
        seller.setActive(false);
        repository.save(seller);
    }

    private SellerResponse toResponse(Seller seller) {
        return new SellerResponse(
                seller.getId(),
                seller.getName(),
                seller.getContactInfo(),
                seller.getRegistrationDate()
        );
    }
}
