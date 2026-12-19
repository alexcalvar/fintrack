package com.fintrack.application.usecase;

import com.fintrack.domain.model.transaction.Transaction;
import com.fintrack.domain.query.PageQuery;
import com.fintrack.domain.query.PageResult;
import com.fintrack.domain.query.TransactionFilter;
import com.fintrack.domain.repository.TransactionRepository;
import com.fintrack.domain.usecase.GetTransactionsUseCase;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class GetTransactionsUseCaseImpl implements GetTransactionsUseCase {

    private final TransactionRepository transactionRepository;

    public GetTransactionsUseCaseImpl(TransactionRepository transactionRepository) {
        this.transactionRepository = transactionRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public PageResult<Transaction> execute(TransactionFilter filter, PageQuery pageQuery) {
        return transactionRepository.findAll(filter, pageQuery);
    }
}