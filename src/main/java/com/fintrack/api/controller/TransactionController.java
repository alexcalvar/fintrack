package com.fintrack.api.controller;

import com.fintrack.api.dto.PageResponse;
import com.fintrack.api.dto.transaction.TransactionDetailResponse;
import com.fintrack.api.dto.transaction.TransactionFilterRequest;
import com.fintrack.api.dto.transaction.TransactionResponse;
import com.fintrack.domain.usecase.GetTransactionByIdUseCase;
import com.fintrack.domain.usecase.GetTransactionsUseCase;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Tag(name = "Transactions")
@RequestMapping("/transactions")
public class TransactionController {

    private final GetTransactionsUseCase getTransactions;
    private final GetTransactionByIdUseCase getTransactionById;

    public TransactionController(GetTransactionsUseCase getTransactions,
                                 GetTransactionByIdUseCase getTransactionById) {
        this.getTransactions = getTransactions;
        this.getTransactionById = getTransactionById;
    }

    @GetMapping
    @Operation(summary = "Lista transacciones paginadas, con filtros opcionales")
    public PageResponse<TransactionResponse> list(@Valid @ParameterObject TransactionFilterRequest request) {
        return PageResponse.from(
                getTransactions.execute(request.toFilter(), request.toPageQuery())
                        .map(TransactionResponse::from));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Detalle de una transacción (404 si no existe)")
    public TransactionDetailResponse detail(@PathVariable Long id) {
        return TransactionDetailResponse.from(getTransactionById.execute(id));
    }
}