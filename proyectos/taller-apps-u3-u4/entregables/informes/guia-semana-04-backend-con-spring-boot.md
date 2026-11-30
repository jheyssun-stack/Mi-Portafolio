# Semana 12 · Módulo 4: Desarrollo del Backend con Spring Boot

**Autor:** Jheyssun Breydi Vargas Taipe  
**Curso:** Taller VII: Desarrollo de Aplicaciones  
**Tipo:** Informe de estudio y manual práctico

## Propósito

Explicar los 8 temas del Módulo 4 y relacionarlos con una plataforma educativa Full-Stack. Esta guía presenta procedimientos y criterios: registra como realizadas solamente las prácticas que ejecutes y compruebes.

## Desarrollo de las actividades

### 1. Spring Boot y primer proyecto

Spring Boot facilita configurar aplicaciones Java y servidor embebido. Genera un proyecto con Spring Web, Validation, Spring Data JPA y driver MySQL. Arranca primero un endpoint sencillo antes de conectar la base.

### 2. Estructura y patrón MVC

Separa controller, service, repository, entity y dto. El controlador atiende HTTP; el servicio aplica reglas; el repositorio consulta persistencia. Evita lógica de negocio extensa y consultas dentro del controlador.

### 3. Entidades y conexión MySQL

Mapea clases con @Entity, @Id y @GeneratedValue. Configura URL y credenciales mediante variables de entorno. No uses create-drop ni claves dentro de Git en producción; usa migraciones y verifica el esquema.

### 4. Spring Data JPA repositories

JpaRepository ofrece operaciones CRUD. Métodos como findByCorreo derivan consultas; define una consulta explícita si mejora la claridad. Usa DTOs para no exponer campos internos de las entidades.

### 5. Servicios y reglas de negocio

El servicio valida cupos, duplicados, estados y permisos; coordina repositorios y transacciones. Mantén la lógica reutilizable para que todos los controladores apliquen las mismas reglas.

### 6. Controladores y API REST

Expón recursos como /api/cursos. GET consulta; POST crea; PUT/PATCH actualiza; DELETE elimina. Devuelve códigos HTTP adecuados y respuestas consistentes; nunca publiques trazas internas.

### 7. Operaciones CRUD

Implementa Crear, Leer, Actualizar y Eliminar siguiendo Controller → Service → Repository. Para cada caso define validación, respuesta y error esperado. Prueba por separado cada operación.

### 8. Validación, excepciones y pruebas API

Usa @NotBlank, @Email y @Valid en DTOs; centraliza errores con @ControllerAdvice. Prueba solicitudes válidas, campos vacíos, duplicados y recursos ausentes con MockMvc o un cliente API.

## Evidencia y revisión

Prepara una infografía propia y evidencia de la práctica del Módulo 4. Usa `../infografias/guia-semana-04-infografia.svg` como resumen visual. Documenta resultados reales, no supuestos.

- [ ] Puedo explicar cada tema con mis palabras.
- [ ] Usé datos ficticios y protegí credenciales.
- [ ] Revisé errores y anoté resultados observados.
- [ ] La evidencia corresponde a las actividades solicitadas.

## Fuentes

- Guía de Actividades de Taller VII proporcionada para el portafolio.
- Documentación oficial de las herramientas mencionadas.
