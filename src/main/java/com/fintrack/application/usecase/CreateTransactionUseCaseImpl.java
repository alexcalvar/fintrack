package com.fintrack.application.usecase;

import com.fintrack.domain.command.CreateTransactionCommand;
import com.fintrack.domain.exception.CategoryNotFoundException;
import com.fintrack.domain.model.transaction.Transaction;
import com.fintrack.domain.model.transaction.TransactionSource;
import com.fintrack.domain.repository.CategoryRepository;
import com.fintrack.domain.repository.TransactionRepository;
import com.fintrack.domain.usecase.CreateTransactionUseCase;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.RoundingMode;

@Service
public class CreateTransactionUseCaseImpl implements CreateTransactionUseCase {

    private final TransactionRepository transactionRepository;
    private final CategoryRepository categoryRepository;

    public CreateTransactionUseCaseImpl(TransactionRepository transactionRepository,
                                        CategoryRepository categoryRepository) {
        this.transactionRepository = transactionRepository;
        this.categoryRepository = categoryRepository;
    }

    @Override
    @Transactional
    public Transaction execute(CreateTransactionCommand command) {
        Transaction transaction = new Transaction(
                command.date(),
                // Misma escala que la columna; UNNECESSARY falla antes que redondear un importe.
                command.amount().setScale(2, RoundingMode.UNNECESSARY),
                command.description().strip(),
                command.type(),
                TransactionSource.MANUAL);
        if (command.categoryId() != null) {
            transaction.setCategory(categoryRepository.findById(command.categoryId())
                    .orElseThrow(() -> new CategoryNotFoundException(command.categoryId())));
        }
        return transactionRepository.save(transaction);
    }
}
