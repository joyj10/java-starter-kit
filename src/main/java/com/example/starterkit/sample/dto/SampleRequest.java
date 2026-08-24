package com.example.starterkit.sample.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record SampleRequest(
        @NotBlank @Size(max = 50) String name,
        @NotNull @DecimalMin(value = "0.00", inclusive = false) BigDecimal amount
) {
}
