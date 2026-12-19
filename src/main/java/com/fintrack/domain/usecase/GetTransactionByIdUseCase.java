package com.fintrack.domain.usecase;

import com.fintrack.domain.model.transaction.Transaction;

public interface GetTransactionByIdUseCase {

    Transaction execute(Long id);
}