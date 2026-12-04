package com.codec.expensetracker;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:testdb;DB_CLOSE_DELAY=-1",
        "spring.h2.console.enabled=false",
        "app.seed-demo-data=false"
})
@AutoConfigureMockMvc
class ExpenseTrackerApplicationTests {

    @Autowired
    private MockMvc mvc;

    private long createCategory(String name) throws Exception {
        MvcResult result = mvc.perform(post("/api/categories")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"" + name + "\"}"))
                .andExpect(status().isCreated())
                .andReturn();
        Matcher m = Pattern.compile("\"id\":(\\d+)").matcher(result.getResponse().getContentAsString());
        if (!m.find()) {
            throw new AssertionError("id not found in response");
        }
        return Long.parseLong(m.group(1));
    }

    private String txJson(String title, String amount, String type, String date, long categoryId) {
        return "{\"title\":\"" + title + "\",\"amount\":" + amount + ",\"type\":\"" + type
                + "\",\"date\":\"" + date + "\",\"categoryId\":" + categoryId + "}";
    }

    @Test
    void summaryAndCategoryReport() throws Exception {
        long cat = createCategory("ReportCat");
        mvc.perform(post("/api/transactions").contentType(MediaType.APPLICATION_JSON)
                        .content(txJson("Pay", "1000.00", "INCOME", "2020-03-10", cat)))
                .andExpect(status().isCreated());
        mvc.perform(post("/api/transactions").contentType(MediaType.APPLICATION_JSON)
                        .content(txJson("Lunch", "250.50", "EXPENSE", "2020-03-11", cat)))
                .andExpect(status().isCreated());

        mvc.perform(get("/api/reports/summary").param("from", "2020-01-01").param("to", "2020-12-31"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalIncome").value(1000.0))
                .andExpect(jsonPath("$.totalExpense").value(250.5))
                .andExpect(jsonPath("$.balance").value(749.5))
                .andExpect(jsonPath("$.transactionCount").value(2));

        mvc.perform(get("/api/reports/by-category").param("from", "2020-01-01").param("to", "2020-12-31"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].category").value("ReportCat"))
                .andExpect(jsonPath("$[0].percentage").value(100.0));

        mvc.perform(get("/api/reports/monthly").param("year", "2020"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(12))
                .andExpect(jsonPath("$[2].monthName").value("Mar"));
    }

    @Test
    void validationErrorsReturn400() throws Exception {
        mvc.perform(post("/api/transactions").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"\",\"amount\":-5,\"type\":\"EXPENSE\",\"date\":\"2021-01-01\",\"categoryId\":1}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void duplicateCategoryReturns409() throws Exception {
        createCategory("DupCat");
        mvc.perform(post("/api/categories").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"dupcat\"}"))
                .andExpect(status().isConflict());
    }

    @Test
    void cannotDeleteCategoryInUse() throws Exception {
        long cat = createCategory("InUseCat");
        mvc.perform(post("/api/transactions").contentType(MediaType.APPLICATION_JSON)
                        .content(txJson("Thing", "10.00", "EXPENSE", "2022-05-05", cat)))
                .andExpect(status().isCreated());
        mvc.perform(delete("/api/categories/" + cat)).andExpect(status().isConflict());
    }

    @Test
    void unknownTransactionReturns404() throws Exception {
        mvc.perform(get("/api/transactions/999999")).andExpect(status().isNotFound());
    }

    @Test
    void csvExportContainsHeader() throws Exception {
        mvc.perform(get("/api/reports/export"))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.startsWith("Date,Type,Category,Title,Amount,Notes")));
    }
}
