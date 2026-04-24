package cl.tempo.challenge.history.infrastructure.inbound.rest;

import cl.tempo.challenge.history.domain.model.ApiCallHistory;
import cl.tempo.challenge.history.domain.model.ApiCallHistoryDetail;
import cl.tempo.challenge.history.domain.port.in.GetHistoryUseCase;

import cl.tempo.challenge.history.infrastructure.inbound.dto.ApiCallHistoryResponse;
import cl.tempo.challenge.history.infrastructure.inbound.dto.PageResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.web.bind.annotation.*;


@RestController
@RequestMapping("/history")
@RequiredArgsConstructor
@Tag(name = "History", description = "Historial de llamadas")
public class ApiCallHistoryController {

    private final GetHistoryUseCase useCase;

    @Operation(
            summary = "Obtiene historial paginado",
            description = "Retorna el historial de llamadas a la API"
    )
    @GetMapping
    public PageResponse<ApiCallHistory> getHistory(@Parameter(description = "Número de página", example = "0")
                               @RequestParam(defaultValue = "0") int page,
                                                   @Parameter(description = "Tamaño de página", example = "10")
                               @RequestParam(defaultValue = "10") int size) {
        return useCase.getHistory(PageRequest.of(page, size));
    }


    @GetMapping("/{id}")
    public ApiCallHistoryDetail getHistoryDetail(
            @Parameter(description = "Id de un detalle", example = "1")
            @PathVariable long id
    ) {
        return useCase.getHistoryDatail(id);
    }
}
