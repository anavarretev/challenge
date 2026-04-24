package cl.tempo.challenge.history.domain.model;

import java.time.LocalDateTime;

public record ApiCallHistoryDetail(Long id,
                                   LocalDateTime createdAt,
                                   String endpoint,
                                   String request,
                                   String response,
                                   String status) { }
