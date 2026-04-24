package cl.tempo.challenge.shared.exception;

// --- JUnit 5 & Assertions ---
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

// --- Mockito ---
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

// --- Spring Framework (Web & Test) ---
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

// --- Jakarta Servlet ---
import jakarta.servlet.http.HttpServletRequest;

// --- Jackson (JSON) ---
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

// --- Clases de tu Proyecto ---
import cl.tempo.challenge.history.domain.model.ApiCallHistory;
import cl.tempo.challenge.history.domain.port.in.SaveHistoryUseCase;
import cl.tempo.challenge.shared.dto.ErrorResponse;

// --- Java Core ---
import java.time.LocalDateTime;

/**
 * Pruebas unitarias para el manejador global de excepciones.
 * Utilizamos un controlador "ficticio" para disparar las excepciones.
 */
@ExtendWith(MockitoExtension.class)
class GlobalExceptionHandlerTest {

    private MockMvc mockMvc;

    @Mock
    private SaveHistoryUseCase historyService;

    @Spy
    private ObjectMapper objectMapper = new ObjectMapper().registerModule(new JavaTimeModule());

    @InjectMocks
    private GlobalExceptionHandler globalExceptionHandler;

    /**
     * Controlador interno para disparar excepciones controladas en los tests.
     */
    @RestController
    static class ExceptionTestController {
        @GetMapping("/test-illegal")
        public void throwIllegal() { throw new IllegalArgumentException("Invalid argument test"); }

        @GetMapping("/test-external")
        public void throwExternal() { throw new ExternalServiceException("External error test"); }

    }

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(new ExceptionTestController())
                .setControllerAdvice(globalExceptionHandler)
                .build();
    }

    @Test
    @DisplayName("Should return 400 Bad Request and save history when IllegalArgumentException occurs")
    void handleBadRequest_ShouldReturn400_WhenIllegalArgumentException() throws Exception {
        mockMvc.perform(get("/test-illegal"))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.message").value("Invalid argument test"))
                .andExpect(jsonPath("$.status").value(400));

        verify(historyService, times(1)).saveAsync(any());
    }

    @Test
    @DisplayName("Should return 503 Service Unavailable when ExternalServiceException occurs")
    void handleExternalServiceException_ShouldReturn503_WhenExternalError() throws Exception {
        mockMvc.perform(get("/test-external"))
                .andExpect(status().isServiceUnavailable())
                .andExpect(jsonPath("$.message").value("External error test"))
                .andExpect(jsonPath("$.status").value(503));

        verify(historyService, times(1)).saveAsync(any());
    }


    @Test
    @DisplayName("Should return 400 when parameter type mismatch occurs")
    void handleTypeMismatch_ShouldReturn400_WhenInvalidType() throws Exception {
        MethodArgumentTypeMismatchException mockEx = new MethodArgumentTypeMismatchException(
                "abc",
                Integer.class,
                "id",
                null,
                new RuntimeException()
        );

        HttpServletRequest mockRequest = mock(HttpServletRequest.class);
        when(mockRequest.getRequestURI()).thenReturn("/api/test");
        when(mockRequest.getRequestURL()).thenReturn(new StringBuffer("http://localhost/api/test"));

        ResponseEntity<ErrorResponse> response = globalExceptionHandler.handleTypeMismatch(mockEx, mockRequest);

        ErrorResponse body = response.getBody(); // Si esto falla, usa: (ErrorResponse) response.getBody();
        assertNotNull(body);
        assertEquals("Invalid value 'abc' for parameter 'id'", body.message());
        assertEquals(400, body.status());

        verify(historyService, times(1)).saveAsync(any());
    }
}