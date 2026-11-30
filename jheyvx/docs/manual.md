# Manual breve · JHEYVX AulaVX

## Portada y catálogo

Abre `index.html` para ver el inicio JHEYVX, las áreas, los cursos ilustrativos gratuitos/de pago y el recorrido de 16 semanas. Los botones del catálogo permiten filtrar por tipo. Esa portada estática es una maqueta visual: los precios del panel no se sincronizan con GitHub Pages.

## Panel demostrativo

Abre `campus/index.html` después de entrar con la cuenta de muestra desde la portada. El modo demo guarda datos en el almacenamiento local del navegador. En **Cursos** puedes marcar un curso gratuito o introducir su precio. En **Pagos y acceso** puedes escribir un canal (por ejemplo, Yape, Plin o BCP), beneficiario, instrucciones y una ruta/URL de QR. Estos datos de demostración no se comparten ni se validan.

## Plataforma Full-Stack local

1. Instala Docker Desktop.
2. Copia `.env.example` a `.env` y cambia las claves de desarrollo.
3. En una terminal abierta dentro de la carpeta del proyecto ejecuta `docker compose up --build`.
4. Abre `http://localhost:5173`.
5. Inicia con `admin@jheyvx.edu` y la contraseña definida como `ADMIN_PASSWORD` en `.env` (en la configuración inicial local: `JheyvxDemo2026!`).
6. Usa **Crear cuenta de estudiante** para registrar un usuario nuevo. El API guarda la contraseña cifrada en MySQL.
7. Como administrador, entra a **Pagos y acceso** para guardar los datos que quieras mostrar y a **Cursos** para cambiar gratuidad/precio.

Detén Docker con `docker compose down`. Los datos MySQL se conservan en su volumen; `docker compose down -v` los borra.

## Cobros

La configuración permite indicar un canal, beneficiario, instrucciones y una ruta/URL de QR. Es un flujo de pago manual: AulaVX no consulta Yape, Plin ni bancos, no procesa tarjetas y no confirma depósitos. No agregues claves bancarias ni credenciales privadas al repositorio. Al configurar un QR, recuerda que los pagos que muestre podrán verlo quien tenga acceso a la app.

## Publicación

GitHub Pages publica únicamente archivos estáticos. El registro de cuentas y la base de datos requieren que el API y MySQL estén ejecutándose en un servidor; `docker compose` es para probar en tu computadora. Antes de usar datos reales, configura credenciales propias fuera del repositorio y HTTPS.
