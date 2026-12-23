package com.fintrack.domain.command;

import com.fintrack.domain.model.transaction.TransactionType;

import java.math.BigDecimal;
import java.time.LocalDate;

public record CreateTransactionCommand(
        LocalDate date,
        BigDecimal amount,
        String description,
        TransactionType type,
        Long categoryId
) {
}
