package edu.jheyvx.aulavx.config;

import edu.jheyvx.aulavx.entity.*;
import edu.jheyvx.aulavx.repo.Repositories.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;
import java.math.BigDecimal;

@Configuration
public class SeedData {
    @Bean
    CommandLineRunner seed(Users users, Students students, Courses courses,
                          Enrollments enrollments, Grades grades, PasswordEncoder encoder,
                          @Value("${app.admin.email}") String email,
                          @Value("${app.admin.password}") String password) {
        return args -> {
            if (users.count() == 0) {
                saveUser(users, encoder, email, "Administrador AulaVX", password, AppUser.Role.ADMIN);
                saveUser(users, encoder, "docente@jheyvx.edu", "Docente AulaVX", "DocenteDemo2026!", AppUser.Role.TEACHER);
                saveUser(users, encoder, "estudiante@jheyvx.edu", "Estudiante AulaVX", "EstudianteDemo2026!", AppUser.Role.STUDENT);
            }
            if (students.count() == 0) {
                students.save(student("2026001", "Luis", "Quispe", "luis.quispe@jheyvx.edu", "Ingeniería de Sistemas"));
                students.save(student("2026002", "Camila", "Rojas", "camila.rojas@jheyvx.edu", "Ingeniería de Sistemas"));
                students.save(student("2026003", "Mateo", "Huamán", "mateo.huaman@jheyvx.edu", "Administración"));
            }
            if (courses.count() == 0) {
                courses.save(course("SIS101", "Fundamentos de programación", "Algoritmos y Java", 4));
                courses.save(course("SIS204", "Base de datos I", "Modelo relacional y SQL", 4));
                courses.save(course("SIS221", "Desarrollo de aplicaciones", "React y servicios REST", 3));
            }
            if (enrollments.count() == 0 && students.count() > 0 && courses.count() > 0) {
                Enrollment enrollment = new Enrollment();
                enrollment.student = students.findAll().get(0);
                enrollment.course = courses.findAll().get(0);
                enrollment.term = "2026-1";
                enrollment = enrollments.save(enrollment);
                Grade grade = new Grade();
                grade.enrollment = enrollment;
                grade.title = "Práctica 1";
                grade.score = new BigDecimal("17.50");
                grade.maxScore = new BigDecimal("20.00");
                grades.save(grade);
            }
        };
    }

    private static void saveUser(Users users, PasswordEncoder encoder, String email,
                                 String fullName, String password, AppUser.Role role) {
        AppUser user = new AppUser();
        user.email = email.trim().toLowerCase();
        user.fullName = fullName;
        user.passwordHash = encoder.encode(password);
        user.role = role;
        users.save(user);
    }

    private static Student student(String code, String first, String last, String email, String program) {
        Student student = new Student();
        student.code = code;
        student.firstName = first;
        student.lastName = last;
        student.email = email;
        student.program = program;
        return student;
    }

    private static Course course(String code, String name, String description, int credits) {
        Course course = new Course();
        course.code = code;
        course.name = name;
        course.description = description;
        course.credits = credits;
        return course;
    }
}
