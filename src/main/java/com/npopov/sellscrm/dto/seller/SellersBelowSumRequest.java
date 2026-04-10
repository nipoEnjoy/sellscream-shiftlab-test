package com.npopov.sellscrm.dto.seller;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDateTime;

public record SellersBelowSumRequest(
        @NotNull(message = "Minimum sum cannot be null")
        @Positive(message = "Minimum sum must be greater than zero")
        Long minSum,

        @NotNull(message = "Start date cannot be null")
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
        LocalDateTime startDate,

        @NotNull(message = "End date cannot be null")
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
        LocalDateTime endDate
) {}
