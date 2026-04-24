package cl.tempo.challenge.history.infrastructure.outbound.persistence.adapter;

import cl.tempo.challenge.history.domain.model.ApiCallHistory;
import cl.tempo.challenge.history.domain.model.ApiCallHistoryDetail;
import cl.tempo.challenge.history.infrastructure.inbound.dto.PageResponse;
import cl.tempo.challenge.history.infrastructure.outbound.persistence.entity.ApiCallHistoryEntity;
import cl.tempo.challenge.history.infrastructure.outbound.persistence.repository.JpaApiCallHistoryRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Test de integración para el adaptador de persistencia.
 * @DataJpaTest configura una base de datos embebida para pruebas reales de JPA.
 */
@DataJpaTest
class ApiCallHistoryRepositoryAdapterTest {

    @Autowired
    private JpaApiCallHistoryRepository jpaRepository;

    private ApiCallHistoryRepositoryAdapter adapter;

    @BeforeEach
    void setUp() {
        // Inicializamos el adaptador manualmente con el repositorio real de Spring Data
        adapter = new ApiCallHistoryRepositoryAdapter(jpaRepository);
    }

    @Test
    @DisplayName("Should save a domain model as a JPA entity")
    void save_ShouldPersistEntity_WhenDomainModelIsValid() {
        ApiCallHistoryDetail domainModel = new ApiCallHistoryDetail(
                null,
                LocalDateTime.now(),
                "/api/test",
                "request-data",
                "response-data",
                "OK"
        );
        adapter.save(domainModel);

        // Verificamos directamente en la base de datos que el registro exista
        var entities = jpaRepository.findAll();
        assertThat(entities).hasSize(1);

        ApiCallHistoryEntity savedEntity = entities.get(0);
        assertThat(savedEntity.getEndpoint()).isEqualTo("/api/test");
        assertThat(savedEntity.getId()).isNotNull(); // El ID debe haber sido generado por la DB
    }

    @Test
    @DisplayName("Should return a paged PageResponse of domain models")
    void findAll_ShouldReturnMappedPageResponse_WhenDataExists() {
        // --- ARRANGE ---
        // Insertamos datos directamente usando el JPA Repository para tener algo que leer
        ApiCallHistoryEntity entity = ApiCallHistoryEntity.builder()
                .createdAt(LocalDateTime.now())
                .endpoint("/api/calculation")
                .request("req")
                .response("res")
                .build();
        jpaRepository.save(entity);

        Pageable pageable = PageRequest.of(0, 10);

        // --- ACT ---
        PageResponse<ApiCallHistory> result = adapter.findAll(pageable);

        // --- ASSERT ---
        assertThat(result).isNotNull();
        assertThat(result.content()).hasSize(1);

        // Verificamos que el mapeo de Entidad -> Dominio sea correcto
        ApiCallHistory firstResult = result.content().get(0);
        assertThat(firstResult.endpoint()).isEqualTo("/api/calculation");
        assertThat(firstResult.id()).isEqualTo(entity.getId());

        // Verificamos metadatos de paginación
        assertThat(result.totalElements()).isEqualTo(1);
        assertThat(result.page()).isEqualTo(0);
    }
}