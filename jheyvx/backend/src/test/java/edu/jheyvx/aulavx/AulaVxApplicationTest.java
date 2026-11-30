package edu.jheyvx.aulavx;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import edu.jheyvx.aulavx.repo.Repositories.Users;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@ActiveProfiles("test")
class AulaVxApplicationTest {
    @Autowired Users users;
    @Test void startsAndSeedsDemoAccounts() {
        assertThat(users.findByEmailIgnoreCase("admin@jheyvx.edu")).isPresent();
    }
}
