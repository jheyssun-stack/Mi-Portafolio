package edu.jheyvx.aulavx.config;

import edu.jheyvx.aulavx.entity.AppUser;
import edu.jheyvx.aulavx.entity.Lesson;
import edu.jheyvx.aulavx.repo.Repositories.Lessons;
import edu.jheyvx.aulavx.entity.Course;
import edu.jheyvx.aulavx.repo.Repositories.Courses;
import edu.jheyvx.aulavx.repo.Repositories.Users;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class SeedData {
    @Bean
    CommandLineRunner seed(Users users, Courses courses, Lessons lessons, PasswordEncoder encoder,
                          @Value("${app.admin.email}") String email,
                          @Value("${app.admin.password}") String password,
                          @Value("${app.jwt.secret}") String jwtSecret) {
        return args -> {
            if (email == null || email.isBlank() || email.toLowerCase().endsWith("@example.com")) {
                throw new IllegalStateException("Define ADMIN_EMAIL con el correo propietario de la plataforma.");
            }
            if (jwtSecret == null || jwtSecret.length() < 32 || jwtSecret.startsWith("replace-with")) {
                throw new IllegalStateException("Define en .env un JWT_SECRET aleatorio de al menos 32 caracteres.");
            }
            String ownerEmail = email.trim().toLowerCase(java.util.Locale.ROOT);
            boolean hasAdminPassword = password != null && password.length() >= 8
                    && !password.startsWith("CAMBIA_");
            String bootstrapPassword = hasAdminPassword ? password : java.util.UUID.randomUUID().toString();
            AppUser owner = users.findByEmailIgnoreCase(ownerEmail).orElseGet(() ->
                    saveUser(users, encoder, ownerEmail, "Jheyssun Breydi Vargas Taipe", bootstrapPassword));
            owner.fullName = "Jheyssun Breydi Vargas Taipe";
            owner.role = AppUser.Role.ADMIN;
            owner.active = true;
            owner.passwordHash = encoder.encode(bootstrapPassword);
            if (owner.passwordHash == null || owner.passwordHash.isBlank()) {
                owner.passwordHash = encoder.encode(bootstrapPassword);
            }
            users.save(owner);
            if (courses.count() == 0) {
                courses.save(course("SIS101", "Fundamentos de programación", "Algoritmos, lógica y primeros programas con Java.", 4));
                courses.save(course("SIS204", "Base de datos I", "Diseño relacional, consultas SQL y buenas prácticas.", 4));
                courses.save(course("SIS221", "Desarrollo de aplicaciones", "Interfaces React y servicios REST conectados.", 3));
            }
            // Migrate only the original demonstration price, preserving custom prices.
            courses.findAll().stream().filter(c -> c.code.equals("SIS204") && !c.free
                    && c.price != null).forEach(c -> {
                c.price=new java.math.BigDecimal("5.00"); courses.save(c);
            });
            for (Course c : courses.findAll()) {
                if (!lessons.findByCourseIdOrderById(c.id).isEmpty()) continue;
                switch (c.code) {
                    case "SIS101" -> {
                        add(lessons,c,"Variables y tipos","Un entero representa una cantidad sin decimales. Para obtener un promedio con fracciones, haz que al menos un operando sea decimal.","int suma = 17 + 14;\ndouble media = suma / 2.0;\nSystem.out.println(media);","Ejecuta el bloque en JShell. Obtendrás 15.5. Cambia 2.0 por 2 y explica por qué el resultado se trunca a 15.");
                        add(lessons,c,"Decisiones con if","Un condicional selecciona una rama según una expresión booleana. Define primero qué ocurre exactamente en el límite.","int nota = 11;\nif (nota >= 11) System.out.println(\"Aprobado\");\nelse System.out.println(\"Repaso\");","Prueba 10, 11 y 12. Debes obtener Repaso, Aprobado y Aprobado. Agrega un mensaje para notas fuera de 0 a 20.");
                        add(lessons,c,"Bucles y arreglos","Un arreglo conserva valores del mismo tipo. Recorre cada elemento una vez y acumula su valor sin cambiar el original.","int[] notas = {18, 15, 20, 17, 16};\nint suma = 0;\nfor (int n : notas) suma += n;\nSystem.out.println((double) suma / notas.length);","La suma es 86 y la media 17.2. Sustituye el último valor por 11 y verifica 16.2. Antes de dividir comprueba que el arreglo no esté vacío.");
                    }
                    case "SIS204" -> {
                        add(lessons,c,"Entidades y claves","Una clave primaria distingue cada fila. El código puede permanecer fijo incluso cuando el nombre del curso cambia.","CREATE TEMPORARY TABLE curso (id INT PRIMARY KEY, nombre VARCHAR(80));\nINSERT INTO curso VALUES (1,'Java'), (2,'React');","En una sesión de MySQL Workbench ejecuta ambas sentencias. Prueba a repetir la clave 1. La restricción evita dos filas con el mismo identificador.");
                        add(lessons,c,"Consultas con filtros","SELECT elige las columnas y WHERE decide qué filas se conservan. Usa la misma sesión del ejercicio anterior.","SELECT id, nombre FROM curso WHERE nombre LIKE 'J%' ORDER BY nombre;","Solo se obtiene Java. Cambia el filtro por '%a%' y compara las dos coincidencias. Ordena por id descendente.");
                        add(lessons,c,"Relacionar tablas","Una matrícula indica qué estudiante cursa una materia. Relaciona curso_id con la clave primaria del catálogo. LEFT JOIN también mantiene los cursos sin alumnos.","CREATE TEMPORARY TABLE matricula (alumno VARCHAR(60), curso_id INT);\nINSERT INTO matricula VALUES ('Ana',1);\nSELECT nombre, COUNT(alumno) FROM curso c LEFT JOIN matricula m ON m.curso_id=c.id GROUP BY c.id, nombre;","Comprueba que Java tiene una matrícula y React cero. Agrega a Luis en React. ¿Qué habría cambiado al contar con COUNT(*)?");
                    }
                    case "SIS221" -> {
                        add(lessons,c,"Componentes y props","Un componente de React recibe datos a través de props y describe la interfaz con JSX. En un proyecto Vite con React, reemplaza el contenido de App.jsx.","function Curso({nombre}) { return <h2>{nombre}</h2> }\nexport default function App(){ return <Curso nombre=\"Java\"/> }","Comprueba que aparece Java como título. Devuelve un fragmento con dos cursos que tengan nombres distintos.");
                        add(lessons,c,"Estado y eventos","El estado se conserva entre renderizados. Pasa al evento una función que se ejecutará con cada clic.","import {useState} from 'react';\nexport default function App(){\n  const [n, setN] = useState(0);\n  return <button onClick={()=>setN(v=>v+1)}>{n}</button>;\n}","Pulsa tres veces y comprueba que aparece 3. Añade un segundo botón que restablezca el contador a cero.");
                        add(lessons,c,"Consumir una API","Una petición HTTP devuelve una respuesta. Antes de convertir el cuerpo a JSON comprueba el estado. Usa la consola del navegador en el aula conectada.","const r = await fetch('/api/catalog');\nif (!r.ok) throw Error('Sin catálogo');\nconst cursos = await r.json();\nconsole.table(cursos.map(c => ({curso:c.name, clases:c.topics.length})));","Compara la tabla con la página de cursos. Filtra por c.free y dibuja los resultados en React con map y una clave estable para cada curso.");
                    }
                }
            }
        };
    }

    private static void add(Lessons lessons, Course course, String title, String explanation, String code, String task) {
        Lesson lesson = new Lesson();
        lesson.courseId = course.id;
        lesson.title = title;
        lesson.content = explanation + "\n\n" + code + "\n\n" + task;
        lessons.save(lesson);
    }

    private static AppUser saveUser(Users users, PasswordEncoder encoder, String email,
                                    String fullName, String password) {
        AppUser user = new AppUser();
        user.email = email.trim().toLowerCase();
        user.fullName = fullName;
        user.passwordHash = encoder.encode(password);
        user.role = AppUser.Role.ADMIN;
        return users.save(user);
    }

    private static Course course(String code, String name, String description, int credits) {
        Course course = new Course();
        course.code = code;
        course.name = name;
        course.description = description;
        course.credits = credits;
        course.free = !"SIS204".equals(code);
        course.price = course.free ? java.math.BigDecimal.ZERO : new java.math.BigDecimal("5.00");
        return course;
    }
}
