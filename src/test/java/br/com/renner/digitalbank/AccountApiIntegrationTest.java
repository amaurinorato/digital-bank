package br.com.renner.digitalbank;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class AccountApiIntegrationTest {
    @Autowired MockMvc mvc;
    @Autowired ObjectMapper json;

    @Test
    void startsWithPreloadedAccounts() throws Exception {
        mvc.perform(get("/api/accounts/1"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.name").value("Ana Silva"))
                .andExpect(jsonPath("$.balance").value(1000));
    }

    @Test
    void createsAccountsTransfersFundsAndListsTransactions() throws Exception {
        long source = create("Ana", "100.00");
        long destination = create("Bruno", "25.00");
        mvc.perform(post("/api/transactions").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"sourceAccountId\":%d,\"destinationAccountId\":%d,\"amount\":\"40.00\"}".formatted(source, destination)))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.amount").value(40));
        mvc.perform(get("/api/accounts/{id}", source)).andExpect(status().isOk()).andExpect(jsonPath("$.balance").value(60));
        mvc.perform(get("/api/accounts/{id}", destination)).andExpect(status().isOk()).andExpect(jsonPath("$.balance").value(65));
        mvc.perform(get("/api/transactions").param("accountId", String.valueOf(source)))
                .andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(2));
    }

    @Test
    void rejectsTransferWhenBalanceIsInsufficient() throws Exception {
        long source = create("Ana", "10.00"); long destination = create("Bruno", "0.00");
        mvc.perform(post("/api/transactions").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"sourceAccountId\":%d,\"destinationAccountId\":%d,\"amount\":\"11.00\"}".formatted(source, destination)))
                .andExpect(status().isUnprocessableEntity()).andExpect(jsonPath("$.message").value("Saldo insuficiente"));
    }

    @Test
    void identifiesTheInvalidFieldInTransferValidation() throws Exception {
        mvc.perform(post("/api/transactions").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"sourceAccountId\":0,\"destinationAccountId\":1,\"amount\":\"0.01\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.field").value("sourceAccountId"))
                .andExpect(jsonPath("$.message").value("O ID da conta de origem deve ser maior que zero"));
    }

    @Test
    void rejectsTransferWhenDestinationAccountDoesNotExist() throws Exception {
        mvc.perform(post("/api/transactions").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"sourceAccountId\":1,\"destinationAccountId\":99999,\"amount\":\"0.01\"}"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Conta 99999 não encontrada"));
    }

    private long create(String name, String balance) throws Exception {
        String response = mvc.perform(post("/api/accounts").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"%s\",\"initialBalance\":\"%s\"}".formatted(name, balance)))
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        return json.readTree(response).get("id").asLong();
    }
}
