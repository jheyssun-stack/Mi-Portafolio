package edu.jheyvx.aulavx.api;

import edu.jheyvx.aulavx.entity.AppUser;
import edu.jheyvx.aulavx.repo.Repositories.Users;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
class RegistrationController {
    private final Users users;
    private final PasswordEncoder encoder;
    RegistrationController(Users users, PasswordEncoder encoder) { this.users = users; this.encoder = encoder; }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    ApiModels.UserView register(@Valid @RequestBody ApiModels.Register in) {
        String email = in.email().trim().toLowerCase();
        if (users.findByEmailIgnoreCase(email).isPresent()) throw new IllegalArgumentException("Ya existe una cuenta con ese correo.");
        AppUser user = new AppUser();
        user.email = email;
        user.fullName = in.fullName().trim();
        user.passwordHash = encoder.encode(in.password());
        user.role = AppUser.Role.STUDENT;
        users.save(user);
        return new ApiModels.UserView(user.email, user.fullName, user.role.name());
    }
}
