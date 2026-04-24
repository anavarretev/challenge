package cl.tempo.challenge.shared.filter;

import cl.tempo.challenge.history.domain.port.in.SaveHistoryUseCase;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import jakarta.servlet.FilterChain;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.io.PrintWriter;
import java.io.StringWriter;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RateLimitFilterTest {

    @Mock
    private SaveHistoryUseCase historyService;

    @Mock
    private FilterChain filterChain;

    @Mock
    private HttpServletRequest request;

    @Mock
    private HttpServletResponse response;

    @Spy
    private ObjectMapper objectMapper = new ObjectMapper().registerModule(new JavaTimeModule());

    @InjectMocks
    private RateLimitFilter rateLimitFilter;

    @BeforeEach
    void setUp() {
        // Configuración de valores @Value
        ReflectionTestUtils.setField(rateLimitFilter, "maxRequest", 3);
        ReflectionTestUtils.setField(rateLimitFilter, "windowSeconds", 60L);

        // Mocking básico del request
        lenient().when(request.getRequestURI()).thenReturn("/api/calculate");
        lenient().when(request.getRequestURL()).thenReturn(new StringBuffer("http://localhost/api/calculate"));
        lenient().when(request.getRemoteAddr()).thenReturn("127.0.0.1");
    }

    @Test
    @DisplayName("Should block request with 429 error when limit is exceeded")
    void doFilter_ShouldBlock_WhenOverLimit() throws Exception {

        // 1. Preparamos el Writer para que el filtro pueda escribir el JSON sin dar NullPointerException
        StringWriter stringWriter = new StringWriter();
        PrintWriter printWriter = new PrintWriter(stringWriter);
        when(response.getWriter()).thenReturn(printWriter);

        // 2. Realizamos 3 peticiones (el límite máximo configurado)
        for (int i = 0; i < 3; i++) {
            rateLimitFilter.doFilter(request, response, filterChain);
        }

        // La 4ta petición debe disparar el límite
        rateLimitFilter.doFilter(request, response, filterChain);

        // CORRECCIÓN: Sintaxis estándar de Mockito para verificar el status
        verify(response, times(1)).setStatus(429);

        // Verificamos que se llamó al servicio de historial para registrar el error 429
        verify(historyService, times(1)).saveAsync(any());

        // Verificamos que el filtro no permitió que la 4ta llamada llegara al FilterChain
        verify(filterChain, times(3)).doFilter(request, response);
    }

    @Test
    @DisplayName("Should allow request when limit is not exceeded")
    void doFilter_ShouldAllow_WhenUnderLimit() throws Exception {
        rateLimitFilter.doFilter(request, response, filterChain);

        verify(filterChain, times(1)).doFilter(request, response);
        verify(response, never()).setStatus(429);
    }
}