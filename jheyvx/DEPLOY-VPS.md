# JHEYVX Academy en una máquina virtual

El despliegue usa Ubuntu 24.04, Docker Compose, MySQL 8.4, Java 17, Nginx y Caddy. Para una máquina de 2 GB se recomienda compilar en el equipo de desarrollo.

## Desde el código fuente

1. Asigna un nombre DNS al servidor. Permite HTTP y HTTPS. Para SSH usa una clave y limita el origen a la dirección del administrador. Mantén MySQL y la API en la red interna.
2. En Ubuntu ejecuta `bash deploy-vps.sh tu.dominio` desde la carpeta del proyecto. Si falta .env, se crea con valores aleatorios y permisos de propietario. Revisa ADMIN_EMAIL antes de la primera ejecución. Para actualizar, conserva el mismo directorio y el mismo .env.
3. En un servidor con memoria limitada compila en local. En backend ejecuta `mvn package` y copia el JAR generado a backend/app.jar en el servidor. En frontend ejecuta `npm ci` y `npm run build`. Incluye frontend/dist en el servidor. El script detecta los dos artefactos y usa docker-compose.prebuilt.yml.
4. Comprueba `https://tu.dominio/api/catalog` y el registro en `/frontend/dist/index.html?registro=1`. Verifica con `sudo docker compose --profile vps ps`. Para los datos conserva el volumen mysql-data. Antes de actualizar haz una copia de seguridad de MySQL y guarda el .env fuera del repositorio.
5. Si cambia la IP pública, actualiza el DNS, las tres referencias de dominio del archivo .env, el destino de los enlaces del portafolio y las credenciales de inicio social. Cuando se usa un subdominio que incluye la IP hay que cambiar también ese nombre. Un nombre de dominio propio es preferible para producción.

## Acceso por proveedor

El acceso de estudiante por correo funciona sin servicios sociales. Para el administrador crea un cliente web en Google Cloud con retorno https://tu.dominio/login/oauth2/code/google. Define GOOGLE_CLIENT_ID y GOOGLE_CLIENT_SECRET en .env. La cuenta verificada debe coincidir con ADMIN_EMAIL. En Meta configura el retorno https://tu.dominio/login/oauth2/code/facebook y define FACEBOOK_CLIENT_ID y FACEBOOK_CLIENT_SECRET. Comprueba que META_GRAPH_VERSION sea válida para tu aplicación. Reinicia con el script del paso 2. No guardes secretos en el navegador, en Git ni en capturas.

## Costos

Revisa el saldo y la fecha límite en la página de facturación de tu proveedor. Los recursos que siguen aprovisionados consumen crédito. Conserva una copia de la base antes de que termine la oferta. La plataforma no contrata servicios ni actualiza la suscripción.
