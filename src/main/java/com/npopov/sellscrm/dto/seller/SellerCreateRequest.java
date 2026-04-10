package com.npopov.sellscrm.dto.seller;

import jakarta.validation.constraints.*;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDateTime;

public record SellerCreateRequest(
        @NotBlank(message = "Name cannot be blank")
        @Size(max = 100, message = "Name must not exceed 100 characters")
        String name,

        @NotBlank(message = "Contact info cannot be blank")
        @Size(max = 150, message = "Contact info must not exceed 150 characters")
        String contactInfo,

        @NotNull(message = "Registration date cannot be null")
        @PastOrPresent(message = "Registration date cannot be in the future")
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
        LocalDateTime registrationDate
) {}
