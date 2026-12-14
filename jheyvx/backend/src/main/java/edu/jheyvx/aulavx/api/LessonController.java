package edu.jheyvx.aulavx.api;

import edu.jheyvx.aulavx.entity.*;
import edu.jheyvx.aulavx.repo.Repositories.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.util.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
@Transactional
class LessonController {
    private final Lessons lessons;
    private final Completions progress;
    private final Courses courses;
    private final Students students;
    private final Enrollments enrollments;

    LessonController(Lessons lessons, Completions progress, Courses courses, Students students, Enrollments enrollments) {
        this.lessons=lessons;
        this.progress=progress;
        this.courses=courses;
        this.students=students;
        this.enrollments=enrollments;
    }
    record Summary(String code, String name, String description, boolean free, java.math.BigDecimal price, List<String> topics) {}
    record Chapter(Long id, String title, String content, boolean done) {}
    record Input(@NotBlank @Size(max=140) String title, @NotBlank @Size(max=6000) String content) {}

    @GetMapping("/catalog")
    List<Summary> catalog() {
        return courses.findAll().stream().filter(c->c.active)
            .map(c->new Summary(c.code,c.name,c.description,c.free,c.price,
                lessons.findByCourseIdOrderById(c.id).stream().map(l->l.title).toList())).toList();
    }

    private Student requireAccess(Authentication auth, Long courseId) {
        Student student = students.findByEmailIgnoreCase(auth.getName()).filter(s -> s.active)
            .orElseThrow(()->new NoSuchElementException("No hay un perfil activo."));
        boolean allowed = enrollments.findForStudent(student.id).stream()
            .anyMatch(e -> courseId.equals(e.course.id) && e.course.active &&
                Set.of("ACTIVE","COMPLETED").contains(e.status));
        if(!allowed) throw new NoSuchElementException("El curso requiere una matrícula aprobada.");
        return student;
    }

    @GetMapping("/courses/{id}/lessons")
    @PreAuthorize("hasRole('STUDENT')")
    List<Chapter> chapters(@PathVariable Long id, Authentication auth) {
        Student student=requireAccess(auth,id);
        return lessons.findByCourseIdOrderById(id).stream()
            .map(l->new Chapter(l.id,l.title,l.content,progress.existsByStudentIdAndLessonId(student.id,l.id))).toList();
    }

    @PostMapping("/lessons/{id}/complete")
    @PreAuthorize("hasRole('STUDENT')")
    void complete(@PathVariable Long id, Authentication auth) {
        Lesson l=lessons.findById(id).orElseThrow();
        Student student=requireAccess(auth,l.courseId);
        if(progress.existsByStudentIdAndLessonId(student.id,id)) return;
        Completion entry=new Completion();
        entry.studentId=student.id;
        entry.lessonId=id;
        progress.save(entry);
    }

    @PostMapping("/courses/{id}/lessons")
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER')")
    Lesson add(@PathVariable Long id, @Valid @RequestBody Input input) {
        courses.findById(id).orElseThrow();
        Lesson lesson=new Lesson();
        lesson.courseId=id;
        lesson.title=input.title().trim();
        lesson.content=input.content().trim();
        return lessons.save(lesson);
    }
}
