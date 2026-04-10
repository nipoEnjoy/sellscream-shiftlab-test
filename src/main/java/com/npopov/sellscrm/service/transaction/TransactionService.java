package com.npopov.sellscrm.service.transaction;

import com.npopov.sellscrm.dto.transaction.TransactionCreateRequest;
import com.npopov.sellscrm.dto.transaction.TransactionResponse;
import com.npopov.sellscrm.entity.Seller;
import com.npopov.sellscrm.entity.Transaction;
import com.npopov.sellscrm.repository.TransactionRepository;
import com.npopov.sellscrm.service.seller.SellerService;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class TransactionService {

    private final TransactionRepository repository;
    private final SellerService sellerService;

    public TransactionService(TransactionRepository repository, SellerService sellerService) {
        this.repository = repository;
        this.sellerService = sellerService;
    }

    public List<TransactionResponse> getPaginated(int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        return repository.findAll(pageable)
                .map(this::toResponse)
                .toList();
    }

    public TransactionResponse getById(Long id) {
        Transaction transaction = repository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Transaction not found with id: " + id));
        return toResponse(transaction);
    }

    @Transactional
    public TransactionResponse create(TransactionCreateRequest request) {
        Seller seller = sellerService.getReferenceById(request.sellerId());
        Transaction transaction = new Transaction(
                seller,
                request.amount(),
                request.paymentType(),
                request.transactionDate()
        );
        transaction = repository.save(transaction);
        return toResponse(transaction);
    }

    @Transactional
    public void deleteById(Long id) {
        if (!repository.existsById(id)) {
            throw new EntityNotFoundException("Transaction not found with id: " + id);
        }
        repository.deleteById(id);
    }

    public List<TransactionResponse> getBySellerId(Long sellerId) {
        return repository.findBySellerId(sellerId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    private TransactionResponse toResponse(Transaction transaction) {
        return new TransactionResponse(
                transaction.getId(),
                transaction.getSellerId(),
                transaction.getAmount(),
                transaction.getPaymentType(),
                transaction.getTransactionDate()
        );
    }
}
