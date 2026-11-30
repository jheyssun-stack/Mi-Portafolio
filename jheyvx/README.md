# JHEYVX · AulaVX

Proyecto independiente para el curso **Taller de Desarrollo de Aplicaciones**. La aplicación organiza estudiantes, cursos, matrículas y calificaciones para una plataforma educativa.

## Lo que incluye

- `index.html`: portada de una pantalla para GitHub Pages, con acceso directo al aula y enlace al catálogo.
- `cursos.html` y `curso.html`: catálogo de muestra con filtros y ficha individual por curso. Los cursos y precios son ejemplos; no se sincronizan con el panel estático.
- `acceso.html`: entrada a la demostración local del panel. No sustituye el inicio de sesión conectado de la aplicación Full-Stack.
- `campus/`: panel demostrativo en navegador con administración de estudiantes, catálogo, matrículas, notas y configuración de cobro manual.
- `frontend/`: aplicación React con registro por correo, acceso social Google/Facebook y roles para la API.
- `backend/`: API REST Spring Boot y MySQL; contraseñas cifradas, cuentas sociales de estudiante, validación, roles y catálogo.
- `docker-compose.yml`: entorno de desarrollo con MySQL, API y frontend.
- `database/schema.sql`: esquema relacional MySQL.
- `docs/semanas.html`: recorrido de las actividades del PDF y temas de las 16 semanas de Desarrollo de Aplicaciones del portafolio de referencia.
- `docs/manual.md`: guía de inicio, cuentas de muestra, publicación y edición.

## Ver la portada

Abre `index.html` en un navegador. En GitHub Pages, habilita **Settings → Pages → Deploy from a branch → main / root**. El despliegue público hospeda las páginas estáticas; las cuentas y la base de datos requieren ejecutar el Full-Stack en un servidor.

## Ejecutar la plataforma Full-Stack en una computadora

1. Instala Docker Desktop y espera a que indique que está iniciado.
2. Abre esta carpeta en una terminal.
3. Ejecuta `docker compose up --build`.
4. Entra a `http://localhost:5173`.
5. Acceso inicial local: `admin@jheyvx.edu` / `JheyvxDemo2026!`. Cámbialo antes de usar datos reales.

Detén el entorno con `docker compose down`. Los datos de MySQL permanecen en el volumen `mysql-data`; para borrarlos conscientemente, usa `docker compose down -v`.

## Registro de estudiantes con Google y Facebook

El formulario por correo ya crea usuarios con rol **Estudiante**. El inicio social queda preparado en el API y solo muestra botones activos al configurar sus proveedores. GitHub Pages por sí solo no ejecuta el API; para probarlo localmente, inicia el Full-Stack anterior.

1. En Google Cloud Console crea credenciales OAuth para una aplicación web. En orígenes autorizados agrega `http://localhost:5173` y en URI de redirección autorizada agrega `http://localhost:5173/login/oauth2/code/google`.
2. En Meta for Developers crea una app y habilita Facebook Login. Agrega `http://localhost:5173/login/oauth2/code/facebook` como URI OAuth válida.
3. Copia `.env.example` a `.env`, completa `GOOGLE_CLIENT_ID`, `GOOGLE_CLIENT_SECRET`, `FACEBOOK_CLIENT_ID` y `FACEBOOK_CLIENT_SECRET`, y establece `SPRING_PROFILES_ACTIVE=oauth`.
4. Ejecuta `docker compose up --build` de nuevo y abre `http://localhost:5173`. Las cuentas nuevas de Google/Facebook se crean como estudiantes; las cuentas de administración y docentes siguen usando su acceso habitual.

Guarda las claves privadas únicamente en `.env` local y nunca las subas a GitHub ni las compartas en el chat. Para el sitio publicado, primero necesitas desplegar el API con HTTPS y registrar en Google/Meta las URI de redirección exactas de ese dominio; GitHub Pages no puede procesar el registro por sí solo.

## Seguridad

Las claves de desarrollo están en `.env.example` y son solo para pruebas locales. No publiques contraseñas reales ni información personal de estudiantes en GitHub Pages. Antes de usar la app con estudiantes reales, cambia JWT y credenciales, activa HTTPS, restringe CORS y despliega la API y MySQL en un entorno autorizado por la escuela o familia. La portada pública muestra cursos ilustrativos y no se conecta al backend. La demo del panel guarda datos de ejemplo en el navegador. El registro de cuentas, catálogo editable y configuración de pago persistente funcionan al ejecutar el Full-Stack local. La plataforma solo presenta instrucciones de pago manual: no procesa ni verifica depósitos.

## Correspondencia con la guía

La guía pide informes/manuales de las semanas 1–8: entorno Full-Stack; modelo y SQL; Java/Maven; Spring Boot/MVC/JPA/REST; React; integración Full-Stack; Spring Security/JWT; pruebas y Docker. Las evidencias están organizadas en `docs/semanas.html`. El programa web da una base de demostración; no afirma que las actividades escritas ya estén entregadas como informes independientes.

## Pruebas

- Frontend: `cd frontend && npm ci && npm test && npm run build`.
- Backend: desde `backend/`, ejecutar `mvn test` (JDK 17+).
- Entorno completo: `docker compose up --build`.
