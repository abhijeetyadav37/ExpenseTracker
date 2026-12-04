package com.codec.expensetracker.dto;

import com.codec.expensetracker.model.TransactionType;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;

public record TransactionRequest(
        @NotBlank(message = "title is required")
        @Size(max = 120, message = "title must be at most 120 characters")
        String title,

        @NotNull(message = "amount is required")
        @DecimalMin(value = "0.01", message = "amount must be at least 0.01")
        @Digits(integer = 10, fraction = 2, message = "amount allows up to 10 digits and 2 decimals")
        BigDecimal amount,

        @NotNull(message = "type is required (INCOME or EXPENSE)")
        TransactionType type,

        @NotNull(message = "date is required (yyyy-MM-dd)")
        LocalDate date,

        @NotNull(message = "categoryId is required")
        Long categoryId,

        @Size(max = 500, message = "notes must be at most 500 characters")
        String notes) {
}
