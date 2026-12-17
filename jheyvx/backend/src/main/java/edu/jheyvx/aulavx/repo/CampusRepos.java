package edu.jheyvx.aulavx.repo;
import edu.jheyvx.aulavx.entity.*;
import java.util.*;
import org.springframework.data.jpa.repository.JpaRepository;
public final class CampusRepos {
 private CampusRepos() {}
 public interface Notices extends JpaRepository<CampusNotice,Long> {
  List<CampusNotice> findTop100ByRecipientIgnoreCaseOrderByCreatedAtDesc(String recipient);
 }
 public interface Activities extends JpaRepository<CampusActivity,Long> {
  List<CampusActivity> findByCourseIdOrderById(Long courseId);
 }
 public interface Submissions extends JpaRepository<CampusSubmission,Long> {
  Optional<CampusSubmission> findByActivityIdAndStudentId(Long activityId,Long studentId);
  List<CampusSubmission> findByActivityId(Long activityId);
 }
 public interface Payments extends JpaRepository<PaymentAttempt,Long> {
  Optional<PaymentAttempt> findByPurchaseKey(String key);
  List<PaymentAttempt> findByStudentIdOrderByCreatedAtDesc(Long studentId);
 }
}