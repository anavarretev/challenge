package cl.tempo.challenge.history.domain.model;

import java.time.LocalDateTime;

public record ApiCallHistory(Long id,
                             LocalDateTime createdAt,
                             String endpoint,
                             String status) {
}
