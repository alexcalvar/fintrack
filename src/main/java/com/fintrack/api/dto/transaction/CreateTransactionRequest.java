package com.fintrack.api.dto.transaction;

import com.fintrack.domain.command.CreateTransactionCommand;
import com.fintrack.domain.model.transaction.TransactionType;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;

public record CreateTransactionRequest(
        @NotNull LocalDate date,
        @NotNull @Positive @Digits(integer = 8, fraction = 2) BigDecimal amount,
        @NotBlank @Size(max = 255) String description,
        @NotNull TransactionType type,
        Long categoryId
) {

    public CreateTransactionCommand toCommand() {
        return new CreateTransactionCommand(date, amount, description, type, categoryId);
    }
}
