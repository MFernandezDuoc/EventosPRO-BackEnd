package com.eventospro.auditoria.repository;

import com.eventospro.auditoria.domain.RegistroAuditoria;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RegistroAuditoriaRepository extends JpaRepository<RegistroAuditoria, String> {

}
