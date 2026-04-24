package cl.tempo.challenge;

import cl.tempo.challenge.calculation.domain.port.in.CalculateUseCase;
import cl.tempo.challenge.history.domain.port.in.GetHistoryUseCase;
import cl.tempo.challenge.history.domain.port.in.SaveHistoryUseCase;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.ApplicationContext;
import org.springframework.test.context.ActiveProfiles;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@ActiveProfiles("test")
class ChallengeApplicationTests {

	@MockBean
	private SaveHistoryUseCase saveHistoryUseCase;

	@MockBean
	private CalculateUseCase calculateUseCase;

	@MockBean
	private GetHistoryUseCase getHistoryUseCase;

	@Autowired
	private ApplicationContext applicationContext;

	@Test
	@DisplayName("The application context should load correctly")
	void contextLoads() {
		// Si llegamos aquí, el contexto de Spring arrancó con éxito
		assertThat(applicationContext).isNotNull();
	}
}
