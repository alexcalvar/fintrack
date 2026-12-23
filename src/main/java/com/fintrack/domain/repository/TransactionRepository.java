package com.fintrack.domain.repository;

import com.fintrack.domain.model.transaction.Transaction;
import com.fintrack.domain.query.PageQuery;
import com.fintrack.domain.query.PageResult;
import com.fintrack.domain.query.TransactionFilter;

import java.util.Optional;

public interface TransactionRepository {

    PageResult<Transaction> findAll(TransactionFilter filter, PageQuery pageQuery);

    Optional<Transaction> findById(Long id);

    Transaction save(Transaction transaction);
}