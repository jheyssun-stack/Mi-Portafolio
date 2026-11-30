# JHEYVX · AulaVX

Proyecto independiente para el curso **Taller de Desarrollo de Aplicaciones**. La aplicación organiza estudiantes, cursos, matrículas y calificaciones para una plataforma educativa.

## Lo que incluye

- `index.html`: portada interactiva lista para GitHub Pages. Incluye modo de demostración sin servicio y conserva los datos de demo en el navegador que se use.
- `campus/`: panel demostrativo en navegador con administración de estudiantes, catálogo, matrículas, notas y configuración de cobro manual.
- `frontend/`: aplicación React con login y registro de estudiantes para el backend local.
- `backend/`: API REST Spring Boot, MySQL, registro de cuentas con clave cifrada, validación, roles, cursos gratuitos/pagados y configuración de instrucciones/QR.
- `docker-compose.yml`: entorno de desarrollo con MySQL, API y frontend.
- `database/schema.sql`: esquema relacional MySQL.
- `docs/semanas.html`: recorrido de las actividades del PDF y temas de las 16 semanas de Desarrollo de Aplicaciones del portafolio de referencia.
- `docs/manual.md`: guía de inicio, cuentas de muestra, publicación y edición.

## Ver la portada

Abre `index.html` en un navegador. En GitHub Pages, habilita **Settings → Pages → Deploy from a branch → main / root**. El despliegue público solo hospeda archivos estáticos; el backend y la base de datos requieren un servicio aparte.

## Ejecutar la plataforma Full-Stack en una computadora

1. Instala Docker Desktop y espera a que indique que está iniciado.
2. Abre esta carpeta en una terminal.
3. Ejecuta `docker compose up --build`.
4. Entra a `http://localhost:5173`.
5. Acceso inicial local: `admin@jheyvx.edu` / `JheyvxDemo2026!`. Cámbialo antes de usar datos reales.

Detén el entorno con `docker compose down`. Los datos de MySQL permanecen en el volumen `mysql-data`; para borrarlos conscientemente, usa `docker compose down -v`.

## Seguridad

Las claves de desarrollo están en `.env.example` y son solo para pruebas locales. No publiques contraseñas reales ni información personal de estudiantes en GitHub Pages. Antes de usar la app con estudiantes reales, cambia JWT y credenciales, activa HTTPS, restringe CORS y despliega la API y MySQL en un entorno autorizado por la escuela o familia. La portada pública muestra cursos ilustrativos y no se conecta al backend. La demo del panel guarda datos de ejemplo en el navegador. El registro de cuentas, catálogo editable y configuración de pago persistente funcionan al ejecutar el Full-Stack local. La plataforma solo presenta instrucciones de pago manual: no procesa ni verifica depósitos.

## Correspondencia con la guía

La guía pide informes/manuales de las semanas 1–8: entorno Full-Stack; modelo y SQL; Java/Maven; Spring Boot/MVC/JPA/REST; React; integración Full-Stack; Spring Security/JWT; pruebas y Docker. Las evidencias están organizadas en `docs/semanas.html`. El programa web da una base de demostración; no afirma que las actividades escritas ya estén entregadas como informes independientes.

## Pruebas

- Frontend: `cd frontend && npm ci && npm test && npm run build`.
- Backend: desde `backend/`, ejecutar `mvn test` (JDK 17+).
- Entorno completo: `docker compose up --build`.
