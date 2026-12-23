package com.fintrack.api.controller;

import com.fintrack.api.dto.transaction.CreateTransactionRequest;
import com.fintrack.domain.model.transaction.Transaction;
import com.fintrack.domain.usecase.CreateTransactionUseCase;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import java.net.URI;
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

    private final CreateTransactionUseCase createTransaction;

    public TransactionController(GetTransactionsUseCase getTransactions,
                                 GetTransactionByIdUseCase getTransactionById,
                                 CreateTransactionUseCase createTransaction) {
        this.createTransaction = createTransaction;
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

    @PostMapping
    @Operation(summary = "Crea una transacción manual")
    @ApiResponse(responseCode = "201", description = "Creada; la cabecera Location apunta al detalle")
    @ApiResponse(responseCode = "400", description = "Datos inválidos o categoría inexistente")
    public ResponseEntity<TransactionDetailResponse> create(@Valid @RequestBody CreateTransactionRequest request) {
        Transaction created = createTransaction.execute(request.toCommand());
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(created.getId())
                .toUri();
        return ResponseEntity.created(location).body(TransactionDetailResponse.from(created));
    }
}
