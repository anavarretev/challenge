package cl.tempo.challenge.history.domain.port.in;

import cl.tempo.challenge.history.domain.model.ApiCallHistory;

import cl.tempo.challenge.history.domain.model.ApiCallHistoryDetail;
import cl.tempo.challenge.history.infrastructure.inbound.dto.PageResponse;
import org.springframework.data.domain.Pageable;


public interface GetHistoryUseCase {
    PageResponse<ApiCallHistory> getHistory(Pageable pageable);
    ApiCallHistoryDetail getHistoryDatail(long id);
}
