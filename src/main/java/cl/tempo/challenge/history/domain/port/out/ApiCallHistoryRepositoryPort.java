package cl.tempo.challenge.history.domain.port.out;

import cl.tempo.challenge.history.domain.model.ApiCallHistory;

import cl.tempo.challenge.history.domain.model.ApiCallHistoryDetail;
import cl.tempo.challenge.history.infrastructure.inbound.dto.PageResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface ApiCallHistoryRepositoryPort {
    void save(ApiCallHistoryDetail apiCallHistory);
    PageResponse<ApiCallHistory> findAll(Pageable pageable);
    ApiCallHistoryDetail findById(long id);

}
