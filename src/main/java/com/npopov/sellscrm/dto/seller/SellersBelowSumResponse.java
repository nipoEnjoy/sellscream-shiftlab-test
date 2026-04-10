package com.npopov.sellscrm.dto.seller;

public record SellersBelowSumResponse(
        Long sellerId,
        String sellerName,
        Long totalRevenue,
        Long transactionCount
) {}
