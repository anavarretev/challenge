package cl.tempo.challenge.calculation.application.usecase;

import cl.tempo.challenge.calculation.domain.model.Calculation;
import cl.tempo.challenge.calculation.domain.port.in.CalculateUseCase;
import cl.tempo.challenge.calculation.domain.port.out.PercentagePort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;

@RequiredArgsConstructor
@Service
public class CalculateUseCaseImpl implements CalculateUseCase {

    private final PercentagePort percentagePort;


    @Override
    public BigDecimal calculate(BigDecimal num1, BigDecimal num2) {
        BigDecimal percentage = percentagePort.getPercentage();
        return new Calculation(num1, num2, percentage).result();
    }


}
