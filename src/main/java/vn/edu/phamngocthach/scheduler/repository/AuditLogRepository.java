package vn.edu.phamngocthach.scheduler.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import vn.edu.phamngocthach.scheduler.entity.AuditLog;

public interface AuditLogRepository extends JpaRepository<AuditLog, Long> {}

