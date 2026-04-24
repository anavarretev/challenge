package cl.tempo.challenge.calculation.infrastructure.outbound.external;

import cl.tempo.challenge.calculation.domain.port.out.PercentagePort;
import cl.tempo.challenge.calculation.infrastructure.inbound.dto.PercentageResponse;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.math.BigDecimal;

@Component
public class ExternalPercentageClient  implements PercentagePort {

    private final RestClient restClient;

    private BigDecimal lastValue = BigDecimal.valueOf(0.10); // Valor inicial por defecto

    public ExternalPercentageClient(
            RestClient.Builder restClientBuilder,
            @Value("${app.external.percentage-api-url}") String url) {
        this.restClient = restClientBuilder.baseUrl(url).build();
    }


    @Override
    @Cacheable(value = "percentageCache", key = "'fixedPercentage'")
    @Retry(name = "externalService", fallbackMethod = "fallback")
    @CircuitBreaker(name = "externalService", fallbackMethod = "fallback")
    public BigDecimal getPercentage() {
        PercentageResponse percentage = restClient.get()
                .retrieve()
                .onStatus(HttpStatusCode::is5xxServerError, (request, response) -> {
                    // Error cuando el servicio externo falla (500, 503, etc.)
                    throw new RuntimeException("External service encountered a server error");
                })
                .onStatus(HttpStatusCode::is4xxClientError, (request, response) -> {
                    // Error cuando enviamos algo mal o no encuentra el recurso (400, 404)
                    throw new RuntimeException("External service returned a client error");
                })
                .body(PercentageResponse.class);

        if (percentage == null || percentage.result() == null) {
            throw new RuntimeException("Invalid or empty response from external service");
        }

        lastValue = percentage.result();
        return percentage.result();
    }

    public BigDecimal fallback(Throwable t) {
        if (lastValue != null) {
            return lastValue;
        }
        throw new RuntimeException("External service unavailable and no fallback value available");
    }



}
