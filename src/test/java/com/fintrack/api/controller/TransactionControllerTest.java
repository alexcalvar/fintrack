package com.fintrack.api.controller;

import com.fintrack.domain.usecase.CreateTransactionUseCase;
import com.fintrack.api.exception.GlobalExceptionHandler;
import com.fintrack.domain.exception.TransactionNotFoundException;
import com.fintrack.domain.query.PageResult;
import com.fintrack.domain.usecase.GetTransactionByIdUseCase;
import com.fintrack.domain.usecase.GetTransactionsUseCase;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(TransactionController.class)
@Import(GlobalExceptionHandler.class)
class TransactionControllerTest {

    @Autowired MockMvc mvc;
    @MockitoBean GetTransactionsUseCase list;
    @MockitoBean GetTransactionByIdUseCase byId;
    @MockitoBean CreateTransactionUseCase create;

    @Test void empty() throws Exception {
        when(list.execute(any(), any())).thenReturn(new PageResult<>(List.of(), 0, 20, 0));
        mvc.perform(get("/api/v1/transactions")).andExpect(status().isOk())
           .andExpect(jsonPath("$.totalPages").value(0));
    }

    @Test void filters() throws Exception {
        when(list.execute(any(), any())).thenReturn(new PageResult<>(List.of(), 1, 5, 0));
        mvc.perform(get("/api/v1/transactions?type=EXPENSE&month=2026-10&size=5&page=1&category=Ocio"))
           .andExpect(status().isOk());
    }

    @Test void badType() throws Exception {
        mvc.perform(get("/api/v1/transactions?type=FOO")).andExpect(status().isBadRequest());
    }

    @Test void badMonth() throws Exception {
        mvc.perform(get("/api/v1/transactions?month=oct")).andExpect(status().isBadRequest());
    }

    @Test void monthAndDates() throws Exception {
        mvc.perform(get("/api/v1/transactions?month=2026-10&startDate=2026-10-01")).andExpect(status().isBadRequest());
    }

    @Test void badRange() throws Exception {
        mvc.perform(get("/api/v1/transactions?startDate=2026-10-05&endDate=2026-10-01")).andExpect(status().isBadRequest());
    }

    @Test void badSize() throws Exception {
        mvc.perform(get("/api/v1/transactions?size=1000")).andExpect(status().isBadRequest());
    }

    @Test void notFound() throws Exception {
        when(byId.execute(eq(9L))).thenThrow(new TransactionNotFoundException(9L));
        mvc.perform(get("/api/v1/transactions/9")).andExpect(status().isNotFound());
    }

    @Test void badId() throws Exception {
        mvc.perform(get("/api/v1/transactions/abc")).andExpect(status().isBadRequest());
    }
}
