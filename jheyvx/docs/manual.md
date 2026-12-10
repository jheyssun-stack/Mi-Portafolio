# Manual breve · JHEYVX Academy

## Probar el aula

Para que el registro guarde cuentas de forma segura debes iniciar el API y MySQL, o publicar ambos en un servidor. GitHub Pages por sí solo no guarda usuarios.

1. Instala y abre Docker Desktop.
2. Copia `.env.example` a `.env`. Configura tu correo de administración, una contraseña propia de al menos 16 caracteres, una clave JWT aleatoria larga y contraseñas MySQL distintas.
3. Abre una terminal en `jheyvx` y ejecuta `docker compose up --build`.
4. Ve a `http://localhost:5173`. Ingresa con los datos de administración definidos en `.env`.
5. Como administrador, crea o edita cursos desde **Cursos** y configura las instrucciones de pago desde **Pagos y acceso**.
6. Si necesitas docentes, crea sus cuentas desde **Docentes**; el rol no se puede escoger en el registro público.
7. Abre `acceso.html` y crea una cuenta. Todas las cuentas públicas son estudiantes.
8. Desde **Mis clases**, el estudiante puede inscribirse al instante en cursos gratuitos. En los cursos pagados puede solicitar acceso; la matrícula aparece como pendiente hasta que el administrador la habilite.

El acceso social Google/Facebook permanece desactivado hasta registrar clientes OAuth y sus secretos en el servidor. No copies esas claves al código del navegador.

## Solicitudes de cursos pagados

Al enviar una solicitud, Academy crea un registro `PENDING`; no cobra ni valida transferencias. La persona administradora revisa el pago fuera del sitio y, si corresponde, abre **Matrículas → Editar** y cambia el estado a **Acceso habilitado**. El estudiante ve entonces su matrícula activa y el enlace al temario público.

## Portada pública y aula en GitHub Pages

La portada, catálogo y fichas están en HTML. El aula React compilada está en `frontend/dist/`. Después de editar React ejecuta `cd frontend`, `npm ci` (solo la primera vez) y `npm run build`. Sube los cambios desde GitHub Desktop.

Para habilitar el registro en Internet necesitas publicar también la API y MySQL en un servidor HTTPS. Coloca la URL de la API en `frontend/public/api-config.js` antes de volver a compilar. En `.env` configura `FRONTEND_ORIGIN` para el origen de Pages y `FRONTEND_RETURN_URL` para la ruta completa del aula. Aún no se ha creado ni desplegado una VPS para el proyecto.

`docker compose down` detiene el entorno sin borrar datos. `docker compose down -v` elimina el volumen de MySQL local.
