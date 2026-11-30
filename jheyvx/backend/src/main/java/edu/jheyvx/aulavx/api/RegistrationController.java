package edu.jheyvx.aulavx.api;

import edu.jheyvx.aulavx.config.StudentAccountService;
import edu.jheyvx.aulavx.entity.AppUser;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
class RegistrationController {
    private final StudentAccountService accounts;

    RegistrationController(StudentAccountService accounts) {
        this.accounts = accounts;
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    ApiModels.UserView register(@Valid @RequestBody ApiModels.Register input) {
        AppUser user = accounts.create(input.email(), input.fullName(), input.password(),
                input.program(), null, null);
        return new ApiModels.UserView(user.email, user.fullName, user.role.name());
    }
}
