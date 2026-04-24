package cl.tempo.challenge.history.domain.port.in;

import cl.tempo.challenge.history.domain.model.ApiCallHistory;
import cl.tempo.challenge.history.domain.model.ApiCallHistoryDetail;

public interface SaveHistoryUseCase {
    void saveAsync(ApiCallHistoryDetail history);
}
