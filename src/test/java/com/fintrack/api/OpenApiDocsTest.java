package com.fintrack.api;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class OpenApiDocsTest {

    @Autowired MockMvc mvc;

    @Test void apiDocsExposeTransactionsEndpoints() throws Exception {
        mvc.perform(get("/v3/api-docs")).andExpect(status().isOk())
           .andExpect(jsonPath("$.paths['/api/v1/transactions']").exists())
           .andExpect(jsonPath("$.paths['/api/v1/transactions/{id}']").exists())
           .andExpect(jsonPath("$.paths['/api/v1/transactions'].post").exists())
           .andExpect(jsonPath("$.paths['/api/v1/categories']").exists());
    }

    @Test void emptyListEndToEnd() throws Exception {
        mvc.perform(get("/api/v1/transactions")).andExpect(status().isOk())
           .andExpect(jsonPath("$.totalElements").value(0));
    }
}
