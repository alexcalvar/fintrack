package com.fintrack.domain.query;

import com.fintrack.domain.model.transaction.TransactionType;

import java.time.LocalDate;

public record TransactionFilter(
        TransactionType type,
        String category,
        LocalDate startDate,
        LocalDate endDate
) {
}