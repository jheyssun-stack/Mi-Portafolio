package edu.jheyvx.aulavx.config;

import edu.jheyvx.aulavx.entity.AppUser;
import edu.jheyvx.aulavx.entity.Course;
import edu.jheyvx.aulavx.repo.Repositories.Courses;
import edu.jheyvx.aulavx.repo.Repositories.Users;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class SeedData {
    @Bean
    CommandLineRunner seed(Users users, Courses courses, PasswordEncoder encoder,
                          @Value("${app.admin.email}") String email,
                          @Value("${app.admin.password}") String password,
                          @Value("${app.jwt.secret}") String jwtSecret) {
        return args -> {
            if (email == null || email.isBlank() || email.toLowerCase().endsWith("@example.com")) {
                throw new IllegalStateException("Define ADMIN_EMAIL con el correo propietario de la plataforma.");
            }
            if (jwtSecret == null || jwtSecret.length() < 32 || jwtSecret.startsWith("replace-with")) {
                throw new IllegalStateException("Define en .env un JWT_SECRET aleatorio de al menos 32 caracteres.");
            }
            String ownerEmail = email.trim().toLowerCase(java.util.Locale.ROOT);
            boolean hasAdminPassword = password != null && password.length() >= 16
                    && !password.startsWith("CAMBIA_");
            String bootstrapPassword = hasAdminPassword ? password : java.util.UUID.randomUUID().toString();
            AppUser owner = users.findByEmailIgnoreCase(ownerEmail).orElseGet(() ->
                    saveUser(users, encoder, ownerEmail, "Jheyssun Breydi Vargas Taipe", bootstrapPassword));
            owner.fullName = "Jheyssun Breydi Vargas Taipe";
            owner.role = AppUser.Role.ADMIN;
            owner.active = true;
            if (hasAdminPassword) owner.passwordHash = encoder.encode(password);
            if (owner.passwordHash == null || owner.passwordHash.isBlank()) {
                owner.passwordHash = encoder.encode(bootstrapPassword);
            }
            users.save(owner);
            for (AppUser account : users.findAll()) {
                if (account.role == AppUser.Role.ADMIN && !account.id.equals(owner.id)) {
                    account.active = false;
                    users.save(account);
                }
            }
            if (courses.count() == 0) {
                courses.save(course("SIS101", "Fundamentos de programación", "Algoritmos, lógica y primeros programas con Java.", 4));
                courses.save(course("SIS204", "Base de datos I", "Diseño relacional, consultas SQL y buenas prácticas.", 4));
                courses.save(course("SIS221", "Desarrollo de aplicaciones", "Interfaces React y servicios REST conectados.", 3));
            }
        };
    }

    private static AppUser saveUser(Users users, PasswordEncoder encoder, String email,
                                    String fullName, String password) {
        AppUser user = new AppUser();
        user.email = email.trim().toLowerCase();
        user.fullName = fullName;
        user.passwordHash = encoder.encode(password);
        user.role = AppUser.Role.ADMIN;
        return users.save(user);
    }

    private static Course course(String code, String name, String description, int credits) {
        Course course = new Course();
        course.code = code;
        course.name = name;
        course.description = description;
        course.credits = credits;
        course.free = true;
        course.price = java.math.BigDecimal.ZERO;
        return course;
    }
}
