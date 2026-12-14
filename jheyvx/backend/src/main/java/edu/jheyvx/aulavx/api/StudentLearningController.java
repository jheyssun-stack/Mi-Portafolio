package edu.jheyvx.aulavx.api;

import edu.jheyvx.aulavx.entity.AppUser;
import edu.jheyvx.aulavx.entity.Course;
import edu.jheyvx.aulavx.entity.Enrollment;
import edu.jheyvx.aulavx.entity.Student;
import edu.jheyvx.aulavx.repo.Repositories.Courses;
import edu.jheyvx.aulavx.repo.Repositories.Enrollments;
import edu.jheyvx.aulavx.repo.Repositories.Students;
import edu.jheyvx.aulavx.repo.Repositories.Users;
import java.util.List;
import java.util.NoSuchElementException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
class StudentLearningController {
    private final Users users;
    private final Students students;
    private final Courses courses;
    private final Enrollments enrollments;
    private final String term;

    StudentLearningController(Users users, Students students, Courses courses,
            Enrollments enrollments, @Value("${app.academic.term:2026-2}") String term) {
        this.users = users;
        this.students = students;
        this.courses = courses;
        this.enrollments = enrollments;
        this.term = term;
    }

    @GetMapping("/my/enrollments")
    @PreAuthorize("hasRole('STUDENT')")
    @Transactional(readOnly = true)
    List<ApiModels.EnrollmentView> myEnrollments(Authentication auth) {
        Student student = studentFor(auth);
        return enrollments.findForStudent(student.id).stream().map(this::view).toList();
    }

    @PostMapping("/courses/{courseId}/enroll")
    @PreAuthorize("hasRole('STUDENT')")
    @ResponseStatus(HttpStatus.CREATED)
    @Transactional
    ApiModels.EnrollmentView requestCourseAccess(@PathVariable Long courseId, Authentication auth) {
        Student student = studentFor(auth);
        Course course = courses.findById(courseId)
                .filter(item -> item.active)
                .orElseThrow(() -> new NoSuchElementException("El curso no está disponible."));
        if (enrollments.existsByStudentIdAndCourseIdAndTerm(student.id, course.id, term))
            throw new IllegalArgumentException("Ya existe una inscripción o solicitud para este curso.");
        Enrollment enrollment = new Enrollment();
        enrollment.student = student;
        enrollment.course = course;
        enrollment.term = term;
        enrollment.status = course.free ? "ACTIVE" : "PENDING";
        return view(enrollments.save(enrollment));
    }

    private Student studentFor(Authentication auth) {
        AppUser user = users.findByEmailIgnoreCase(auth.getName())
                .orElseThrow(() -> new NoSuchElementException("Cuenta no encontrada."));
        return students.findByEmailIgnoreCase(user.email).filter(item -> item.active)
                .orElseThrow(() -> new NoSuchElementException("No se encontró el perfil de estudiante."));
    }

    private ApiModels.EnrollmentView view(Enrollment e) {
        return new ApiModels.EnrollmentView(e.id, e.student.id,
                e.student.firstName + " " + e.student.lastName, e.student.code,
                e.course.id, e.course.name, e.course.code, e.term, e.status, e.createdAt);
    }
}
