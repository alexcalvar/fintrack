package com.fintrack.application.usecase;

import com.fintrack.domain.exception.TransactionNotFoundException;
import com.fintrack.domain.model.transaction.Transaction;
import com.fintrack.domain.repository.TransactionRepository;
import com.fintrack.domain.usecase.GetTransactionByIdUseCase;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class GetTransactionByIdUseCaseImpl implements GetTransactionByIdUseCase {

    private final TransactionRepository transactionRepository;

    public GetTransactionByIdUseCaseImpl(TransactionRepository transactionRepository) {
        this.transactionRepository = transactionRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public Transaction execute(Long id) {
        return transactionRepository.findById(id)
                .orElseThrow(() -> new TransactionNotFoundException(id));
    }
}