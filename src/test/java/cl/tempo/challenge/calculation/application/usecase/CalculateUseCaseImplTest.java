package cl.tempo.challenge.calculation.application.usecase;

import cl.tempo.challenge.calculation.domain.port.out.PercentagePort;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CalculateUseCaseImplTest {

    @Mock
    private PercentagePort percentagePort;

    @InjectMocks
    private CalculateUseCaseImpl calculateUseCase;

    @Test
    @DisplayName("Should return the correct calculation when applying the percentage from the port")
    void calculate_ShouldReturnExpectedResult_WhenInputsAreValid() {
        // Given
        BigDecimal num1 = new BigDecimal("10");
        BigDecimal num2 = new BigDecimal("5");
        BigDecimal mockPercentage = new BigDecimal("0.10"); // Representing 10%

        // Mocking the outbound port behavior
        when(percentagePort.getPercentage()).thenReturn(mockPercentage);

        // When
        BigDecimal result = calculateUseCase.calculate(num1, num2);

        // Then
        assertThat(result)
                .isNotNull()
                .isEqualByComparingTo(new BigDecimal("16.50"));

        // Verify that the port was called exactly once
        verify(percentagePort, times(1)).getPercentage();
    }

    @Test
    @DisplayName("Should propagate exception when percentage port fails")
    void calculate_ShouldThrowException_WhenPortFails() {
        // Given
        BigDecimal num1 = new BigDecimal("10");
        BigDecimal num2 = new BigDecimal("5");;

        when(percentagePort.getPercentage()).thenThrow(new RuntimeException("External service unavailable"));

        // When / Then
        org.junit.jupiter.api.Assertions.assertThrows(RuntimeException.class, () -> {
            calculateUseCase.calculate(num1, num2);
        });

        verify(percentagePort, times(1)).getPercentage();
    }
}