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
    private final String frontendReturnUrl;
    private final long tokenMinutes;
    private final String adminEmail;

    public OAuthLoginSuccessHandler(
            Users users,
            StudentAccountService accounts,
            JwtService jwt,
            @Value("${app.frontend-return-url:${app.cors.allowed-origin}/}") String frontendReturnUrl,
            @Value("${app.jwt.expiration-minutes}") long tokenMinutes,
            @Value("${app.admin.email:}") String adminEmail) {
        this.users = users;
        this.accounts = accounts;
        this.jwt = jwt;
        this.frontendReturnUrl = frontendReturnUrl.replaceAll("/+$", "");
        this.tokenMinutes = tokenMinutes;
        this.adminEmail = adminEmail.trim().toLowerCase(Locale.ROOT);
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
        boolean verifiedGoogle = "google".equals(provider)
                && Boolean.TRUE.equals(profile.getAttribute("email_verified"));
        if ("google".equals(provider) && !verifiedGoogle) {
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
                boolean ownerLogin = verifiedGoogle && email.equals(adminEmail)
                        && user.role == AppUser.Role.ADMIN;
                if (!user.active || !email.equals(user.email)
                        || (user.role != AppUser.Role.STUDENT && !ownerLogin)) {
                    fail(response);
                    return;
                }
            } else {
                var existingAccount = users.findByEmailIgnoreCase(email);
                if (existingAccount.isPresent()) {
                    user = existingAccount.get();
                    boolean ownerLogin = verifiedGoogle && email.equals(adminEmail)
                            && user.role == AppUser.Role.ADMIN;
                    boolean verifiedStudentLink = verifiedGoogle && user.role == AppUser.Role.STUDENT;
                    if (!user.active || (!ownerLogin && !verifiedStudentLink)
                            || (user.oauthProvider != null && !user.oauthProvider.isBlank())) {
                        fail(response);
                        return;
                    }
                    user.oauthProvider = provider;
                    user.oauthSubject = socialSubject;
                    user = users.save(user);
                } else {
                    // The owner account is provisioned by the server, never by public signup.
                    if (email.equals(adminEmail)) {
                        fail(response);
                        return;
                    }
                    String name = profile.getAttribute("name");
                    String fullName = name == null || name.isBlank()
                            ? email.substring(0, email.indexOf('@')) : name.trim();
                    user = accounts.create(email, fullName, UUID.randomUUID().toString(),
                            "Por asignar", provider, socialSubject);
                }
            }
        } catch (RuntimeException exception) {
            fail(response);
            return;
        }

        String jwtValue = jwt.create(user.email, user.role.name());
        ResponseCookie cookie = ResponseCookie.from("jheyvx_token", jwtValue)
                .httpOnly(true)
                .secure(request.isSecure())
                .sameSite(request.isSecure() ? "None" : "Lax")
                .path("/")
                .maxAge(Duration.ofMinutes(tokenMinutes))
                .build();
        response.addHeader("Set-Cookie", cookie.toString());
        response.sendRedirect(frontendReturnUrl + "?oauth=success");
    }

    private void fail(HttpServletResponse response) throws IOException {
        response.sendRedirect(frontendReturnUrl + "?oauth=failed");
    }
}
