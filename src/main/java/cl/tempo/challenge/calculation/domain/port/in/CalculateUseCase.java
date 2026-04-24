package cl.tempo.challenge.calculation.domain.port.in;

import java.math.BigDecimal;

public interface CalculateUseCase {
    BigDecimal calculate(BigDecimal num1, BigDecimal num2);
}
