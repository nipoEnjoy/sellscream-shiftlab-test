package com.npopov.sellscrm.dto.seller;

import com.npopov.sellscrm.enums.Period;
import jakarta.validation.constraints.NotNull;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDateTime;

public record BestSellerRequest(
        @NotNull(message = "Period type cannot be null")
        Period period,

        @NotNull(message = "Period start date cannot be null")
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
        LocalDateTime startDateTime
) {}
