package com.fintrack.api.dto.transaction;

import com.fintrack.domain.model.transaction.TransactionType;
import com.fintrack.domain.query.PageQuery;
import com.fintrack.domain.query.TransactionFilter;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;
import java.time.YearMonth;

public record TransactionFilterRequest(
        TransactionType type,
        String category,
        @DateTimeFormat(pattern = "yyyy-MM") YearMonth month,
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
        @Min(0) Integer page,
        @Min(1) @Max(100) Integer size
) {

    private static final int DEFAULT_SIZE = 20;

    @AssertTrue(message = "month cannot be combined with startDate/endDate")
    public boolean isMonthExclusive() {
        return month == null || (startDate == null && endDate == null);
    }

    @AssertTrue(message = "startDate must not be after endDate")
    public boolean isDateRangeValid() {
        return startDate == null || endDate == null || !startDate.isAfter(endDate);
    }

    public TransactionFilter toFilter() {
        LocalDate from = startDate;
        LocalDate to = endDate;
        if (month != null) {
            from = month.atDay(1);
            to = month.atEndOfMonth();
        }
        return new TransactionFilter(type, category, from, to);
    }

    public PageQuery toPageQuery() {
        return new PageQuery(page != null ? page : 0, size != null ? size : DEFAULT_SIZE);
    }
}