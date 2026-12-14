package edu.jheyvx.aulavx.api;

import edu.jheyvx.aulavx.entity.AppUser;
import edu.jheyvx.aulavx.entity.Student;
import edu.jheyvx.aulavx.repo.Repositories.Students;
import edu.jheyvx.aulavx.repo.Repositories.Users;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.NoSuchElementException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/accounts")
@PreAuthorize("hasRole('ADMIN')")
@Transactional
class AccountRoleController {
    private final Users users;
    private final Students students;
    private final PasswordEncoder encoder;
    private final String ownerEmail;

    AccountRoleController(Users users, Students students, PasswordEncoder encoder,
            @Value("${app.admin.email}") String ownerEmail) {
        this.users = users;
        this.students = students;
        this.encoder = encoder;
        this.ownerEmail = ownerEmail.trim().toLowerCase(Locale.ROOT);
    }

    record AccountView(Long id, String fullName, String email, String role, boolean active, boolean owner) {}
    record RoleInput(@NotBlank @Pattern(regexp = "ADMIN|TEACHER|STUDENT") String role,
            @Size(max = 100) String password) {}

    @GetMapping
    List<AccountView> list() {
        return users.findAll().stream()
                .sorted(Comparator.comparing(user -> user.fullName.toLowerCase(Locale.ROOT)))
                .map(this::view)
                .toList();
    }

    @PutMapping("/{id}/role")
    @ResponseStatus(HttpStatus.OK)
    AccountView changeRole(@PathVariable Long id, @Valid @RequestBody RoleInput input, Authentication auth) {
        AppUser user = users.findById(id).orElseThrow(() -> new NoSuchElementException("Cuenta no encontrada."));
        AppUser.Role nextRole = AppUser.Role.valueOf(input.role());
        boolean isOwner = user.email.equalsIgnoreCase(ownerEmail);
        if (isOwner && nextRole != AppUser.Role.ADMIN) {
            throw new IllegalArgumentException("La cuenta propietaria se mantiene como administradora para proteger el acceso principal.");
        }
        if (user.email.equalsIgnoreCase(auth.getName()) && nextRole != AppUser.Role.ADMIN) {
            throw new IllegalArgumentException("No puedes quitarte tu propio acceso de administración mientras tienes la sesión abierta.");
        }

        String newPassword = input.password() == null ? "" : input.password();
        if (nextRole == AppUser.Role.ADMIN && !newPassword.isBlank() && newPassword.length() < 16) {
            throw new IllegalArgumentException("La nueva contraseña de administración debe tener al menos 16 caracteres.");
        }
        if (nextRole == AppUser.Role.ADMIN && user.role != AppUser.Role.ADMIN && newPassword.length() < 16) {
            throw new IllegalArgumentException("Define una contraseña nueva de al menos 16 caracteres para habilitar esta cuenta administrativa.");
        }
        if (nextRole == AppUser.Role.TEACHER && user.role != AppUser.Role.TEACHER && newPassword.length() < 16) {
            throw new IllegalArgumentException("Define una contraseña nueva de al menos 16 caracteres para habilitar esta cuenta docente.");
        }

        user.role = nextRole;
        if (!newPassword.isBlank()) user.passwordHash = encoder.encode(newPassword);
        if (nextRole == AppUser.Role.STUDENT) activateStudentProfile(user);
        else students.findByEmailIgnoreCase(user.email).ifPresent(profile -> {
            profile.active = false;
            students.save(profile);
        });
        return view(users.save(user));
    }

    private void activateStudentProfile(AppUser user) {
        Student profile = students.findByEmailIgnoreCase(user.email).orElseGet(() -> {
            Student created = new Student();
            created.email = user.email;
            created.program = "Por asignar";
            String[] name = user.fullName.trim().replaceAll("\\s+", " ").split(" ", 2);
            created.firstName = truncate(name[0], 80);
            created.lastName = truncate(name.length > 1 ? name[1] : "Por asignar", 100);
            String code = "JV" + String.format(Locale.ROOT, "%08d", user.id);
            int suffix = 1;
            while (students.existsByCodeIgnoreCase(code)) code = "JV" + String.format(Locale.ROOT, "%08d", user.id) + "-" + suffix++;
            created.code = code;
            return created;
        });
        profile.active = true;
        students.save(profile);
    }

    private String truncate(String value, int max) {
        return value.length() <= max ? value : value.substring(0, max);
    }

    private AccountView view(AppUser user) {
        return new AccountView(user.id, user.fullName, user.email, user.role.name(), user.active,
                user.email.equalsIgnoreCase(ownerEmail));
    }
}
