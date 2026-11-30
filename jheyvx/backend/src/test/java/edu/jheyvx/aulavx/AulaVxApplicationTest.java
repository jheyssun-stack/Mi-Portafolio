package edu.jheyvx.aulavx;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import edu.jheyvx.aulavx.repo.Repositories.Users;
import edu.jheyvx.aulavx.repo.Repositories.Students;
import edu.jheyvx.aulavx.config.StudentAccountService;
import edu.jheyvx.aulavx.entity.AppUser;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@ActiveProfiles("test")
class AulaVxApplicationTest {
    @Autowired Users users;
    @Autowired Students students;
    @Autowired StudentAccountService studentAccounts;
    @Test void startsAndSeedsDemoAccounts() {
        assertThat(users.findByEmailIgnoreCase("admin@jheyvx.edu")).isPresent();
    }

    @Test void createsStudentProfileAndKeepsOAuthIdentityForSignIn() {
        String email = "student-" + UUID.randomUUID() + "@example.test";
        AppUser account = studentAccounts.create(email, "Estudiante de Prueba", "random-password",
                "Ingeniería de Sistemas", "google", "google-subject-" + UUID.randomUUID());

        assertThat(account.role).isEqualTo(AppUser.Role.STUDENT);
        assertThat(users.findByOauthProviderAndOauthSubject("google", account.oauthSubject)).isPresent();
        assertThat(students.existsByEmailIgnoreCase(email)).isTrue();
    }

    @Test void rejectsDuplicateStudentEmail() {
        String email = "duplicate-" + UUID.randomUUID() + "@example.test";
        studentAccounts.create(email, "Primer Estudiante", "random-password", "Por asignar", null, null);

        org.assertj.core.api.Assertions.assertThatThrownBy(() -> studentAccounts.create(email,
                "Segundo Estudiante", "another-random-password", "Por asignar", null, null))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
