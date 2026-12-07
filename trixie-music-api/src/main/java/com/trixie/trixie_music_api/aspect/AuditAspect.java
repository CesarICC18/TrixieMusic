package com.trixie.trixie_music_api.aspect;

import com.trixie.trixie_music_api.annotation.Auditar;
import com.trixie.trixie_music_api.model.enums.AuditStatus;
import com.trixie.trixie_music_api.service.AuditLogService;
import lombok.RequiredArgsConstructor;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.AfterThrowing;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;

import java.lang.reflect.Method;
import java.util.UUID;

@Aspect
@Component
@RequiredArgsConstructor
public class AuditAspect {

    private final AuditLogService auditLogService;

    @AfterReturning(pointcut = "@annotation(auditar)", returning = "result")
    public void logSuccess(JoinPoint joinPoint, Auditar auditar, Object result) {
        UUID entityId = extractEntityId(joinPoint.getArgs(), result);
        String detail = !auditar.detail().isBlank()
                ? auditar.detail()
                : "Operación ejecutada correctamente: " + joinPoint.getSignature().getName();

        auditLogService.registerLog(
                auditar.action(),
                AuditStatus.SUCCESS,
                auditar.entity(),
                entityId,
                detail
        );
    }

    @AfterThrowing(pointcut = "@annotation(auditar)", throwing = "ex")
    public void logFailure(JoinPoint joinPoint, Auditar auditar, Throwable ex) {
        UUID entityId = extractEntityId(joinPoint.getArgs(), null);
        String detail = "Error: " + (ex.getMessage() != null ? ex.getMessage() : ex.getClass().getSimpleName());

        auditLogService.registerLog(
                auditar.action(),
                AuditStatus.ERROR,
                auditar.entity(),
                entityId,
                detail
        );
    }

    private UUID extractEntityId(Object[] args, Object result) {
        UUID idFromResult = extractIdFromObject(result);
        if (idFromResult != null) {
            return idFromResult;
        }

        if (args != null) {
            for (Object arg : args) {
                if (arg instanceof UUID uuid) {
                    return uuid;
                }
            }
        }
        return null;
    }

    private UUID extractIdFromObject(Object obj) {
        if (obj == null) {
            return null;
        }

        if (obj instanceof ResponseEntity<?> responseEntity) {
            return extractIdFromObject(responseEntity.getBody());
        }
        try {
            Method getDataMethod = obj.getClass().getMethod("getData");
            Object data = getDataMethod.invoke(obj);
            if (data != null) {
                UUID idFromData = extractIdFromObject(data);
                if (idFromData != null) {
                    return idFromData;
                }
            }
        } catch (NoSuchMethodException ignored) {
            
        } catch (Exception ignored) {
            return null;
        }

        try {
            Method getIdMethod = obj.getClass().getMethod("getId");
            Object id = getIdMethod.invoke(obj);
            if (id instanceof UUID uuid) {
                return uuid;
            }
        } catch (Exception ignored) {
            return null;
        }
        return null;
    }
}
