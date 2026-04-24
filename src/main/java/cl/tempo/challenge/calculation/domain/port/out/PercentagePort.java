package cl.tempo.challenge.calculation.domain.port.out;

import java.math.BigDecimal;

public interface PercentagePort {
    BigDecimal getPercentage();
    BigDecimal fallback(Throwable t);
}
