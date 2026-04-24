package cl.tempo.challenge.history.application.usecase;

import cl.tempo.challenge.history.domain.model.ApiCallHistory;
import cl.tempo.challenge.history.domain.model.ApiCallHistoryDetail;
import cl.tempo.challenge.history.domain.port.out.ApiCallHistoryRepositoryPort;
import cl.tempo.challenge.history.infrastructure.inbound.dto.PageResponse;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

/**
 * Pruebas unitarias para el caso de uso de historial.
 * Se utiliza Mockito para aislar la lógica de negocio de la persistencia.
 */
@ExtendWith(MockitoExtension.class)
class ApiCallHistoryUseCaseImplTest {

    @Mock
    private ApiCallHistoryRepositoryPort repository;

    @InjectMocks
    private ApiCallHistoryUseCaseImpl apiCallHistoryUseCase;

    @Test
    @DisplayName("Should return a paged history with correct record mapping")
    void getHistory_ShouldReturnPageResponse_WhenCalled() {
        // --- ARRANGE ---
        // Preparamos el objeto de paginación de Spring Data
        Pageable pageable = PageRequest.of(0, 10);

        // Creamos un registro de ejemplo usando el constructor del Record ApiCallHistory
        ApiCallHistory historyEntry = new ApiCallHistory(
                1L,
                LocalDateTime.now(),
                "/api/calculation",
                "OK"
        );

        PageResponse<ApiCallHistory> expectedResponse = new PageResponse<>(
                List.of(historyEntry), // content
                0,                     // page
                10,                    // size
                1L,                    // totalElements
                1                      // totalPages
        );

        // Definimos el comportamiento del mock
        when(repository.findAll(pageable)).thenReturn(expectedResponse);

        PageResponse<ApiCallHistory> result = apiCallHistoryUseCase.getHistory(pageable);

        assertThat(result).isNotNull();

        assertThat(result.content())
                .isNotEmpty()
                .hasSize(1);

        assertThat(result.content().get(0).endpoint()).isEqualTo("/api/calculation");
        assertThat(result.totalElements()).isEqualTo(1L);

        // Verificamos que se llamó al puerto de salida una sola vez
        verify(repository, times(1)).findAll(pageable);
    }

    @Test
    @DisplayName("Should call repository save without propagating errors")
    void saveAsync_ShouldHandleSuccessAndExceptions() {
        // --- ARRANGE ---
        ApiCallHistoryDetail history = new ApiCallHistoryDetail(
                null,
                LocalDateTime.now(),
                "/api/save",
                "req",
                "res",
                "ERROR"
        );

        // --- ACT (Caso Exitoso) ---
        apiCallHistoryUseCase.saveAsync(history);

        // ASSERT: Verificamos interacción exitosa
        verify(repository, times(1)).save(history);

        // --- ARRANGE (Caso con Error) ---
        // Reiniciamos el mock para la siguiente prueba o usamos uno nuevo
        doThrow(new RuntimeException("Persistence Error")).when(repository).save(any());

        // --- ACT & ASSERT ---
        // Verificamos que el bloque try-catch con 'ignored' funciona y no lanza la excepción
        try {
            apiCallHistoryUseCase.saveAsync(history);
        } catch (Exception e) {
            org.junit.jupiter.api.Assertions.fail("La excepción no debería propagarse");
        }

        // Verificamos que se intentó guardar por segunda vez (una del éxito, una del error)
        verify(repository, times(2)).save(any());
    }
}