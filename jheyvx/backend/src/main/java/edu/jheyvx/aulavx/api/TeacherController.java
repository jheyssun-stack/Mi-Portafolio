package edu.jheyvx.aulavx.api;

import edu.jheyvx.aulavx.entity.AppUser;
import edu.jheyvx.aulavx.repo.Repositories.Users;
import jakarta.validation.Valid;
import java.util.List;
import java.util.Locale;
import java.util.NoSuchElementException;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/teachers")
@PreAuthorize("hasRole('ADMIN')")
class TeacherController {
    private final Users users;
    private final PasswordEncoder encoder;

    TeacherController(Users users, PasswordEncoder encoder) {
        this.users = users;
        this.encoder = encoder;
    }

    @GetMapping
    List<ApiModels.TeacherView> list() {
        return users.findAll().stream()
                .filter(user -> user.role == AppUser.Role.TEACHER)
                .map(TeacherController::view)
                .toList();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    ApiModels.TeacherView create(@Valid @RequestBody ApiModels.TeacherInput input) {
        String email = input.email().trim().toLowerCase(Locale.ROOT);
        if (users.findByEmailIgnoreCase(email).isPresent()) {
            throw new IllegalArgumentException("Ya existe una cuenta con ese correo.");
        }
        AppUser teacher = new AppUser();
        teacher.email = email;
        teacher.fullName = input.fullName().trim().replaceAll("\\s+", " ");
        teacher.passwordHash = encoder.encode(java.util.UUID.randomUUID().toString());
        teacher.role = AppUser.Role.TEACHER;
        teacher.active = true;
        return view(users.save(teacher));
    }

    @PutMapping("/{id}")
    ApiModels.TeacherView update(@PathVariable Long id, @Valid @RequestBody ApiModels.TeacherInput input) {
        AppUser teacher = users.findById(id)
                .filter(user -> user.role == AppUser.Role.TEACHER)
                .orElseThrow(() -> new NoSuchElementException("Docente no encontrado."));
        String email = input.email().trim().toLowerCase(Locale.ROOT);
        users.findByEmailIgnoreCase(email).filter(other -> !other.id.equals(id)).ifPresent(other -> {
            throw new IllegalArgumentException("Ese correo ya pertenece a otra cuenta.");
        });
        if (!teacher.email.equalsIgnoreCase(email)) {
            teacher.oauthProvider = null;
            teacher.oauthSubject = null;
        }
        teacher.email = email;
        teacher.fullName = input.fullName().trim().replaceAll("\\s+", " ");
        return view(users.save(teacher));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void deactivate(@PathVariable Long id) {
        AppUser teacher = users.findById(id)
                .filter(user -> user.role == AppUser.Role.TEACHER)
                .orElseThrow(() -> new NoSuchElementException("Docente no encontrado."));
        teacher.active = false;
        users.save(teacher);
    }

    private static ApiModels.TeacherView view(AppUser user) {
        return new ApiModels.TeacherView(user.id, user.fullName, user.email, user.active);
    }
}
