# JHEYVX Academy

Plataforma académica con React, API Spring Boot y MySQL. Para el requisito del curso se despliega en una VPS Linux con Docker Compose y Caddy como proxy HTTPS.

## Cuentas y cursos

- El registro público crea cuentas de estudiante. No permite escoger el rol de administrador.
- Los estudiantes pueden registrarse con correo y contraseña, Google o Facebook, cuando se configuren los proveedores OAuth.
- La cuenta propietaria `jheyssun@gmail.com` inicia sesión con Google verificado y se mantiene protegida.
- En `Cuentas y roles`, administración puede cambiar perfiles a estudiante, docente o administrador. Convertir a docente o administrador requiere asignar una contraseña nueva de al menos 16 caracteres.
- Los administradores adicionales solo se crean mediante este panel; no existe registro público de administradores.
- Los cursos gratuitos permiten solicitar matrícula desde el aula. Para cursos de pago, el administrador revisa manualmente la transferencia y habilita el acceso.
- La página guarda instrucciones de pago; no procesa ni confirma pagos automáticamente.

## Entrar por perfil

- Administración: `administracion.html`; la cuenta propietaria `jheyssun@gmail.com` entra con Google. Los administradores asignados por el propietario pueden usar correo y contraseña.
- Docente: `docente.html`; la cuenta la crea administración y se entrega el correo y contraseña por un canal privado.
- Estudiante: `estudiante.html`; puede registrarse con correo y contraseña, Google o Facebook si el proveedor está habilitado.
- `acceso.html` muestra la selección de perfil. Los permisos se verifican también en el servidor.

Las clases tienen explicación, ejemplo de código, práctica y preguntas de autoevaluación. El avance de finalización se guarda en la cuenta; las preguntas de repaso no son notas oficiales.

## Despliegue en VPS

Sigue [DEPLOY-VPS.md](DEPLOY-VPS.md). La guía prepara Ubuntu, Docker, un dominio gratuito, el archivo `.env` privado y el comando de inicio. La configuración usa MySQL y mantiene su información en un volumen de Docker.

Antes de tener una VPS y un dominio activos, los botones del portafolio solo muestran la página de presentación. GitHub Pages no puede ejecutar Spring Boot ni MySQL.

## Desarrollo local

1. Instala Docker Desktop y copia `.env.example` a `.env`.
2. Define contraseñas locales propias y un secreto JWT largo. No subas `.env` a GitHub.
3. En esta carpeta ejecuta `docker compose up --build` y abre `http://localhost:5173`.
4. Las cuentas sociales y el acceso de administración requieren credenciales OAuth de Google/Facebook configuradas en el servidor.

Usa `docker compose down` para detener los contenedores. No uses `docker compose down -v` si quieres conservar la base de datos.

## Estructura

- `index.html`, `cursos.html`, `curso.html`: páginas públicas.
- `acceso.html`: acceso y registro.
- `frontend/`: aplicación del aula.
- `backend/`: API, seguridad, cuentas, cursos y matrículas.
- `database/schema.sql`: esquema inicial MySQL.
- `docs/semanas.html`: evidencias del Taller VII.
- `PROMPT-FIGMA-JHEYVX-ACADEMY.md`: brief visual para Figma.
