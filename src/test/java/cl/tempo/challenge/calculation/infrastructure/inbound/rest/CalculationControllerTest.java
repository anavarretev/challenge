package cl.tempo.challenge.calculation.infrastructure.inbound.rest;

import cl.tempo.challenge.calculation.domain.port.in.CalculateUseCase;
import cl.tempo.challenge.history.domain.port.in.SaveHistoryUseCase;
import cl.tempo.challenge.shared.filter.RateLimitFilter;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Pruebas de capa web para el controlador de cálculos.
 * Se enfoca en validar el contrato HTTP y la comunicación con el caso de uso.
 */
@WebMvcTest(CalculationController.class)
class CalculationControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private CalculateUseCase calculateUseCase;

    @MockBean
    private SaveHistoryUseCase historyService;




    @Test
    @DisplayName("Should return 200 OK and the calculation result when inputs are valid")
    void calculate_ShouldReturnOkAndResult_WhenInputsAreValid() throws Exception {
        // --- ARRANGE (Preparar) ---
        BigDecimal num1 = new BigDecimal("10");
        BigDecimal num2 = new BigDecimal("5");
        BigDecimal mockResult = new BigDecimal("16.50");

        // Simulamos el comportamiento del caso de uso
        when(calculateUseCase.calculate(any(BigDecimal.class), any(BigDecimal.class)))
                .thenReturn(mockResult);

        // --- ACT & ASSERT (Actuar y Verificar) ---
        mockMvc.perform(get("/calculate")
                        .param("num1", "10")
                        .param("num2", "5")
                        .contentType(MediaType.APPLICATION_JSON))
                // Verificamos que el status sea 200 OK
                .andExpect(status().isOk())
                // Verificamos que el JSON de respuesta tenga la estructura de CalculationResponse
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.result").value(16.50));
    }

    @Test
    @DisplayName("Should return 400 Bad Request when parameters are missing")
    void calculate_ShouldReturnBadRequest_WhenParamsAreMissing() throws Exception {
        // --- ACT & ASSERT ---
        // Intentamos llamar al endpoint sin enviar los parámetros requeridos
        mockMvc.perform(get("/calculate")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("Should return 500 Internal Server Error when use case throws an exception")
    void calculate_ShouldReturnError_WhenUseCaseFails() throws Exception {
        // --- ARRANGE ---
        when(calculateUseCase.calculate(any(), any()))
                .thenThrow(new RuntimeException("External service error"));

        // --- ACT & ASSERT ---
        mockMvc.perform(get("/calculate")
                        .param("num1", "10")
                        .param("num2", "5"))
                .andExpect(status().isInternalServerError());
    }
}