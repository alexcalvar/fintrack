package com.fintrack.domain.usecase;

import com.fintrack.domain.command.CreateTransactionCommand;
import com.fintrack.domain.model.transaction.Transaction;

public interface CreateTransactionUseCase {

    Transaction execute(CreateTransactionCommand command);
}
