package com.npopov.sellscrm.dto.seller;

import java.time.LocalDateTime;

public record BestPeriodResponse(
        Long sellerId,
        String sellerName,
        LocalDateTime startDate,
        LocalDateTime endDate,
        Long transactionCount,
        Integer periodDays
) {}
