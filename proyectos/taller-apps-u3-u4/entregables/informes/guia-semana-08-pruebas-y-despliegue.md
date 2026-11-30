# Semana 16 · Módulo 8: Pruebas y despliegue a producción

**Autor:** Jheyssun Breydi Vargas Taipe  
**Curso:** Taller VII: Desarrollo de Aplicaciones  
**Tipo:** Informe de estudio y manual práctico

## Propósito

Explicar los 8 temas del Módulo 8 y relacionarlos con una plataforma educativa Full-Stack. Esta guía presenta procedimientos y criterios: registra como realizadas solamente las prácticas que ejecutes y compruebes.

## Desarrollo de las actividades

### 1. Pruebas integrales y preparación

Prueba el flujo navegador–API–base de datos, validaciones, errores y tamaños de pantalla. Usa datos ficticios, registra resultados observados y no declares realizadas pruebas que no ejecutaste.

### 2. Artefactos de producción

Genera React con npm run build y backend con mvn clean package. Inspecciona archivos y logs. Los artefactos deben poder repetirse; no incluyas credenciales, cachés ni datos personales.

### 3. Docker y Docker Compose

Docker empaqueta aplicación y dependencias en imágenes. Compose describe servicios, redes, volúmenes y variables del entorno local. Usa versiones mantenidas y no incrustes claves dentro de imágenes.

### 4. Contenerizar React, Spring Boot y MySQL

Define frontend, API y base de datos en una red privada. Persiste MySQL mediante volumen y gestiona disponibilidad con healthcheck/reintentos. Expón solo puertos necesarios.

### 5. Variables de entorno y persistencia

Mantén credenciales y URL fuera del código. Documenta nombres en .env.example con valores ficticios; excluye el archivo real de Git. Usa volúmenes y un plan de copias cuya restauración se compruebe.

### 6. Servidor, dominio y HTTPS

Elige alojamiento compatible y verifica límites gratuitos. Configura DNS, TLS, variables y reglas de red; restringe puertos y revisa logs. HTTPS protege el tránsito, pero no sustituye controles de acceso ni copias.

### 7. Manual de usuario

Explica requisitos, navegación, cursos, registro, acceso y ayuda. Añade capturas actuales y mensajes de error. No presentes como activa una función que aún no está implementada.

### 8. Código fuente

Entrega repositorio ordenado, README, licencia y .env.example ficticio. Excluye claves y datos privados. Documenta versiones y comandos de instalación, desarrollo, pruebas y compilación.

## Evidencia y revisión

Prepara una infografía propia y evidencia de la práctica del Módulo 8. Usa `../infografias/guia-semana-08-infografia.svg` como resumen visual. Documenta resultados reales, no supuestos.

- [ ] Puedo explicar cada tema con mis palabras.
- [ ] Usé datos ficticios y protegí credenciales.
- [ ] Revisé errores y anoté resultados observados.
- [ ] La evidencia corresponde a las actividades solicitadas.

## Fuentes

- Guía de Actividades de Taller VII proporcionada para el portafolio.
- Documentación oficial de las herramientas mencionadas.
