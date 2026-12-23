package com.fintrack.api;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

// Cada test hace rollback: la base H2 se comparte con el resto de tests de contexto.
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class TransactionCreationTest {

    @Autowired MockMvc mvc;

    private ResultActions create(String json) throws Exception {
        return mvc.perform(post("/api/v1/transactions").contentType(MediaType.APPLICATION_JSON).content(json));
    }

    @Test
    void createsAndCanBeReadBack() throws Exception {
        String location = create("""
                {"date":"2026-12-22","amount":12.5,"description":"  Cine  ","type":"EXPENSE","categoryId":3}
                """)
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andExpect(jsonPath("$.description").value("Cine"))
                .andExpect(jsonPath("$.category").value("Ocio"))
                .andExpect(jsonPath("$.status").value("CONFIRMED"))
                .andExpect(jsonPath("$.source").value("MANUAL"))
                .andExpect(jsonPath("$.createdAt").isNotEmpty())
                .andReturn().getResponse().getHeader("Location");

        mvc.perform(get(location)).andExpect(status().isOk())
                .andExpect(jsonPath("$.amount").value(12.5))
                .andExpect(jsonPath("$.category").value("Ocio"));
    }

    @Test
    void categoryIsOptional() throws Exception {
        create("""
                {"date":"2026-12-01","amount":1500,"description":"Nómina","type":"INCOME"}
                """)
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.category").isEmpty());
    }

    @Test
    void unknownCategoryIsBadRequest() throws Exception {
        create("""
                {"date":"2026-12-01","amount":1,"description":"x","type":"EXPENSE","categoryId":999}
                """)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("Category not found: 999"));
        mvc.perform(get("/api/v1/transactions")).andExpect(jsonPath("$.totalElements").value(0));
    }

    @Test
    void reportsEveryInvalidField() throws Exception {
        create("{}").andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.length()").value(4));
    }

    @Test
    void rejectsInvalidValues() throws Exception {
        for (String amount : new String[]{"0", "-5", "1.234", "100000000"}) {
            create("""
                    {"date":"2026-12-01","amount":%s,"description":"x","type":"EXPENSE"}
                    """.formatted(amount)).andExpect(status().isBadRequest());
        }
        create("""
                {"date":"2026-12-01","amount":1,"description":"   ","type":"EXPENSE"}
                """).andExpect(status().isBadRequest());
        create("""
                {"date":"2026-12-01","amount":1,"description":"%s","type":"EXPENSE"}
                """.formatted("a".repeat(256))).andExpect(status().isBadRequest());
        create("""
                {"date":"01/12/2026","amount":1,"description":"x","type":"EXPENSE"}
                """).andExpect(status().isBadRequest());
        create("""
                {"date":"2026-12-01","amount":1,"description":"x","type":"FOO"}
                """).andExpect(status().isBadRequest());
    }

    @Test
    void listsCategoriesByName() throws Exception {
        mvc.perform(get("/api/v1/categories")).andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(8))
                .andExpect(jsonPath("$[0].name").value("Alimentación"))
                .andExpect(jsonPath("$[0].id").value(1));
    }
}
