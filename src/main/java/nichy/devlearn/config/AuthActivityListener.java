package nichy.devlearn.config;

import lombok.RequiredArgsConstructor;
import nichy.devlearn.service.ActivityLogService;
import org.springframework.context.event.EventListener;
import org.springframework.security.authentication.event.AbstractAuthenticationFailureEvent;
import org.springframework.security.authentication.event.AuthenticationSuccessEvent;
import org.springframework.security.authentication.event.LogoutSuccessEvent;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class AuthActivityListener {

    private final ActivityLogService activityLogService;

    @EventListener
    public void onLoginSuccess(AuthenticationSuccessEvent event) {
        String email = event.getAuthentication().getName();
        activityLogService.logForActor(email, "LOGIN_SUCCESS", "AUTH", null, "User signed in");
    }

    @EventListener
    public void onLoginFailure(AbstractAuthenticationFailureEvent event) {
        String email = String.valueOf(event.getAuthentication().getPrincipal());
        activityLogService.logForActor(
                email,
                "LOGIN_FAILURE",
                "AUTH",
                null,
                "Failed login: " + event.getException().getMessage()
        );
    }

    @EventListener
    public void onLogoutSuccess(LogoutSuccessEvent event) {
        String email = event.getAuthentication().getName();
        activityLogService.logForActor(email, "LOGOUT_SUCCESS", "AUTH", null, "User signed out");
    }
}