package cl.tempo.challenge.shared.config;

import cl.tempo.challenge.history.domain.model.ApiCallHistory;
import cl.tempo.challenge.history.domain.model.ApiCallHistoryDetail;
import cl.tempo.challenge.history.domain.port.in.SaveHistoryUseCase;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import jakarta.servlet.http.HttpServletRequest;
import org.aspectj.lang.ProceedingJoinPoint;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Test unitario para el Aspecto de Logging de API.
 * Verifica que las llamadas interceptadas se guarden correctamente en el historial.
 */
@ExtendWith(MockitoExtension.class)
class ApiLoggingAspectTest {

    @Mock
    private SaveHistoryUseCase historyService;

    @Mock
    private ProceedingJoinPoint joinPoint;

    @Mock
    private HttpServletRequest request;

    @Mock
    private ServletRequestAttributes attributes;

    @Spy
    private ObjectMapper objectMapper = new ObjectMapper().registerModule(new JavaTimeModule());

    @InjectMocks
    private ApiLoggingAspect apiLoggingAspect;

    @BeforeEach
    void setUp() {
        // Configuramos el contexto de Spring para que devuelva nuestro mock de Request
        RequestContextHolder.setRequestAttributes(attributes);
        when(attributes.getRequest()).thenReturn(request);

        // Datos básicos de la petición simulada
        when(request.getRequestURL()).thenReturn(new StringBuffer("http://localhost/api/test"));
        when(joinPoint.getArgs()).thenReturn(new Object[]{"arg1", 10});
    }

    @AfterEach
    void tearDown() {
        // Limpiamos el contexto para evitar interferencia entre tests
        RequestContextHolder.resetRequestAttributes();
    }

    @Test
    @DisplayName("Should save history and return result when method execution is successful")
    void logApiCall_ShouldSaveHistory_WhenExecutionIsSuccessful() throws Throwable {
        // --- ARRANGE ---
        Object expectedResult = "Success Response";
        when(joinPoint.proceed()).thenReturn(expectedResult);

        Object actualResult = apiLoggingAspect.logApiCall(joinPoint);

        assertThat(actualResult).isEqualTo(expectedResult);

        // Verificamos que se llamó al historial con la respuesta exitosa serializada
        verify(historyService, times(1)).saveAsync(any(ApiCallHistoryDetail.class));
    }

    @Test
    @DisplayName("Should save exception message in history and rethrow when method execution fails")
    void logApiCall_ShouldSaveErrorInHistory_WhenExecutionFails() throws Throwable {
        RuntimeException exception = new RuntimeException("Test Exception");
        when(joinPoint.proceed()).thenThrow(exception);

        // Verificamos que la excepción se relanza hacia el cliente (GlobalExceptionHandler)
        assertThatThrownBy(() -> apiLoggingAspect.logApiCall(joinPoint))
                .isEqualTo(exception);

        // Verificamos que incluso fallando, se guardó el error en el historial
        verify(historyService, times(1)).saveAsync(argThat(history ->
                history.response().contains("Test Exception")
        ));
    }
}