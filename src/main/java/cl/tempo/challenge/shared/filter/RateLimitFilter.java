package cl.tempo.challenge.shared.filter;

import cl.tempo.challenge.history.domain.model.ApiCallHistoryDetail;
import cl.tempo.challenge.history.domain.port.in.SaveHistoryUseCase;
import cl.tempo.challenge.shared.dto.ErrorResponse;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.time.Instant;
import java.time.LocalDateTime;
import java.util.Deque;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedDeque;

@Component
@RequiredArgsConstructor
public class RateLimitFilter implements Filter {

    @Value("${app.rate-limit.max-request}")
    private int maxRequest = 3;
    @Value("${app.rate-limit.window-seconds}")
    private long windowSeconds = 60;

    private static final String ERROR = "ERROR";
    private static final String SUCCESS = "SUCCESS";

    private final ObjectMapper objectMapper;
    private final Map<String, Deque<Instant>> requestsPerIp = new ConcurrentHashMap<>();
    private final SaveHistoryUseCase historyService;

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {


        // Urls permitidas (Swagger + Actuator)
        HttpServletRequest httpRequest = (HttpServletRequest) request;
        String uri = httpRequest.getRequestURI();

        if (isExcluded(uri)) {
            chain.doFilter(request, response);
            return;
        }


        String ip = request.getRemoteAddr();
        String endpoint = httpRequest.getRequestURL().toString();
        Instant now = Instant.now();

        requestsPerIp.computeIfAbsent(ip, k -> new ConcurrentLinkedDeque<>());
        Deque<Instant> timestamps = requestsPerIp.get(ip);

        synchronized (timestamps) {

            // 1. Limpiar requests fuera de la ventana (últimos 60 segundos)
            Instant cutoff = now.minusSeconds(windowSeconds);

            while (!timestamps.isEmpty() && timestamps.peekFirst().isBefore(cutoff)) {
                timestamps.pollFirst();
            }

            // 2. Validar límite
            if (timestamps.size() >= maxRequest) {


                ErrorResponse error = new ErrorResponse(
                        "Too many requests (max 3 per minute)",
                        HttpStatus.TOO_MANY_REQUESTS.getReasonPhrase(),
                        HttpStatus.TOO_MANY_REQUESTS.value(),
                        httpRequest.getRequestURI(),
                        LocalDateTime.now()
                );

                HttpServletResponse httpResponse = (HttpServletResponse) response;
                httpResponse.setStatus(429);
                httpResponse.setContentType("application/json");
                httpResponse.getWriter().write(objectMapper.writeValueAsString(error));


                historyService.saveAsync(new ApiCallHistoryDetail(
                        null,
                        LocalDateTime.now(),
                        endpoint,
                        null,
                        objectMapper.writeValueAsString(error),
                        ERROR
                ));

                return;
            }

            // 3. Registrar request actual
            timestamps.addLast(now);
        }

        // 4. Continuar flujo
        chain.doFilter(request, response);

    }

    // Omite las siguiente urls para no ser bloquedas por RateLimit
    private boolean isExcluded(String uri) {
        return uri.startsWith("/api/v1/swagger-ui")
                || uri.startsWith("/v3/api-docs")
                || uri.startsWith("/api/v1/actuator")
                || uri.startsWith("/api/v1/swagger-ui.html");
    }

}
