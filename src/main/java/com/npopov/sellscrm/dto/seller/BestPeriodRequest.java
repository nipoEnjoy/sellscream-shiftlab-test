package com.npopov.sellscrm.dto.seller;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record BestPeriodRequest(
        @NotNull(message = "Period days cannot be null")
        @Positive(message = "Period days must be greater than zero")
        Integer periodDays
) {}
