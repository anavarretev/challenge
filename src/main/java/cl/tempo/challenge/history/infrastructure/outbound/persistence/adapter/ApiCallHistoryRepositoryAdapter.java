package cl.tempo.challenge.history.infrastructure.outbound.persistence.adapter;

import cl.tempo.challenge.history.domain.model.ApiCallHistory;
import cl.tempo.challenge.history.domain.model.ApiCallHistoryDetail;
import cl.tempo.challenge.history.domain.port.out.ApiCallHistoryRepositoryPort;

import cl.tempo.challenge.history.infrastructure.inbound.dto.PageResponse;
import cl.tempo.challenge.history.infrastructure.outbound.persistence.entity.ApiCallHistoryEntity;
import cl.tempo.challenge.history.infrastructure.outbound.persistence.repository.JpaApiCallHistoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;

import java.util.List;

@RequiredArgsConstructor
@Component
public class ApiCallHistoryRepositoryAdapter implements ApiCallHistoryRepositoryPort {

    private final JpaApiCallHistoryRepository repository;

    @Override
    public void save(ApiCallHistoryDetail history) {
        ApiCallHistoryEntity entity = ApiCallHistoryEntity.builder()
                .createdAt(history.createdAt())
                .endpoint(history.endpoint())
                .request(history.request())
                .response(history.response())
                .status(history.status())
                .build();

        repository.save(entity);
    }

    @Override
    public PageResponse<ApiCallHistory> findAll(Pageable pageable) {

        Page<ApiCallHistoryEntity> result = repository.findAll(pageable);

        List<ApiCallHistory> content = result.getContent().stream()
                .map(e -> new ApiCallHistory(
                        e.getId(),
                        e.getCreatedAt(),
                        e.getEndpoint(),
                        e.getStatus()
                ))
                .toList();

        return new PageResponse<>(
                content,
                result.getNumber(),
                result.getSize(),
                result.getTotalElements(),
                result.getTotalPages()
        );
    }

    @Override
    public ApiCallHistoryDetail findById(long id) {
        return repository.findById(id)
                .map(entity -> new ApiCallHistoryDetail(
                        entity.getId(),
                        entity.getCreatedAt(),
                        entity.getEndpoint(),
                        entity.getRequest(),
                        entity.getResponse(),
                        entity.getStatus()
                ))
                .orElseThrow(() -> new RuntimeException("History not found with id: " + id));
    }

}
