package cl.tempo.challenge.history.infrastructure.outbound.persistence.repository;

import cl.tempo.challenge.history.infrastructure.outbound.persistence.entity.ApiCallHistoryEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface JpaApiCallHistoryRepository extends JpaRepository<ApiCallHistoryEntity, Long>{
}
