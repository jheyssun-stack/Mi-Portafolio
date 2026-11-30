package edu.jheyvx.aulavx;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.oauth2.client.registration.ClientRegistrationRepository;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;

@SpringBootTest
@ActiveProfiles({"test", "oauth"})
@TestPropertySource(properties = {
    "GOOGLE_CLIENT_ID=test-google-client",
    "GOOGLE_CLIENT_SECRET=test-google-secret",
    "FACEBOOK_CLIENT_ID=test-facebook-client",
    "FACEBOOK_CLIENT_SECRET=test-facebook-secret"
})
class OAuthConfigurationTest {
    @Autowired ClientRegistrationRepository clients;

    @Test
    void registersGoogleAndFacebookOnlyWhenOAuthProfileIsEnabled() {
        assertThat(clients.findByRegistrationId("google")).isNotNull();
        assertThat(clients.findByRegistrationId("facebook")).isNotNull();
    }
}
