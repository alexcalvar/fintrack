package com.fintrack.api.dto.transaction;

import com.fintrack.domain.model.transaction.Transaction;
import com.fintrack.domain.model.transaction.TransactionStatus;
import com.fintrack.domain.model.transaction.TransactionType;

import java.math.BigDecimal;
import java.time.LocalDate;

public record TransactionResponse(
        Long id,
        LocalDate date,
        BigDecimal amount,
        String description,
        String category,
        TransactionType type,
        TransactionStatus status
) {

    public static TransactionResponse from(Transaction t) {
        return new TransactionResponse(
                t.getId(),
                t.getDate(),
                t.getAmount(),
                t.getDescription(),
                t.getCategory() != null ? t.getCategory().getName() : null,
                t.getType(),
                t.getStatus());
    }
}