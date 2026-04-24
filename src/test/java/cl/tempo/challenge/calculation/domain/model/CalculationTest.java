package cl.tempo.challenge.calculation.domain.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Test unitario para la entidad de dominio Calculation.
 * Al ser un Record de Java 21, probamos directamente su lógica de negocio
 * sin necesidad de mocks, asegurando la precisión matemática.
 */
class CalculationTest {

    @Test
    @DisplayName("Should calculate result correctly when percentage is positive")
    void result_ShouldReturnCorrectValue_WhenPercentageIsPositive() {
        /*
         Definimos los datos de entrada.
         Nota: Usamos Strings en el constructor de BigDecimal para evitar errores de precisión de punto flotante.
        */
        Calculation calculation = new Calculation(
                new BigDecimal("10"),
                new BigDecimal("5"),
                new BigDecimal("0.10")
        );

        BigDecimal result = calculation.result();

        // Verificamos que el resultado no sea nulo.
        assertThat(result).isNotNull();

        /* Comparamos el resultado.
           Usamos isEqualByComparingTo porque BigDecimal considera que los valores
           como "16.5" y "16.50" son diferentes.
        */
        assertThat(result).isEqualByComparingTo(new BigDecimal("16.5"));

    }

    @Test
    @DisplayName("Should return the sum only when percentage is zero")
    void result_ShouldReturnSum_WhenPercentageIsZero() {
        /* Esto es un caso de borde:
           El porcentaje es cero.
           El resultado debería ser solo la suma de los números.
         */
        Calculation calculation = new Calculation(
                new BigDecimal("20"),
                new BigDecimal("30"),
                BigDecimal.ZERO
        );

        BigDecimal result = calculation.result();
        assertThat(result).isEqualByComparingTo(new BigDecimal("50"));
    }

    /**
     * Test parametrizado para validar múltiples escenarios en una sola ejecución.
     * Esto mejora la cobertura de código probando valores positivos, negativos y ceros.
     */
    @ParameterizedTest
    @DisplayName("Should handle various calculation scenarios correctly")
    @CsvSource({
            // num1, num2, percentage, expected_result
            "10, 20, 0.25, 37.50",   // (10+20) * 1.25 = 37.5
            "0, 0, 0.10, 0.00",      // (0+0) * 1.1 = 0
            "5, 5, 1.00, 20.00",     // (5+5) * 2.0 = 20
            "-10, 5, 0.10, -5.5"     // (-10+5) * 1.1 = -5.5 (Prueba con números negativos)
    })
    void result_ShouldHandleMultipleScenarios(
            String num1, String num2, String percentage, String expected) {

        // Los parámetros del CsvSource entran como String y se convierten a BigDecimal.
        Calculation calculation = new Calculation(
                new BigDecimal(num1),
                new BigDecimal(num2),
                new BigDecimal(percentage)
        );

        // En tests simples parametrizados, se puede combinar la ejecución y la verificación.
        assertThat(calculation.result())
                .as("Checking calculation for inputs: %s, %s with %s percentage", num1, num2, percentage)
                .isEqualByComparingTo(new BigDecimal(expected));
    }
}