# Manual breve · JHEYVX AulaVX

## Portada y catálogo

Abre `index.html` para ver la portada principal de una pantalla. Usa **Explorar cursos** para ir a `cursos.html`; allí puedes filtrar por tipo y abrir cada curso para ver su descripción y temario. El catálogo y sus precios son ilustrativos: no se sincronizan con GitHub Pages ni procesan pagos. El recorrido de 16 semanas está en `docs/semanas.html`.

## Panel demostrativo

Entra por `acceso.html` y usa **Completar datos** para abrir el panel de demostración. Los registros se guardan únicamente en el almacenamiento local de ese navegador. En **Cursos** puedes modificar el catálogo de muestra y en **Pagos y acceso** revisar la plantilla de instrucciones manuales. No uses datos reales en esta demo ni la confundas con un sistema de pago conectado.

## Plataforma Full-Stack local

1. Instala Docker Desktop.
2. Copia `.env.example` a `.env` y cambia las claves de desarrollo.
3. En una terminal abierta dentro de la carpeta del proyecto ejecuta `docker compose up --build`.
4. Abre `http://localhost:5173`.
5. Inicia con `admin@jheyvx.edu` y la contraseña definida como `ADMIN_PASSWORD` en `.env` (en la configuración inicial local: `JheyvxDemo2026!`).
6. Usa **Crear cuenta de estudiante** para registrar un usuario nuevo. El API guarda la contraseña cifrada en MySQL.
7. Como administrador, entra a **Pagos y acceso** para guardar los datos que quieras mostrar y a **Cursos** para cambiar gratuidad/precio.

### Registro con Google o Facebook

Los botones sociales aparecen activos solo si el API tiene proveedores configurados. Para probar en tu computadora:

1. Crea un cliente OAuth web en Google Cloud Console y registra como origen `http://localhost:5173` y como URI de redirección `http://localhost:5173/login/oauth2/code/google`.
2. Crea una app en Meta for Developers, activa Facebook Login y registra `http://localhost:5173/login/oauth2/code/facebook` en las URI OAuth válidas.
3. Completa en tu `.env` los cuatro valores `GOOGLE_CLIENT_ID`, `GOOGLE_CLIENT_SECRET`, `FACEBOOK_CLIENT_ID` y `FACEBOOK_CLIENT_SECRET`; cambia `SPRING_PROFILES_ACTIVE` a `oauth`.
4. Reinicia con `docker compose up --build`. Si un proveedor no está listo, su botón queda desactivado.

Las credenciales secretas se quedan en `.env`; no las pegues en el código ni las subas al repositorio. El sitio de GitHub Pages no incluye el servidor, así que allí no se puede registrar o iniciar con redes sociales hasta desplegar la API en HTTPS y configurar las URI de retorno del dominio publicado.

Detén Docker con `docker compose down`. Los datos MySQL se conservan en su volumen; `docker compose down -v` los borra.

## Cobros

La configuración permite indicar un canal, beneficiario, instrucciones y una ruta/URL de QR. Es un flujo de pago manual: AulaVX no consulta Yape, Plin ni bancos, no procesa tarjetas y no confirma depósitos. No agregues claves bancarias ni credenciales privadas al repositorio. Al configurar un QR, recuerda que los pagos que muestre podrán verlo quien tenga acceso a la app.

## Publicación

GitHub Pages publica únicamente archivos estáticos. El registro de cuentas y la base de datos requieren que el API y MySQL estén ejecutándose en un servidor; `docker compose` es para probar en tu computadora. Antes de usar datos reales, configura credenciales propias fuera del repositorio y HTTPS.
