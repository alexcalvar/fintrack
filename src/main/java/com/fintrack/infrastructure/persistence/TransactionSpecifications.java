package com.fintrack.infrastructure.persistence;

import com.fintrack.domain.model.transaction.Transaction;
import com.fintrack.domain.query.TransactionFilter;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;

final class TransactionSpecifications {

    private TransactionSpecifications() {
    }

    static Specification<Transaction> from(TransactionFilter filter) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (filter.type() != null) {
                predicates.add(cb.equal(root.get("type"), filter.type()));
            }
            if (filter.category() != null && !filter.category().isBlank()) {
                predicates.add(cb.equal(
                        cb.lower(root.get("category").get("name")),
                        filter.category().trim().toLowerCase()));
            }
            if (filter.startDate() != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("date"), filter.startDate()));
            }
            if (filter.endDate() != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("date"), filter.endDate()));
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }
}