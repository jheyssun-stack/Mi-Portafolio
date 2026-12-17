package edu.jheyvx.aulavx.api;
import edu.jheyvx.aulavx.entity.*;
import edu.jheyvx.aulavx.repo.PaymentChannelRepository;
import edu.jheyvx.aulavx.repo.Repositories.*;
import edu.jheyvx.aulavx.repo.CampusRepos.Payments;
import edu.jheyvx.aulavx.service.NoticeService;
import com.fasterxml.jackson.databind.*;
import java.util.*;
import java.math.*;
import java.net.URI;
import java.net.http.*;
import java.time.Duration;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.web.bind.annotation.*;

@RestController @RequestMapping("/api/checkout")
class CheckoutController {
 private final edu.jheyvx.aulavx.repo.Repositories.Users users; private final Payments payments; private final Courses courses; private final Students students;
 private final Enrollments enrollments; private final PaymentChannelRepository channels;
 private final NoticeService notices; private final TransactionTemplate tx; private final ObjectMapper json;
 private final String publicKey,secretKey,term; private final boolean enabled;
 private final HttpClient http=HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10)).build();
 CheckoutController(edu.jheyvx.aulavx.repo.Repositories.Users users,Payments p,Courses c,Students s,Enrollments e,PaymentChannelRepository ch,NoticeService n,
  TransactionTemplate tx,ObjectMapper json,@Value("${app.culqi.public-key:}") String pub,
  @Value("${app.culqi.secret-key:}") String secret,@Value("${app.culqi.enabled:false}") boolean enabled,
  @Value("${app.academic.term:2026-2}") String term){
  this.users=users;payments=p;courses=c;students=s;enrollments=e;channels=ch;notices=n;this.tx=tx;this.json=json;
  publicKey=pub;secretKey=secret;this.enabled=enabled;this.term=term;
 }
 record Config(boolean available,String publicKey,boolean test,PaymentChannels channels){}
 record ChargeInput(String token,String deviceId,Map<String,String> authentication3DS){}
 record Claim(String method,String reference){}
 record Decision(boolean approve,String reference){}
 record Receipt(Long id,Long courseId,int amount,String status,String method,String reference){}
 private boolean ready(){return enabled && ((publicKey.startsWith("pk_live_")&&secretKey.startsWith("sk_live_")) ||
  (publicKey.startsWith("pk_test_")&&secretKey.startsWith("sk_test_")));}
 private boolean test(){return publicKey.startsWith("pk_test_");}
 @GetMapping("/config") Config config(){return new Config(ready(),ready()?publicKey:"",ready()&&test(),channels.findById(1L).orElseGet(PaymentChannels::new));}
 @PutMapping("/channels") @PreAuthorize("hasRole('ADMIN')")
 PaymentChannels channels(@RequestBody PaymentChannels input){
  if(input.payee!=null&&input.payee.length()>140)throw new IllegalArgumentException("Nombre demasiado largo.");
  for(String n:Arrays.asList(input.yapeNumber,input.plinNumber))if(n!=null&&!n.isBlank()&&!n.matches("[0-9 +()-]{6,30}"))throw new IllegalArgumentException("Número inválido.");
  for(String q:Arrays.asList(input.yapeQr,input.plinQr))if(q!=null&&!q.isBlank()){
   if(q.length()>500000||!q.matches("data:image/(png|jpeg);base64,[A-Za-z0-9+/=]+"))throw new IllegalArgumentException("QR inválido. Usa PNG o JPEG de menos de 350 KB.");
   byte[] bytes;try{bytes=Base64.getDecoder().decode(q.substring(q.indexOf(',')+1));}catch(Exception e){throw new IllegalArgumentException("QR inválido.");}
   boolean png=bytes.length>8&&bytes[0]==(byte)0x89&&bytes[1]==0x50&&bytes[2]==0x4e&&bytes[3]==0x47;
   boolean jpeg=bytes.length>3&&bytes[0]==(byte)0xff&&bytes[1]==(byte)0xd8&&bytes[2]==(byte)0xff;
   if(!png&&!jpeg)throw new IllegalArgumentException("Formato de imagen inválido.");
  }
  PaymentChannels ch=new PaymentChannels();ch.payee=input.payee==null?"":input.payee.trim();
  ch.yapeNumber=input.yapeNumber==null?"":input.yapeNumber.trim();ch.plinNumber=input.plinNumber==null?"":input.plinNumber.trim();
  ch.yapeQr=input.yapeQr;ch.plinQr=input.plinQr;return channels.save(ch);
 }
 private Student student(Authentication auth){return students.findByEmailIgnoreCase(auth.getName()).filter(s->s.active).orElseThrow();}
 private PaymentAttempt prepare(Long cid,Student s,String method){
  Course c=courses.findById(cid).filter(x->x.active&&!x.free&&x.price!=null&&x.price.signum()>0).orElseThrow(()->new IllegalArgumentException("Curso pagado no disponible."));
  if(enrollments.findForStudent(s.id).stream().anyMatch(e->e.course.id.equals(cid)&&Set.of("ACTIVE","COMPLETED").contains(e.status)))throw new IllegalArgumentException("Ya tienes acceso a este curso.");
  String key=s.id+":"+cid;PaymentAttempt p=payments.findByPurchaseKey(key).orElseGet(PaymentAttempt::new);
  if(p.id!=null&&!p.status.equals("FAILED")&&!p.status.equals("REJECTED")&&!p.status.equals("TEST_PAID"))throw new IllegalArgumentException("Ya existe un pago en proceso o confirmado. Consulta tus pagos.");
  p.purchaseKey=key;p.studentId=s.id;p.courseId=cid;p.amount=c.price.movePointRight(2).intValueExact();p.status=method.equals("CULQI")?"PROCESSING":"PENDING";
  p.method=method;p.reference=null;p.chargeId=null;p.createdAt=java.time.Instant.now();return payments.saveAndFlush(p);
 }
 private Receipt receipt(PaymentAttempt p){return new Receipt(p.id,p.courseId,p.amount,p.status,p.method,p.reference);}
 private void grant(PaymentAttempt p){
  Student s=students.findById(p.studentId).orElseThrow();Course c=courses.findById(p.courseId).orElseThrow();
  Enrollment e=enrollments.findForStudent(s.id).stream().filter(x->x.course.id.equals(c.id)&&x.term.equals(term)).findFirst().orElseGet(Enrollment::new);
  e.student=s;e.course=c;e.term=term;e.status="ACTIVE";enrollments.save(e);
  notices.send(s.email,"PAYMENT","Acceso habilitado: "+c.name,"Tu pago fue confirmado. Ya puedes abrir el curso.","");
 }
 @PostMapping("/courses/{id}/claim") @PreAuthorize("hasRole('STUDENT')")
 public synchronized Receipt claim(@PathVariable Long id,@RequestBody Claim in,Authentication auth){
  if(in.method()==null||!Set.of("YAPE","PLIN").contains(in.method())||in.reference()==null||!in.reference().matches("[A-Za-z0-9-]{4,100}"))
   throw new IllegalArgumentException("Indica el método y un número de operación válido.");
  PaymentChannels ch=channels.findById(1L).orElseGet(PaymentChannels::new);
  String number=in.method().equals("YAPE")?ch.yapeNumber:ch.plinNumber,qr=in.method().equals("YAPE")?ch.yapeQr:ch.plinQr;
  if((number==null||number.isBlank())&&(qr==null||qr.isBlank()))throw new IllegalArgumentException("Método sin configurar.");
  return tx.execute(status->{PaymentAttempt p=prepare(id,student(auth),in.method());p.reference=in.reference();payments.save(p);
   notices.send(auth.getName(),"PAYMENT","Transferencia en revisión","El administrador verificará tu operación antes de habilitar el curso.",""); for(AppUser u:users.findAll())if(u.active&&u.role==AppUser.Role.ADMIN) notices.send(u.email,"PAYMENT","Pago por revisar","Hay una transferencia pendiente de verificación.",""); return receipt(p);});
 }
 record OrderInput(String phone){}
 record OrderResult(String order,int amount){}
 @PostMapping("/courses/{id}/yape-order") @PreAuthorize("hasRole('STUDENT')")
 public OrderResult yapeOrder(@PathVariable Long id,@RequestBody OrderInput in,Authentication auth){
  if(!ready())throw new IllegalArgumentException("Culqi no está habilitado.");
  if(in.phone()==null||!in.phone().matches("9[0-9]{8}"))throw new IllegalArgumentException("Ingresa un celular peruano válido.");
  Student s=student(auth);
  Course c=courses.findById(id).filter(x->x.active&&!x.free&&x.price.signum()>0).orElseThrow();
  if(enrollments.findForStudent(s.id).stream().anyMatch(e->e.course.id.equals(id)&&Set.of("ACTIVE","COMPLETED").contains(e.status)))throw new IllegalArgumentException("Ya tienes acceso.");
  int amount=c.price.movePointRight(2).intValueExact();
  try{
   String body=json.writeValueAsString(Map.of("amount",amount,"currency_code","PEN","description",c.name,
    "order_number",UUID.randomUUID().toString(),"client_details",Map.of("first_name",s.firstName,"last_name",s.lastName,"email",s.email,"phone_number","+51"+in.phone()),
    "expiration_date",java.time.Instant.now().plusSeconds(900).getEpochSecond()));
   HttpRequest req=HttpRequest.newBuilder(URI.create("https://api.culqi.com/v2/orders")).timeout(Duration.ofSeconds(20))
    .header("Authorization","Bearer "+secretKey).header("Content-Type","application/json").POST(HttpRequest.BodyPublishers.ofString(body)).build();
   var r=http.send(req,HttpResponse.BodyHandlers.ofString());JsonNode o=json.readTree(r.body());
   String order=o.path("id").asText();
   if(r.statusCode()/100!=2||!order.startsWith("ord_"+(test()?"test":"live")+"_")||o.path("amount").asInt()!=amount)
    throw new IllegalArgumentException("Culqi no pudo crear la orden.");
   return new OrderResult(order,amount);
  }catch(InterruptedException e){Thread.currentThread().interrupt();throw new IllegalArgumentException("No se pudo crear la orden.");}
   catch(Exception e){throw new IllegalArgumentException("No se pudo crear la orden de Yape. Intenta más tarde.");}
 }
 @PostMapping("/courses/{id}/charge") @PreAuthorize("hasRole('STUDENT')")
 public synchronized Receipt charge(@PathVariable Long id,@RequestBody ChargeInput in,Authentication auth){
  if(!ready())throw new IllegalArgumentException("El cobro con Culqi aún no está habilitado.");
  String mode=test()?"test":"live";
  if(in.token()==null||!in.token().matches("(tkn|ype)_"+mode+"_[A-Za-z0-9]+"))throw new IllegalArgumentException("Token de pago inválido.");
  boolean card=in.token().startsWith("tkn_");
  if(card && (in.deviceId()==null || !in.deviceId().matches("[A-Za-z0-9-]{8,100}") ||
      in.authentication3DS()==null || in.authentication3DS().isEmpty() ||
      !Set.of("eci","xid","cavv","protocolVersion","directoryServerTransactionId").containsAll(in.authentication3DS().keySet()) ||
      in.authentication3DS().values().stream().anyMatch(v->v==null||v.length()>1000)))
   throw new IllegalArgumentException("Completa la autenticación de la tarjeta.");
  Student s=student(auth);PaymentAttempt p=tx.execute(st->prepare(id,s,"CULQI"));
  try{
   Map<String,Object> payload=new HashMap<>();
   payload.put("amount",p.amount);payload.put("currency_code","PEN");payload.put("email",s.email);
   payload.put("source_id",in.token());payload.put("metadata",Map.of("order_id",p.id.toString()));
   if(card){payload.put("antifraud_details",Map.of("device_finger_print_id",in.deviceId()));
    payload.put("authentication_3DS",in.authentication3DS());}
   String body=json.writeValueAsString(payload);
   HttpRequest req=HttpRequest.newBuilder(URI.create("https://api.culqi.com/v2/charges")).timeout(Duration.ofSeconds(30))
     .header("Authorization","Bearer "+secretKey).header("Content-Type","application/json").POST(HttpRequest.BodyPublishers.ofString(body)).build();
   HttpResponse<String> r=http.send(req,HttpResponse.BodyHandlers.ofString());JsonNode result=json.readTree(r.body());
   boolean success=r.statusCode()>=200&&r.statusCode()<300&&result.path("object").asText().equals("charge")
     &&result.path("id").asText().startsWith("chr_"+mode+"_")&&result.path("amount").asInt()==p.amount
     &&result.path("currency").asText().equals("PEN")&&result.path("response_code").asText().equals("venta_exitosa")
     &&result.path("state").asText().equals("Exitosa");
   if(success){String chargeId=result.path("id").asText();return tx.execute(st->{PaymentAttempt saved=payments.findById(p.id).orElseThrow();
    saved.chargeId=chargeId;saved.status=test()?"TEST_PAID":"PAID";payments.save(saved);if(!test())grant(saved);return receipt(saved);});}
   // Only explicit provider rejection is safe to retry. Ambiguous responses require reconciliation.
   boolean rejected=r.statusCode()==400||r.statusCode()==402;
   return finish(p.id,rejected?"FAILED":"REVIEW");
  }catch(Exception ex){return finish(p.id,"REVIEW");}
 }
 private Receipt finish(Long id,String status){return tx.execute(st->{PaymentAttempt p=payments.findById(id).orElseThrow();p.status=status;payments.save(p);return receipt(p);});}
 @GetMapping("/mine") @PreAuthorize("hasRole('STUDENT')")
 List<Receipt> mine(Authentication auth){return payments.findByStudentIdOrderByCreatedAtDesc(student(auth).id).stream().map(this::receipt).toList();}
 @GetMapping("/review") @PreAuthorize("hasRole('ADMIN')")
 List<Receipt> review(){return payments.findAll().stream().filter(p->Set.of("PENDING","REVIEW").contains(p.status)).map(this::receipt).toList();}
 @PutMapping("/review/{id}") @PreAuthorize("hasRole('ADMIN')")
 public synchronized Receipt decide(@PathVariable Long id,@RequestBody Decision in){
  if(in.reference()==null||!in.reference().matches("[A-Za-z0-9-]{4,100}"))throw new IllegalArgumentException("Indica la referencia verificada en el proveedor.");
  return tx.execute(st->{PaymentAttempt p=payments.findById(id).orElseThrow();
   if(!Set.of("PENDING","REVIEW").contains(p.status))throw new IllegalArgumentException("El pago ya fue revisado.");
   p.reference=in.reference();p.status=in.approve()?"PAID":"REJECTED";payments.save(p);if(in.approve())grant(p);return receipt(p);});
 }
}