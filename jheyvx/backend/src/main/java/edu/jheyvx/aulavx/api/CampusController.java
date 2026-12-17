package edu.jheyvx.aulavx.api;
import edu.jheyvx.aulavx.entity.*;
import edu.jheyvx.aulavx.repo.Repositories.*;
import edu.jheyvx.aulavx.repo.CampusRepos.*;
import edu.jheyvx.aulavx.service.NoticeService;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.Instant;
import java.util.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

@RestController @RequestMapping("/api/campus")
class CampusController {
 private final Notices notices; private final Activities activities; private final Submissions submissions;
 private final Courses courses; private final Students students; private final Enrollments enrollments;
 private final NoticeService send; private final ObjectMapper json;
 record Question(String prompt,List<String> options,Integer correctIndex) {}
 record ActivityInput(String type,String title,String description,String meetingUrl,Instant dueAt,List<Question> questions,boolean published) {}
 record ActivityView(Long id,Long courseId,String type,String title,String description,String meetingUrl,Instant dueAt,List<Question> questions,boolean published,boolean submitted,Integer score,Integer total,String feedback) {}
 record Answer(List<Integer> choices,String text) {}
 record Review(Integer score,String feedback) {}
 record NoticeInput(String audience,String title,String message,String link) {}
 @GetMapping("/notifications") List<CampusNotice> inbox(Authentication a){return notices.findTop100ByRecipientIgnoreCaseOrderByCreatedAtDesc(a.getName());}
 @PutMapping("/notifications/{id}/read") @Transactional CampusNotice read(@PathVariable Long id,Authentication a){
  CampusNotice n=notices.findById(id).orElseThrow();
  if(!n.recipient.equalsIgnoreCase(a.getName())) throw new NoSuchElementException();
  if(n.readAt==null)n.readAt=Instant.now();return notices.save(n);
 }
 @PostMapping("/notifications") @PreAuthorize("hasAnyRole('ADMIN','TEACHER')") @Transactional
 Map<String,Object> announce(@RequestBody NoticeInput in,Authentication auth){
  if(!Set.of("STUDENT","TEACHER","ADMIN").contains(in.audience())) throw new IllegalArgumentException("Audiencia inválida.");
  boolean admin=auth.getAuthorities().stream().anyMatch(x->x.getAuthority().equals("ROLE_ADMIN"));
  if(!admin && !in.audience().equals("STUDENT"))throw new IllegalArgumentException("El docente solo puede avisar a estudiantes.");
  validateText(in.title(),140);validateText(in.message(),1200);validateLink(in.link());
  // The recipient list is derived from server-side accounts, never supplied by the browser.
  int count=0;
  for(AppUser u:users.findAll())if(u.active && u.role.name().equals(in.audience())){
   send.send(u.email,"ANNOUNCEMENT",in.title().trim(),in.message().trim(),in.link());count++;
  }
  return Map.of("sent",count);
 }
 private final edu.jheyvx.aulavx.repo.Repositories.Users users;
 @org.springframework.beans.factory.annotation.Autowired
 CampusController(Notices n,Activities a,Submissions s,Courses c,Students st,Enrollments e,NoticeService send,ObjectMapper json,edu.jheyvx.aulavx.repo.Repositories.Users users){
  notices=n;activities=a;submissions=s;courses=c;students=st;enrollments=e;this.send=send;this.json=json;this.users=users;
 }
 private boolean staff(Authentication a){return a.getAuthorities().stream().anyMatch(x->Set.of("ROLE_ADMIN","ROLE_TEACHER").contains(x.getAuthority()));}
 private Student student(Authentication a){return students.findByEmailIgnoreCase(a.getName()).filter(s->s.active).orElseThrow();}
 private boolean enrolled(Long sid,Long cid){return enrollments.findForStudent(sid).stream().anyMatch(e->e.course.id.equals(cid)&&Set.of("ACTIVE","COMPLETED").contains(e.status));}
 @GetMapping("/courses/{id}/activities") @Transactional(readOnly=true)
 List<ActivityView> list(@PathVariable Long id,Authentication auth){
  courses.findById(id).orElseThrow();
  Long sid=staff(auth)?null:student(auth).id;
  if(sid!=null&&!enrolled(sid,id))throw new NoSuchElementException("Curso sin acceso.");
  return activities.findByCourseIdOrderById(id).stream().filter(a->sid==null||a.published).map(a->view(a,sid,sid==null)).toList();
 }
 @PostMapping("/courses/{id}/activities") @PreAuthorize("hasAnyRole('ADMIN','TEACHER')") @Transactional
 ActivityView create(@PathVariable Long id,@RequestBody ActivityInput in){courses.findById(id).orElseThrow();CampusActivity a=new CampusActivity();a.courseId=id;return save(a,in);}
 @PutMapping("/activities/{id}") @PreAuthorize("hasAnyRole('ADMIN','TEACHER')") @Transactional
 ActivityView update(@PathVariable Long id,@RequestBody ActivityInput in){return save(activities.findById(id).orElseThrow(),in);}
 private ActivityView save(CampusActivity a,ActivityInput in){
  if(in.type()==null||!Set.of("CLASS","TASK","EXAM").contains(in.type()))throw new IllegalArgumentException("Tipo inválido.");
  validateText(in.title(),140);validateText(in.description(),6000);validateLink(in.meetingUrl());
  List<Question> qs=in.questions()==null?List.of():in.questions();
  if(qs.size()>50)throw new IllegalArgumentException("Máximo 50 preguntas.");
  if(in.type().equals("EXAM")&&qs.isEmpty())throw new IllegalArgumentException("El examen requiere preguntas.");
  for(Question q:qs){
   validateText(q.prompt(),1000);
   if(q.options()==null||q.options().size()<2||q.options().size()>8||q.correctIndex()==null||q.correctIndex()<0||q.correctIndex()>=q.options().size())throw new IllegalArgumentException("Revisa las opciones y la respuesta correcta.");
   q.options().forEach(o->validateText(o,300));
  }
  boolean notify=in.published()&&!a.published;
  a.type=in.type();a.title=in.title().trim();a.description=in.description().trim();a.meetingUrl=in.meetingUrl();a.dueAt=in.dueAt();a.published=in.published();
  try{a.questionsJson=json.writeValueAsString(qs);}catch(Exception ex){throw new IllegalArgumentException("Preguntas inválidas.");}
  a=activities.save(a);
  if(notify){Long cid=a.courseId;String title=a.title;String type=a.type;
   for(Enrollment e:enrollments.findAll())if(e.course.id.equals(cid)&&e.status.equals("ACTIVE"))
    send.send(e.student.email,type,"Nueva actividad: "+title,"Hay una nueva actividad disponible en tu curso.","");
  }
  return view(a,null,true);
 }
 @PostMapping("/activities/{id}/submit") @PreAuthorize("hasRole('STUDENT')") @Transactional
 ActivityView submit(@PathVariable Long id,@RequestBody Answer in,Authentication auth){
  CampusActivity a=activities.findById(id).orElseThrow();Student s=student(auth);
  if(!a.published||!enrolled(s.id,a.courseId))throw new NoSuchElementException("Actividad no disponible.");
  if(a.type.equals("CLASS"))throw new IllegalArgumentException("Esta clase no recibe entregas.");
  if(a.dueAt!=null&&Instant.now().isAfter(a.dueAt))throw new IllegalArgumentException("El plazo terminó.");
  if(submissions.findByActivityIdAndStudentId(id,s.id).isPresent())throw new IllegalArgumentException("Ya entregaste esta actividad.");
  CampusSubmission sub=new CampusSubmission();sub.activityId=id;sub.studentId=s.id;
  if(a.type.equals("EXAM")){
   List<Question> qs=questions(a);if(in.choices()==null||in.choices().size()!=qs.size())throw new IllegalArgumentException("Responde todas las preguntas.");
   int score=0;
   for(int i=0;i<qs.size();i++){Integer choice=in.choices().get(i);if(choice==null||choice<0||choice>=qs.get(i).options().size())throw new IllegalArgumentException("Respuesta inválida.");if(choice.equals(qs.get(i).correctIndex()))score++;}
   sub.score=score;sub.total=qs.size();sub.answer=in.choices().toString();
   send.send(s.email,"GRADE","Resultado: "+a.title,"Obtuviste "+score+" de "+qs.size()+" respuestas correctas.","");
  }else{validateText(in.text(),6000);sub.answer=in.text();}
  submissions.save(sub);
  for(AppUser u:users.findAll())if(u.active&&u.role==AppUser.Role.TEACHER)
   send.send(u.email,"SUBMISSION","Entrega recibida: "+a.title,"Un estudiante entregó una actividad.","");
  return view(a,s.id,false);
 }
 record SubmissionView(Long id,String studentName,String answer,Integer score,Integer total,String feedback,Instant submittedAt){}
 @GetMapping("/activities/{id}/submissions") @PreAuthorize("hasAnyRole('ADMIN','TEACHER')") @Transactional(readOnly=true)
 List<SubmissionView> submissions(@PathVariable Long id){
  activities.findById(id).orElseThrow();
  return submissions.findByActivityId(id).stream().map(s->{Student st=students.findById(s.studentId).orElseThrow();return new SubmissionView(s.id,st.firstName+" "+st.lastName,s.answer,s.score,s.total,s.feedback,s.submittedAt);}).toList();
 }
 @PutMapping("/submissions/{id}/review") @PreAuthorize("hasAnyRole('ADMIN','TEACHER')") @Transactional
 Map<String,Object> review(@PathVariable Long id,@RequestBody Review in){
  CampusSubmission s=submissions.findById(id).orElseThrow();CampusActivity a=activities.findById(s.activityId).orElseThrow();
  if(!a.type.equals("TASK")||in.score()==null||in.score()<0||in.score()>20)throw new IllegalArgumentException("La nota de la tarea debe estar entre 0 y 20.");
  if(in.feedback()!=null&&in.feedback().length()>1200)throw new IllegalArgumentException("Comentario demasiado largo.");
  s.score=in.score();s.total=20;s.feedback=in.feedback();submissions.save(s);
  Student st=students.findById(s.studentId).orElseThrow();send.send(st.email,"GRADE","Calificación: "+a.title,"Nota: "+s.score+"/20. "+(s.feedback==null?"":s.feedback),"");
  return Map.of("saved",true);
 }
 private List<Question> questions(CampusActivity a){try{return a.questionsJson==null?List.of():json.readValue(a.questionsJson,json.getTypeFactory().constructCollectionType(List.class,Question.class));}catch(Exception e){throw new IllegalStateException("Preguntas no disponibles.");}}
 private ActivityView view(CampusActivity a,Long sid,boolean staff){
  List<Question> qs=questions(a);if(!staff)qs=qs.stream().map(q->new Question(q.prompt(),q.options(),null)).toList();
  CampusSubmission s=sid==null?null:submissions.findByActivityIdAndStudentId(a.id,sid).orElse(null);
  return new ActivityView(a.id,a.courseId,a.type,a.title,a.description,a.meetingUrl,a.dueAt,qs,a.published,s!=null,s==null?null:s.score,s==null?null:s.total,s==null?null:s.feedback);
 }
 private void validateText(String s,int max){if(s==null||s.isBlank()||s.length()>max)throw new IllegalArgumentException("Completa el texto (máximo "+max+" caracteres).");}
 private void validateLink(String s){if(s==null||s.isBlank())return;try{var u=java.net.URI.create(s);if(!"https".equals(u.getScheme())||u.getHost()==null||u.getUserInfo()!=null||s.length()>500)throw new Exception();}catch(Exception e){throw new IllegalArgumentException("Usa un enlace HTTPS válido.");}}
}