package com.licenseiq.common;

import com.licenseiq.domain.audit.AuditLog;
import com.licenseiq.domain.audit.AuditLogRepository;
import com.licenseiq.security.UserPrincipal;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import java.lang.reflect.Method;

@Aspect
@Component
@RequiredArgsConstructor
@Slf4j
public class AuditAspect {

    private final AuditLogRepository auditLogRepository;

    @Around("@annotation(com.licenseiq.common.Audited)")
    public Object audit(ProceedingJoinPoint pjp) throws Throwable {
        MethodSignature sig    = (MethodSignature) pjp.getSignature();
        Method          method = sig.getMethod();
        Audited         ann    = method.getAnnotation(Audited.class);

        Object result = pjp.proceed();

        try {
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            AuditLog log = new AuditLog();
            log.setAction(ann.action());
            log.setType(ann.type());
            log.setResource(buildResource(pjp));

            if (auth != null && auth.getPrincipal() instanceof UserPrincipal principal) {
                log.setActorId(principal.getId());
                log.setActorName(principal.getName());
            }

            auditLogRepository.save(log);
        } catch (Exception e) {
            log.warn("Failed to write audit log: {}", e.getMessage());
        }

        return result;
    }

    private String buildResource(ProceedingJoinPoint pjp) {
        Object[] args = pjp.getArgs();
        if (args != null && args.length > 0 && args[0] != null) {
            return args[0].toString();
        }
        return pjp.getSignature().getName();
    }
}
