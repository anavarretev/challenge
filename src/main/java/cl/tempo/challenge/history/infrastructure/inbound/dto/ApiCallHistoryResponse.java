package cl.tempo.challenge.history.infrastructure.inbound.dto;

import java.time.LocalDateTime;

public record ApiCallHistoryResponse(Long id,
                                     LocalDateTime createdAt,
                                     String endpoint,
                                     String request,
                                     String response,
                                     String status) { }
