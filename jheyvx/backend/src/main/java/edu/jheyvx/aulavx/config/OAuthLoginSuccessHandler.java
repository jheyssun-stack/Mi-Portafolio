package edu.jheyvx.aulavx.config;

import edu.jheyvx.aulavx.entity.AppUser;
import edu.jheyvx.aulavx.repo.Repositories.Users;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.time.Duration;
import java.util.Locale;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseCookie;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

@Component
public class OAuthLoginSuccessHandler implements AuthenticationSuccessHandler {
    private final Users users;
    private final StudentAccountService accounts;
    private final JwtService jwt;
    private final String frontendOrigin;
    private final long tokenMinutes;

    public OAuthLoginSuccessHandler(
            Users users,
            StudentAccountService accounts,
            JwtService jwt,
            @Value("${app.cors.allowed-origin}") String frontendOrigin,
            @Value("${app.jwt.expiration-minutes}") long tokenMinutes) {
        this.users = users;
        this.accounts = accounts;
        this.jwt = jwt;
        this.frontendOrigin = frontendOrigin.replaceAll("/+$", "");
        this.tokenMinutes = tokenMinutes;
    }

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response,
            Authentication authentication) throws IOException, ServletException {
        OAuth2AuthenticationToken token = (OAuth2AuthenticationToken) authentication;
        OAuth2User profile = token.getPrincipal();
        String provider = token.getAuthorizedClientRegistrationId();
        String suppliedEmail = profile.getAttribute("email");
        if (suppliedEmail == null || suppliedEmail.isBlank()) {
            fail(response);
            return;
        }
        final String email = suppliedEmail.trim().toLowerCase(Locale.ROOT);
        if (!email.matches("[^@\\s]+@[^@\\s]+\\.[^@\\s]+")) {
            fail(response);
            return;
        }
        if ("google".equals(provider) && !Boolean.TRUE.equals(profile.getAttribute("email_verified"))) {
            fail(response);
            return;
        }

        String subject = profile.getAttribute("sub");
        if (subject == null || subject.isBlank()) subject = profile.getAttribute("id");
        if (subject == null || subject.isBlank()) subject = profile.getName();
        if (subject == null || subject.isBlank()) {
            fail(response);
            return;
        }
        final String socialSubject = subject;

        AppUser user;
        try {
            var linkedAccount = users.findByOauthProviderAndOauthSubject(provider, socialSubject);
            if (linkedAccount.isPresent()) {
                user = linkedAccount.get();
                if (user.role != AppUser.Role.STUDENT || !user.active) {
                    fail(response);
                    return;
                }
            } else {
                if (users.findByEmailIgnoreCase(email).isPresent()) {
                    fail(response);
                    return;
                }
                String name = profile.getAttribute("name");
                String fullName = name == null || name.isBlank() ? email.substring(0, email.indexOf('@')) : name.trim();
                user = accounts.create(email, fullName, UUID.randomUUID().toString(),
                        "Por asignar", provider, socialSubject);
            }
        } catch (RuntimeException exception) {
            fail(response);
            return;
        }

        String jwtValue = jwt.create(user.email, user.role.name());
        ResponseCookie cookie = ResponseCookie.from("jheyvx_token", jwtValue)
                .httpOnly(true)
                .secure(request.isSecure())
                .sameSite("Strict")
                .path("/")
                .maxAge(Duration.ofMinutes(tokenMinutes))
                .build();
        response.addHeader("Set-Cookie", cookie.toString());
        response.sendRedirect(frontendOrigin + "/?oauth=success");
    }

    private void fail(HttpServletResponse response) throws IOException {
        response.sendRedirect(frontendOrigin + "/?oauth=failed");
    }
}
