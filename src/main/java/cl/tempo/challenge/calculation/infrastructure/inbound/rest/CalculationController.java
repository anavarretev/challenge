package cl.tempo.challenge.calculation.infrastructure.inbound.rest;

import cl.tempo.challenge.calculation.domain.port.in.CalculateUseCase;
import cl.tempo.challenge.calculation.infrastructure.inbound.dto.CalculationResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;

@RestController
@RequestMapping("/calculate")
@RequiredArgsConstructor
@Tag(name = "Calculation", description = "Operaciones de cálculo")
public class CalculationController {

    private final CalculateUseCase useCase;


    @Operation(
            summary = "Calcula suma con porcentaje dinámico",
            description = "Suma num1 + num2 y aplica un porcentaje obtenido de un servicio externo"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Cálculo exitoso"),
            @ApiResponse(responseCode = "400", description = "Cálculo exitoso"),
            @ApiResponse(responseCode = "429", description = "Rate limit excedido"),
            @ApiResponse(responseCode = "500", description = "Error interno")
    })
    @GetMapping
    public CalculationResponse calculate(@RequestParam BigDecimal num1,
                                         @RequestParam BigDecimal num2) {

        BigDecimal result = useCase.calculate(num1, num2);
        return new CalculationResponse(result);
    }
}
