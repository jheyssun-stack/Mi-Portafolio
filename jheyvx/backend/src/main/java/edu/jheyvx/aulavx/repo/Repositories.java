package edu.jheyvx.aulavx.repo;
import edu.jheyvx.aulavx.entity.*;import org.springframework.data.jpa.repository.JpaRepository;import java.util.Optional;
public final class Repositories{private Repositories(){}
public interface Lessons extends JpaRepository<Lesson,Long> {
    java.util.List<Lesson> findByCourseIdOrderById(Long id);
}
public interface Completions extends JpaRepository<Completion,Long> {
    boolean existsByStudentIdAndLessonId(Long studentId, Long lessonId);
}
public interface Users extends JpaRepository<AppUser,Long>{Optional<AppUser> findByEmailIgnoreCase(String email);Optional<AppUser> findByOauthProviderAndOauthSubject(String provider,String subject);}public interface Students extends JpaRepository<Student,Long>{boolean existsByCodeIgnoreCase(String code);boolean existsByEmailIgnoreCase(String email);Optional<Student> findByEmailIgnoreCase(String email);}public interface Courses extends JpaRepository<Course,Long>{boolean existsByCodeIgnoreCase(String code);}public interface Enrollments extends JpaRepository<Enrollment,Long>{boolean existsByStudentIdAndCourseIdAndTerm(Long studentId,Long courseId,String term);@org.springframework.data.jpa.repository.Query("select e from Enrollment e where e.student.id = :studentId order by e.createdAt desc") java.util.List<Enrollment> findForStudent(@org.springframework.data.repository.query.Param("studentId") Long studentId);}public interface Grades extends JpaRepository<Grade,Long>{}public interface PaymentSettingsRepository extends JpaRepository<PaymentSettings,Long>{}}
