package demo.invoices;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.everyItem;
import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("h2")
class InvoiceApiTest {
    @Autowired MockMvc mvc;

    private ResultActions login(String user, String password) throws Exception {
        return mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                .content("{\"username\":\"%s\",\"password\":\"%s\"}".formatted(user, password)));
    }

    private String bearer(String user, String password) throws Exception {
        String body = login(user, password).andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        return "Bearer " + JsonPath.<String>read(body, "$.token");
    }

    private String admin() throws Exception { return bearer("admin", "admin-local-only"); }
    private String viewer() throws Exception { return bearer("viewer", "viewer-demo"); }

    private static String form(String number, String amount, String status, String due, Object version) {
        return """
                {"number":"%s","customer":"Test Co","amount":%s,"issueDate":"2026-01-10",
                 "dueDate":"%s","status":"%s","version":%s}
                """.formatted(number, amount, due, status, version);
    }

    private ResultActions create(String token, String body) throws Exception {
        return mvc.perform(post("/api/invoices").header("Authorization", token)
                .contentType(MediaType.APPLICATION_JSON).content(body));
    }

    @Test
    void wrongPasswordIsRejected() throws Exception {
        login("admin", "nope").andExpect(status().isUnauthorized());
    }

    @Test
    void requestsWithoutTokenAreRejected() throws Exception {
        mvc.perform(get("/api/invoices")).andExpect(status().isUnauthorized());
    }

    @Test
    void viewerCanReadButNotWrite() throws Exception {
        String token = viewer();
        mvc.perform(get("/api/invoices").header("Authorization", token)).andExpect(status().isOk());
        create(token, form("T-VIEW", "10", "PENDING", "2026-02-10", null)).andExpect(status().isForbidden());
        mvc.perform(put("/api/invoices/1").header("Authorization", token)
                        .contentType(MediaType.APPLICATION_JSON).content(form("T-V2", "10", "PAID", "2026-02-10", 0)))
                .andExpect(status().isForbidden());
    }

    @Test
    void createAndUpdateAreAudited() throws Exception {
        String token = admin();
        String body = create(token, form("T-AUDIT", "100.50", "PENDING", "2026-02-10", null))
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        int id = JsonPath.read(body, "$.id");
        int version = JsonPath.read(body, "$.version");

        mvc.perform(put("/api/invoices/" + id).header("Authorization", token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(form("T-AUDIT", "200", "PAID", "2026-02-10", version)))
                .andExpect(status().isOk()).andExpect(jsonPath("$.paidDate").isNotEmpty());

        mvc.perform(get("/api/audit").header("Authorization", token))
                .andExpect(jsonPath("$[0].action", is("UPDATED")))
                .andExpect(jsonPath("$[0].changedBy", is("admin")))
                .andExpect(jsonPath("$[0].details", containsString("amount: 100.50 → 200")));

        // The old version number must no longer be accepted.
        mvc.perform(put("/api/invoices/" + id).header("Authorization", token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(form("T-AUDIT", "300", "PAID", "2026-02-10", version)))
                .andExpect(status().isConflict());
    }

    @Test
    void invalidInputAndDuplicatesAreRejected() throws Exception {
        String token = admin();
        create(token, form("T-BAD", "-5", "PENDING", "2026-02-10", null)).andExpect(status().isBadRequest());
        create(token, form("T-DATE", "5", "PENDING", "2025-01-01", null)).andExpect(status().isBadRequest());
        create(token, form("INV-1001", "5", "PENDING", "2026-02-10", null)).andExpect(status().isConflict());
    }

    @Test
    void searchAndOverdueFilterWork() throws Exception {
        String token = viewer();
        mvc.perform(get("/api/invoices?status=OVERDUE").header("Authorization", token))
                .andExpect(jsonPath("$.items[*].overdue", everyItem(is(true))));
        mvc.perform(get("/api/invoices?q=inv-1002").header("Authorization", token))
                .andExpect(jsonPath("$.total", is(1)));
        mvc.perform(get("/api/invoices?q=%").header("Authorization", token))
                .andExpect(jsonPath("$.total", is(0)));
        mvc.perform(get("/api/overview").header("Authorization", token))
                .andExpect(jsonPath("$.months.length()", is(6)));
    }
}
