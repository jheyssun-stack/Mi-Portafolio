# Semana 10 · Módulo 2: Diseño y creación de la base de datos

**Autor:** Jheyssun Breydi Vargas Taipe  
**Curso:** Taller VII: Desarrollo de Aplicaciones  
**Tipo:** Informe de estudio y manual práctico

## Propósito

Explicar los 5 temas del Módulo 2 y relacionarlos con una plataforma educativa Full-Stack. Esta guía presenta procedimientos y criterios: registra como realizadas solamente las prácticas que ejecutes y compruebes.

## Desarrollo de las actividades

### 1. Fundamentos relacionales

Una tabla representa una entidad; cada fila es un registro. La clave primaria identifica una fila y la clave foránea relaciona tablas. Define tipos, nulabilidad y restricciones. Normalizar reduce duplicados e inconsistencias.

### 2. Modelo entidad-relación educativo

Modela Alumno, Curso, Docente e Inscripción. Alumno–Curso es N:M y se resuelve con Inscripción, que guarda sus dos claves, fecha y estado. Dibuja atributos, claves y cardinalidades antes de crear las tablas.

### 3. Crear una base MySQL

En Workbench usa un esquema de práctica: CREATE DATABASE aula CHARACTER SET utf8mb4; y USE aula;. Verifica con SHOW DATABASES. Mantén credenciales fuera del script y configura los permisos por separado.

### 4. Tablas, relaciones y claves

Crea primero las tablas padre y luego las dependientes. Declara PRIMARY KEY, FOREIGN KEY, NOT NULL y UNIQUE donde corresponda. Define reglas ON DELETE conscientemente y confirma la estructura con SHOW CREATE TABLE.

### 5. INSERT, SELECT, UPDATE y DELETE

INSERT agrega, SELECT consulta, UPDATE cambia y DELETE elimina. Prueba con datos ficticios; UPDATE y DELETE siempre deben llevar el WHERE esperado. Desde Java usa parámetros preparados. Comprueba los resultados de cada operación.

## Evidencia y revisión

Prepara una infografía propia y evidencia de la práctica del Módulo 2. Usa `../infografias/guia-semana-02-infografia.svg` como resumen visual. Documenta resultados reales, no supuestos.

- [ ] Puedo explicar cada tema con mis palabras.
- [ ] Usé datos ficticios y protegí credenciales.
- [ ] Revisé errores y anoté resultados observados.
- [ ] La evidencia corresponde a las actividades solicitadas.

## Fuentes

- Guía de Actividades de Taller VII proporcionada para el portafolio.
- Documentación oficial de las herramientas mencionadas.
