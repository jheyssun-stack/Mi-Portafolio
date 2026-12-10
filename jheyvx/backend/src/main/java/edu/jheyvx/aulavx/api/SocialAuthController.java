package edu.jheyvx.aulavx.api;

import java.time.Duration;
import java.util.List;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.security.oauth2.client.registration.ClientRegistrationRepository;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
class SocialAuthController {
    private final ObjectProvider<ClientRegistrationRepository> oauthClients;
    private final String frontendOrigin;
    private final long tokenMinutes;

    SocialAuthController(ObjectProvider<ClientRegistrationRepository> oauthClients,
            @Value("${app.cors.allowed-origin}") String frontendOrigin,
            @Value("${app.jwt.expiration-minutes}") long tokenMinutes) {
        this.oauthClients = oauthClients;
        this.frontendOrigin = frontendOrigin.replaceAll("/+$", "");
        this.tokenMinutes = tokenMinutes;
    }

    @GetMapping("/providers")
    List<String> providers() {
        ClientRegistrationRepository repository = oauthClients.getIfAvailable();
        if (repository == null) {
            return List.of();
        }
        return List.of("google", "facebook").stream()
                .filter(id -> repository.findByRegistrationId(id) != null)
                .toList();
    }

    @PostMapping("/logout")
    ResponseEntity<Void> logout(jakarta.servlet.http.HttpServletRequest request) {
        ResponseCookie expired = ResponseCookie.from("jheyvx_token", "")
                .httpOnly(true)
                .secure(request.isSecure())
                .sameSite(request.isSecure() ? "None" : "Lax")
                .path("/")
                .maxAge(Duration.ZERO)
                .build();
        return ResponseEntity.noContent().header("Set-Cookie", expired.toString()).build();
    }
}
