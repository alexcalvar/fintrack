package com.fintrack.infrastructure.persistence;

import com.fintrack.domain.model.transaction.Transaction;
import com.fintrack.domain.query.PageQuery;
import com.fintrack.domain.query.PageResult;
import com.fintrack.domain.query.TransactionFilter;
import com.fintrack.domain.repository.TransactionRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public class TransactionRepositoryAdapter implements TransactionRepository {

    private static final Sort DEFAULT_SORT = Sort.by(Sort.Direction.DESC, "date", "id");

    private final JpaTransactionRepository jpaRepository;

    public TransactionRepositoryAdapter(JpaTransactionRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public PageResult<Transaction> findAll(TransactionFilter filter, PageQuery pageQuery) {
        PageRequest pageable = PageRequest.of(pageQuery.page(), pageQuery.size(), DEFAULT_SORT);
        Page<Transaction> page = jpaRepository.findAll(TransactionSpecifications.from(filter), pageable);
        return new PageResult<>(page.getContent(), pageQuery.page(), pageQuery.size(), page.getTotalElements());
    }

    @Override
    public Optional<Transaction> findById(Long id) {
        return jpaRepository.findWithDetailsById(id);
    }

    @Override
    public Transaction save(Transaction transaction) {
        return jpaRepository.save(transaction);
    }
}