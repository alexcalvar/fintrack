package com.fintrack.domain.usecase;

import com.fintrack.domain.model.transaction.Transaction;
import com.fintrack.domain.query.PageQuery;
import com.fintrack.domain.query.PageResult;
import com.fintrack.domain.query.TransactionFilter;

public interface GetTransactionsUseCase {

    PageResult<Transaction> execute(TransactionFilter filter, PageQuery pageQuery);
}