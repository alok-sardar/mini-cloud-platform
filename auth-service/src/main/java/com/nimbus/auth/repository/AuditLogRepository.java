package com.nimbus.auth.repository;

import com.nimbus.auth.entities.AuditEntity;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface AuditLogRepository extends CrudRepository<AuditEntity, UUID> {
}
