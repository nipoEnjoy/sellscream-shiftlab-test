package com.npopov.sellscrm.dto.transaction;

import com.npopov.sellscrm.enums.PaymentType;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Positive;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDateTime;

public record TransactionCreateRequest(
        @NotNull(message = "Seller ID cannot be null")
        Long sellerId,

        @NotNull(message = "Amount cannot be null")
        @Positive(message = "Amount must be greater than zero")
        Long amount,

        @NotNull(message = "Payment type cannot be null")
        PaymentType paymentType,

        @NotNull(message = "Transaction date cannot be null")
        @PastOrPresent(message = "Transaction date cannot be in the future")
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
        LocalDateTime transactionDate
) {}
