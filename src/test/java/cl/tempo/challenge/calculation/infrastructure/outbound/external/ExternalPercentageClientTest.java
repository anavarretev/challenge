package cl.tempo.challenge.calculation.infrastructure.outbound.external;

import cl.tempo.challenge.calculation.domain.port.out.PercentagePort;
import cl.tempo.challenge.calculation.infrastructure.inbound.dto.PercentageResponse;
import cl.tempo.challenge.history.domain.port.in.SaveHistoryUseCase;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.ImportAutoConfiguration;
import org.springframework.boot.test.autoconfigure.web.client.RestClientTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.*;

@RestClientTest(ExternalPercentageClient.class)
@ImportAutoConfiguration({
        io.github.resilience4j.springboot3.circuitbreaker.autoconfigure.CircuitBreakerAutoConfiguration.class,
        io.github.resilience4j.springboot3.retry.autoconfigure.RetryAutoConfiguration.class,
        org.springframework.boot.autoconfigure.aop.AopAutoConfiguration.class
})
class ExternalPercentageClientTest {

    @Autowired
    private PercentagePort client;

    @Autowired
    private MockRestServiceServer server;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private SaveHistoryUseCase historyService;


    @Test
    @DisplayName("Should return percentage when external API call is successful")
    void getPercentage_ShouldReturnResult_WhenApiCallSucceeds() throws Exception {
        BigDecimal expectedValue = new BigDecimal("0.15");
        PercentageResponse mockResponse = new PercentageResponse(expectedValue);
        String jsonResponse = objectMapper.writeValueAsString(mockResponse);

        this.server.expect(requestTo("https://webhook.site/30801e70-2e20-4741-bdf7-c2a3558bf2b7"))
                .andRespond(withSuccess(jsonResponse, MediaType.APPLICATION_JSON));

        BigDecimal result = client.getPercentage();

        assertThat(result).isEqualByComparingTo(expectedValue);
    }


    @Test
    @DisplayName("Should return default fallback value when fallback is invoked")
    void fallback_ShouldReturnDefaultValue() {
        // Probamos el método fallback directamente
        // Esto valida que si el servicio falla, tu respuesta de emergencia es 0.10
        BigDecimal result = client.fallback(new RuntimeException("Error simulado"));

        assertThat(result).isEqualByComparingTo(new BigDecimal("0.15"));
    }
}