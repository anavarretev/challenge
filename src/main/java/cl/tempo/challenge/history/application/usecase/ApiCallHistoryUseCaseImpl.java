package cl.tempo.challenge.history.application.usecase;


import cl.tempo.challenge.history.domain.model.ApiCallHistory;
import cl.tempo.challenge.history.domain.model.ApiCallHistoryDetail;
import cl.tempo.challenge.history.domain.port.in.GetHistoryUseCase;
import cl.tempo.challenge.history.domain.port.in.SaveHistoryUseCase;
import cl.tempo.challenge.history.domain.port.out.ApiCallHistoryRepositoryPort;
import cl.tempo.challenge.history.infrastructure.inbound.dto.PageResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ApiCallHistoryUseCaseImpl implements GetHistoryUseCase, SaveHistoryUseCase {

    private final ApiCallHistoryRepositoryPort repository;


    @Async
    public void saveAsync(ApiCallHistoryDetail apiCallHistory) {
        try {
            repository.save(apiCallHistory);
        } catch (Exception ignored) {}
    }

    @Override
    public PageResponse<ApiCallHistory> getHistory(Pageable pageable) {
        return repository.findAll(pageable);
    }

    @Override
    public ApiCallHistoryDetail getHistoryDatail(long id) {
        return repository.findById(id);
    }

}
