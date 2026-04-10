package com.npopov.sellscrm.controller;

import com.npopov.sellscrm.dto.transaction.TransactionCreateRequest;
import com.npopov.sellscrm.dto.transaction.TransactionResponse;
import com.npopov.sellscrm.service.transaction.TransactionService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/transaction")
public class TransactionController {

    private final TransactionService transactionService;

    public TransactionController(TransactionService transactionService) {
        this.transactionService = transactionService;
    }

    @GetMapping("/")
    public List<TransactionResponse> getTransactions(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return transactionService.getPaginated(page, size);
    }

    @GetMapping("/{id}")
    public TransactionResponse getById(@PathVariable Long id) {
        return transactionService.getById(id);
    }

    @PostMapping
    public TransactionResponse createTransaction(@Valid @RequestBody TransactionCreateRequest request) {
        return transactionService.create(request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteTransactionById(@PathVariable Long id) {
        transactionService.deleteById(id);
    }

    @GetMapping("/seller/{sellerId}")
    public List<TransactionResponse> getBySellerId(@PathVariable Long sellerId) {
        return transactionService.getBySellerId(sellerId);
    }
}
