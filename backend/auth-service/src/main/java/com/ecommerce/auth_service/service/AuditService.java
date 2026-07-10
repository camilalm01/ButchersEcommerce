package com.ecommerce.auth_service.service;


import com.ecommerce.auth_service.model.AuditLog;
import com.ecommerce.auth_service.model.User;
import com.ecommerce.auth_service.repository.AuditLogRepository;

import org.springframework.stereotype.Service;

import java.time.LocalDateTime;



@Service
public class AuditService {


    private final AuditLogRepository auditLogRepository;

    public AuditService(
            AuditLogRepository auditLogRepository
    ){
        this.auditLogRepository = auditLogRepository;
    }


    public void save(
            User user,
            String event,
            String ipAddress
    ){
        AuditLog log = AuditLog.builder()
                .user(user)
                .event(event)
                .ipAddress(ipAddress)
                .createdAt(
                    LocalDateTime.now()
                )

                .build();


        auditLogRepository.save(log);

    }

}