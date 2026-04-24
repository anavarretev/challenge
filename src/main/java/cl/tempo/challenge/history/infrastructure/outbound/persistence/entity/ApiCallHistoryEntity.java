package cl.tempo.challenge.history.infrastructure.outbound.persistence.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "api_call_history")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ApiCallHistoryEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "created_at")
    private LocalDateTime createdAt;
    private String endpoint;

    @Column(length = 2000)
    private String request;

    @Lob // Indica que es un "Large Object"
    @Column(columnDefinition = "TEXT") // Esto define explícitamente el tipo en el DDL
    private String response;

    @Column(length = 50)
    private String status;
}
