package com.npopov.sellscrm.dto.seller;

import java.time.LocalDateTime;

public record BestSellerResponse(
    Long sellerId,
    String sellerName,
    String period,
    LocalDateTime startDate,
    LocalDateTime endDate,
    Long totalRevenue,
    Long transactionCount
) {}
