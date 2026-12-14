package edu.jheyvx.aulavx.config;

import java.util.ArrayList;
import java.util.List;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Condition;
import org.springframework.context.annotation.ConditionContext;
import org.springframework.context.annotation.Conditional;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.type.AnnotatedTypeMetadata;
import org.springframework.core.env.Environment;
import org.springframework.security.oauth2.client.registration.ClientRegistration;
import org.springframework.security.oauth2.client.registration.ClientRegistrations;
import org.springframework.security.oauth2.client.registration.ClientRegistrationRepository;
import org.springframework.security.oauth2.client.registration.InMemoryClientRegistrationRepository;
import org.springframework.security.oauth2.core.AuthorizationGrantType;
import org.springframework.security.oauth2.core.ClientAuthenticationMethod;

@Configuration
public class OAuthClientsConfiguration {
    @Bean
    @Conditional(OAuthCredentialsAvailable.class)
    ClientRegistrationRepository clientRegistrationRepository(Environment environment) {
        List<ClientRegistration> registrations = new ArrayList<>();
        addGoogle(environment, registrations);
        addFacebook(environment, registrations);
        return new InMemoryClientRegistrationRepository(registrations);
    }

    private static void addGoogle(Environment env, List<ClientRegistration> registrations) {
        String id = value(env, "GOOGLE_CLIENT_ID");
        String secret = value(env, "GOOGLE_CLIENT_SECRET");
        if (id.isEmpty() || secret.isEmpty()) return;
        registrations.add(ClientRegistrations.fromIssuerLocation("https://accounts.google.com")
                .registrationId("google")
                .redirectUri("{baseUrl}/login/oauth2/code/{registrationId}")
                .userNameAttributeName("sub")
                .clientId(id)
                .clientSecret(secret)
                .scope("openid", "profile", "email")
                .clientName("Google")
                .build());
    }

    private static void addFacebook(Environment env, List<ClientRegistration> registrations) {
        String id = value(env, "FACEBOOK_CLIENT_ID");
        String secret = value(env, "FACEBOOK_CLIENT_SECRET");
        if (id.isEmpty() || secret.isEmpty()) return;
        String version = value(env, "META_GRAPH_VERSION");
        if (version.isEmpty()) version = "v27.0";
        registrations.add(ClientRegistration.withRegistrationId("facebook")
                .clientId(id)
                .clientSecret(secret)
                .clientAuthenticationMethod(ClientAuthenticationMethod.CLIENT_SECRET_BASIC)
                .authorizationGrantType(AuthorizationGrantType.AUTHORIZATION_CODE)
                .redirectUri("{baseUrl}/login/oauth2/code/{registrationId}")
                .scope("public_profile", "email")
                .authorizationUri("https://www.facebook.com/" + version + "/dialog/oauth")
                .tokenUri("https://graph.facebook.com/" + version + "/oauth/access_token")
                .userInfoUri("https://graph.facebook.com/" + version + "/me?fields=id,name,email")
                .userNameAttributeName("id")
                .clientName("Facebook")
                .build());
    }

    private static String value(Environment env, String key) {
        return env.getProperty(key, "").trim();
    }

    public static class OAuthCredentialsAvailable implements Condition {
        @Override
        public boolean matches(ConditionContext context, AnnotatedTypeMetadata metadata) {
            Environment env = context.getEnvironment();
            return configuredPair(env, "GOOGLE_CLIENT_ID", "GOOGLE_CLIENT_SECRET")
                    || configuredPair(env, "FACEBOOK_CLIENT_ID", "FACEBOOK_CLIENT_SECRET");
        }

        private boolean configuredPair(Environment env, String id, String secret) {
            return !value(env, id).isEmpty() && !value(env, secret).isEmpty();
        }
    }
}
