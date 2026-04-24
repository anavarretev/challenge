package cl.tempo.challenge.history.infrastructure.inbound.rest;

import cl.tempo.challenge.history.domain.model.ApiCallHistory;
import cl.tempo.challenge.history.domain.port.in.GetHistoryUseCase;
import cl.tempo.challenge.history.domain.port.in.SaveHistoryUseCase;
import cl.tempo.challenge.history.infrastructure.inbound.dto.PageResponse;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Test de rebanada (Slice Test) para el controlador de historial.
 * Solo carga la infraestructura necesaria para probar endpoints REST.
 */
@WebMvcTest(ApiCallHistoryController.class)
class ApiCallHistoryControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private GetHistoryUseCase useCase;

    @MockBean
    private SaveHistoryUseCase historyService;

    @Test
    @DisplayName("Should return 200 OK and paged history when calling GET /history")
    void getHistory_ShouldReturnOkAndData_WhenParametersAreValid() throws Exception {
        // --- ARRANGE ---
        // Preparamos datos de ejemplo para el mock
        ApiCallHistory historyEntry = new ApiCallHistory(
                1L,
                LocalDateTime.now(),
                "/api/calculation",
                "SUCCESS"
        );

        PageResponse<ApiCallHistory> mockResponse = new PageResponse<>(
                List.of(historyEntry), 0, 10, 1, 1
        );

        // Configuramos el mock del caso de uso
        when(useCase.getHistory(any(PageRequest.class))).thenReturn(mockResponse);

        // --- ACT & ASSERT ---
        // Realizamos la petición GET con parámetros de consulta (query params)
        mockMvc.perform(get("/history")
                        .param("page", "0")
                        .param("size", "10")
                        .contentType(MediaType.APPLICATION_JSON))
                // Verificamos que el estado HTTP sea 200 OK
                .andExpect(status().isOk())
                // Verificamos la estructura del JSON de respuesta usando JSONPath
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.content[0].endpoint").value("/api/calculation"))
                .andExpect(jsonPath("$.totalElements").value(1))
                .andExpect(jsonPath("$.page").value(0));
    }

    @Test
    @DisplayName("Should use default parameters when none are provided")
    void getHistory_ShouldUseDefaults_WhenNoParamsProvided() throws Exception {
        // --- ARRANGE ---
        PageResponse<ApiCallHistory> emptyResponse = new PageResponse<>(
                List.of(), 0, 10, 0, 0
        );

        when(useCase.getHistory(PageRequest.of(0, 10))).thenReturn(emptyResponse);

        // --- ACT & ASSERT ---
        mockMvc.perform(get("/history"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.size").value(10));
    }
}