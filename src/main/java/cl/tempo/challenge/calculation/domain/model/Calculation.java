package cl.tempo.challenge.calculation.domain.model;

import java.math.BigDecimal;

public record Calculation( BigDecimal num1,
                           BigDecimal num2,
                           BigDecimal percentage) {

    public BigDecimal result() {
        BigDecimal sum = num1.add(num2);
        return sum.add(sum.multiply(percentage));
    }
}
