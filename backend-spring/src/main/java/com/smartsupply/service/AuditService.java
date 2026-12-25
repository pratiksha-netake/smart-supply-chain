package com.smartsupply.service;

import com.smartsupply.entity.AuditLog;
import com.smartsupply.repository.AuditLogRepository;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AuditService {

    private final AuditLogRepository auditLogRepository;

    public AuditService(AuditLogRepository auditLogRepository) {
        this.auditLogRepository = auditLogRepository;
    }

    public void log(String action, String entityType, String entityId, String details) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String email = (auth != null && auth.getName() != null) ? auth.getName() : "system@smartsupply.ai";
        String role = (auth != null && !auth.getAuthorities().isEmpty())
            ? auth.getAuthorities().iterator().next().getAuthority().replace("ROLE_", "")
            : "SYSTEM";

        AuditLog entry = new AuditLog();
        entry.setActorEmail(email);
        entry.setActorRole(role);
        entry.setAction(action);
        entry.setEntityType(entityType);
        entry.setEntityId(entityId);
        entry.setDetails(details);
        auditLogRepository.save(entry);
    }

    public List<AuditLog> getRecentLogs() {
        return auditLogRepository.findTop150ByOrderByCreatedAtDesc();
    }
}
