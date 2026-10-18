package id.banking.transactionservice;

import feign.FeignException;
import feign.Request;
import feign.Response;
import id.banking.transactionservice.controller.TransactionController;
import id.banking.transactionservice.service.coreintegration.TransactionCoreService;
import id.banking.transactionservice.service.transfer.impl.TransferServiceImpl;
import id.banking.transactionservice.service.mutation.impl.MutationServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(TransactionController.class)
@Import({TransferServiceImpl.class, MutationServiceImpl.class})
class TransactionErrorTest {
    @Autowired MockMvc mvc;
    @MockBean TransactionCoreService core;
    private static final String BODY = """
            {"amount":10,"sourceAccountNumber":"A","destinationAccountNumber":"B","destinationName":"Receiver","idempotencyKey":"key"}
            """;

    private FeignException error(int status, String body) {
        Request request = Request.create(Request.HttpMethod.POST, "http://core/transfer",
                Map.of(), new byte[0], StandardCharsets.UTF_8, null);
        return FeignException.errorStatus("transfer", Response.builder().status(status).reason("Error")
                .request(request).headers(Map.of()).body(body, StandardCharsets.UTF_8).build());
    }

    @ParameterizedTest
    @CsvSource({"400,core-002", "404,core-001", "409,core-004", "422,core-003"})
    void preservesCoreBusinessStatusAndCode(int status, String code) throws Exception {
        when(core.transferOnUs(any())).thenThrow(error(status,
                "{\"errorCode\":\"" + code + "\",\"message\":\"Business failure\"}"));
        mvc.perform(post("/v1/transaction/transfer-execute").contentType(MediaType.APPLICATION_JSON).content(BODY))
                .andExpect(status().is(status)).andExpect(jsonPath("$.errorCode").value(code))
                .andExpect(jsonPath("$.sourceSystem").value("core-simulation"));
    }

    @Test
    void sanitizesUpstreamServerFailureAndMalformedError() throws Exception {
        when(core.transferOnUs(any())).thenThrow(error(500, "database password"))
                .thenThrow(error(400, "<html>proxy failure</html>"));
        for (int i = 0; i < 2; i++) {
            mvc.perform(post("/v1/transaction/transfer-execute").contentType(MediaType.APPLICATION_JSON).content(BODY))
                    .andExpect(status().isBadGateway()).andExpect(jsonPath("$.errorCode").value("transaction-002"));
        }
    }

    @Test
    void validatesRequestBeforeCallingCore() throws Exception {
        mvc.perform(post("/v1/transaction/transfer-execute").contentType(MediaType.APPLICATION_JSON)
                .content(BODY.replace("\"amount\":10", "\"amount\":0")))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.errorCode").value("transaction-001"));
        verifyNoInteractions(core);
    }

    @Test
    void mutationAlsoPreservesCoreErrors() throws Exception {
        when(core.lastHistory(any())).thenThrow(error(404, "{\"errorCode\":\"core-001\",\"message\":\"Account not found\"}"));
        mvc.perform(post("/v1/transaction/last-mutation").contentType(MediaType.APPLICATION_JSON)
                .content("{\"accountNumber\":\"missing\"}"))
                .andExpect(status().isNotFound()).andExpect(jsonPath("$.errorCode").value("core-001"));
    }
}
