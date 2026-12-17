package edu.jheyvx.aulavx.config;

import edu.jheyvx.aulavx.entity.AppUser;
import edu.jheyvx.aulavx.entity.Student;
import edu.jheyvx.aulavx.repo.Repositories.Students;
import edu.jheyvx.aulavx.repo.Repositories.Users;
import java.util.Locale;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class StudentAccountService {
    @org.springframework.beans.factory.annotation.Value("${app.admin.email:}") private String ownerEmail;
    private final Users users;
    private final Students students;
    private final PasswordEncoder encoder;

    public StudentAccountService(Users users, Students students, PasswordEncoder encoder) {
        this.users = users;
        this.students = students;
        this.encoder = encoder;
    }

    @Transactional
    public AppUser create(String email, String fullName, String password, String program,
            String oauthProvider, String oauthSubject) {
        String normalizedEmail = email.trim().toLowerCase(Locale.ROOT);
        if (normalizedEmail.equalsIgnoreCase(ownerEmail == null ? "" : ownerEmail.trim())) { throw new IllegalArgumentException("Este correo está reservado para la cuenta propietaria."); }
        if (users.findByEmailIgnoreCase(normalizedEmail).isPresent()
                || students.existsByEmailIgnoreCase(normalizedEmail)) {
            throw new IllegalArgumentException("Ya existe una cuenta con ese correo.");
        }

        String name = fullName.trim().replaceAll("\\s+", " ");
        String[] parts = name.split(" ", 2);
        AppUser account = new AppUser();
        account.email = normalizedEmail;
        account.fullName = name;
        account.passwordHash = encoder.encode(password);
        account.role = AppUser.Role.STUDENT;
        account.oauthProvider = oauthProvider;
        account.oauthSubject = oauthSubject;
        account.active = true;
        account = users.saveAndFlush(account);

        Student student = new Student();
        student.code = "JV" + String.format(Locale.ROOT, "%08d", account.id);
        student.firstName = truncate(parts[0], 80);
        student.lastName = truncate(parts.length > 1 ? parts[1] : "Por asignar", 100);
        student.email = normalizedEmail;
        student.program = truncate(program == null || program.isBlank() ? "Por asignar" : program.trim(), 120);
        student.active = true;
        students.save(student);
        return account;
    }

    private String truncate(String value, int max) {
        return value.length() <= max ? value : value.substring(0, max);
    }
}
