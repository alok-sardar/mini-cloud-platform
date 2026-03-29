package com.nimbus.auth.entities;

import lombok.*;
import org.postgresql.util.PGobject;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

@Table("audit_logs")
@Builder
@Getter
@Setter
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class AuditEntity {

    @Id
    private UUID id;

    private UUID userId;

    private String action;

    private PGobject metadata;

    private String eventType;

    private String status;

    @CreatedDate
    private Instant createdAt;

}
