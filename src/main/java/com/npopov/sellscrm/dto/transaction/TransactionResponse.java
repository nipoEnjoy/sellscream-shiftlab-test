package com.npopov.sellscrm.dto.transaction;

import com.npopov.sellscrm.enums.PaymentType;

import java.time.LocalDateTime;

public record TransactionResponse(
        Long id,
        Long sellerId,
        Long amount,
        PaymentType paymentType,
        LocalDateTime transactionDate
) {}
