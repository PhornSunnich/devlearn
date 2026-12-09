package nichy.devlearn.service;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import nichy.devlearn.entity.ActivityLog;
import nichy.devlearn.repository.ActivityLogRepository;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ActivityLogService {

    private final ActivityLogRepository activityLogRepository;

    public List<ActivityLog> getRecentLogs() {
        return activityLogRepository.findTop100ByOrderByCreatedAtDesc();
    }

    @Transactional
    public void log(String action, String entityType, String entityId, String details) {
        logForActor(resolveCurrentUser(), action, entityType, entityId, details);
    }

    @Transactional
    public void logForActor(String actorEmail, String action, String entityType, String entityId, String details) {
        String safeActor = (actorEmail != null && !actorEmail.isBlank()) ? actorEmail : "ANONYMOUS";
        String ip = resolveClientIp();

        log.info("[ACTIVITY] actor={} action={} entity={} id={} ip={} details={}",
                safeActor, action, entityType, entityId, ip, details);

        ActivityLog entry = ActivityLog.builder()
                .actorEmail(safeActor)
                .action(action)
                .entityType(entityType)
                .entityId(entityId)
                .details(details)
                .ipAddress(ip)
                .build();

        activityLogRepository.save(entry);
    }

    private String resolveCurrentUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated() || "anonymousUser".equals(auth.getPrincipal())) {
            return "ANONYMOUS";
        }
        return auth.getName();
    }

    private String resolveClientIp() {
        if (RequestContextHolder.getRequestAttributes() instanceof ServletRequestAttributes attrs) {
            HttpServletRequest request = attrs.getRequest();
            String forwarded = request.getHeader("X-Forwarded-For");
            return (forwarded != null && !forwarded.isBlank())
                    ? forwarded.split(",")[0].trim()
                    : request.getRemoteAddr();
        }
        return "SYSTEM";
    }
}