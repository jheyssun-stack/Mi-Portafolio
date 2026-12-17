package edu.jheyvx.aulavx.config;

import edu.jheyvx.aulavx.entity.*;
import edu.jheyvx.aulavx.repo.Repositories.*;
import edu.jheyvx.aulavx.repo.CampusRepos.Activities;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.*;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class DemonstrationCourses {
    private final Courses courses;
    private final Students students;
    private final Enrollments enrollments;
    private final Activities activities;
    private final ObjectMapper json;

    public DemonstrationCourses(Courses courses, Students students, Enrollments enrollments,
            Activities activities, ObjectMapper json) {
        this.courses=courses; this.students=students; this.enrollments=enrollments;
        this.activities=activities; this.json=json;
    }

    // Complimentary presentation access, only after Google verifies the designated identity.
    @Transactional
    public void grantVerifiedDemo(String email) {
        try {
            String hash=HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256")
                    .digest(email.toLowerCase(Locale.ROOT).getBytes(StandardCharsets.UTF_8)));
            if (!hash.equals("ff99fddde8e62f969833308d8d1c31510f28e17a54fd3e84716a1413aee7bc02")) return;
        } catch (java.security.NoSuchAlgorithmException e) { throw new IllegalStateException(e); }
        Student student=students.findByEmailIgnoreCase(email).filter(s -> s.active).orElse(null);
        if (student==null) return;
        for (Course course:courses.findAll()) {
            if (!course.active || !Set.of("SIS101","SIS204").contains(course.code)) continue;
            String term="2026-2";
            if(enrollments.findForStudent(student.id).stream().anyMatch(e -> e.course.id.equals(course.id)
                    && Set.of("ACTIVE","COMPLETED").contains(e.status))) continue;
            Enrollment e=enrollments.findForStudent(student.id).stream()
                    .filter(x -> x.course.id.equals(course.id) && term.equals(x.term)).findFirst().orElseGet(Enrollment::new);
            e.student=student; e.course=course; e.term=term; e.status="ACTIVE"; enrollments.save(e);
        }
    }

    @EventListener(ApplicationReadyEvent.class)
    @Transactional
    public void seedActivities() {
        for (Course c:courses.findAll()) {
            if (!Set.of("SIS101","SIS204").contains(c.code)) continue;

            boolean sql=c.code.equals("SIS204");
            add(c,"CLASS",sql?"Clase · Consultas SELECT":"Clase · Bucles Java",
                sql?"SELECT elige columnas y WHERE filtra filas. Ejemplo: SELECT nombre FROM curso WHERE activo = 1. Usa ORDER BY nombre para ordenar.":"Un for repite instrucciones mientras una condición sea verdadera. Ejemplo: for (int i=1; i<=5; i++) System.out.println(i);. Cambia el límite y observa la salida.",List.of());
            add(c,"CLASS",sql?"Clase · JOIN y agrupación":"Clase · Métodos y arreglos",
                sql?"Un LEFT JOIN conserva las filas de la izquierda. COUNT(m.id) cuenta matrículas existentes. GROUP BY agrupa por curso. Verifica cursos sin alumnos.":"Un método recibe parámetros y puede devolver un resultado. static double media(int[] a) suma los valores y divide entre (double) a.length. Comprueba primero que el arreglo no esté vacío.",List.of());
            add(c,"TASK",sql?"Práctica · Filtrado y actualización":"Práctica · Arreglos y pruebas",
                sql?"Inserta tres cursos de ejemplo, consulta los activos y actualiza uno. Adjunta las sentencias y explica el resultado esperado.":"Crea un arreglo de cinco notas. Calcula su máximo y promedio con un método. Prueba con notas iguales y con una nota de cero.",List.of());
            add(c,"EXAM",sql?"Evaluación · Consultas SQL":"Evaluación · Estructuras Java",
                "Selecciona una respuesta por pregunta y revisa la puntuación al finalizar.",
                sql?List.of(q("¿Qué cláusula filtra filas?",List.of("WHERE","ORDER BY","GROUP BY"),0),
                    q("¿Qué función cuenta valores no nulos?",List.of("SUM","COUNT","AVG"),1)):
                List.of(q("¿Qué índice tiene el primer elemento?",List.of("0","1","-1"),0),
                    q("¿Qué devuelve un método void?",List.of("Un entero","Ningún valor","Un arreglo"),1)));
            add(c,"CLASS",sql?"Clase · Claves y relaciones":"Clase · Variables y decisiones",
                sql?"Una clave primaria identifica cada registro. Una clave foránea enlaza tablas. Crea una tabla curso y luego una tabla matrícula con curso_id como referencia. Practica un JOIN para recuperar los nombres de los cursos.":"Una variable almacena un valor. En Java, if evalúa una condición y ejecuta una rama. Declara int nota = 15; y compara nota >= 11. Prueba también 10 y 11 para comprobar el límite.",List.of());
            add(c,"TASK",sql?"Práctica · Consulta de matrículas":"Práctica · Promedio de notas",
                sql?"Diseña tablas curso y matricula. Escribe una consulta JOIN que liste cada curso con sus estudiantes. Explica cómo incluirías cursos sin matrícula.":"Escribe un programa Java que reciba cinco notas, calcule el promedio decimal y muestre si alcanza 11. Incluye dos casos de prueba y sus resultados.",List.of());
            List<Map<String,Object>> questions=sql?List.of(
                q("¿Qué identifica de forma única una fila?",List.of("Clave primaria","Clave foránea","Un índice de texto"),0),
                q("¿Qué JOIN conserva las filas de la tabla izquierda?",List.of("INNER JOIN","LEFT JOIN","CROSS JOIN"),1),
                q("¿Qué sentencia modifica filas existentes?",List.of("INSERT","SELECT","UPDATE"),2)):List.of(
                q("¿Qué tipo Java almacena enteros?",List.of("int","boolean","String"),0),
                q("¿Qué estructura evalúa una condición?",List.of("import","if","package"),1),
                q("¿Cuál es el resultado de 15 / 2.0?",List.of("7","7.5","8"),1));
            add(c,"EXAM","Evaluación · "+(sql?"SQL relacional":"Fundamentos Java"),
                "Responde las tres preguntas. El sistema calculará tus aciertos al enviar.",questions);
        }
    }
    private Map<String,Object> q(String prompt,List<String> options,int correct) {
        return Map.of("prompt",prompt,"options",options,"correctIndex",correct);
    }
    private void add(Course c,String type,String title,String description,List<Map<String,Object>> questions) {
        if (activities.findByCourseIdOrderById(c.id).stream().anyMatch(x -> title.equals(x.title))) return;
        CampusActivity a=new CampusActivity(); a.courseId=c.id; a.type=type; a.title=title;
        a.description=description; a.published=true;
        try { a.questionsJson=json.writeValueAsString(questions); }
        catch(Exception e) { throw new IllegalStateException(e); }
        activities.save(a);
    }
}