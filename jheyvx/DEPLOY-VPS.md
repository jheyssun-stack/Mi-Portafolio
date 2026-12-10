# Desplegar JHEYVX Academy en una VPS

La carpeta usa Docker Compose para ejecutar la web, la API Spring Boot y MySQL. Caddy termina HTTPS y renueva los certificados. En la VPS los puertos de la base de datos y del API quedan dentro de la red privada de Docker.

## VPS gratuita sugerida

Oracle Cloud ofrece hasta 2 OCPU y 12 GB mensuales de Ampere A1 Always Free, suficiente para esta app pequeña. La capacidad puede faltar en algunas regiones y Oracle puede recuperar instancias que permanezcan inactivas. Para crear la cuenta solicita una tarjeta de crédito o débito válida para verificar identidad; puede aparecer una retención temporal. Oracle indica que no cobra mientras se usen únicamente recursos Always Free. Consulta sus [recursos gratuitos](https://docs.oracle.com/en-us/iaas/Content/FreeTier/freetier_topic-Always_Free_Resources.htm) y [FAQ de facturación y verificación](https://www.oracle.com/cloud/free/faq/). Si no tienes una tarjeta válida, no hay que intentar evadir esa comprobación: necesitaremos otro VPS cuyo alta acepte tu método de registro.

1. Crea tu propia cuenta de Oracle Cloud con tus datos reales. Selecciona la región disponible más cercana y revisa que la forma de la instancia diga **Always Free Eligible**.
2. En PowerShell crea una clave SSH con `ssh-keygen -t ed25519 -C jheyvx-vps`. Acepta la ruta sugerida y usa una frase de contraseña. Conserva el archivo privado `id_ed25519` en tu laptop; al panel de Oracle carga solo `id_ed25519.pub`. Nunca compartas la clave privada.
3. Crea una instancia **VM.Standard.A1.Flex** con Ubuntu ARM y 1 OCPU / 6 GB. Configura una IP pública y conserva la llave SSH.
4. En la red virtual de Oracle permite TCP 22 (solo desde tu IP, si puedes), TCP 80 y TCP 443. No abras 3306 ni 8080. Caddy necesita los puertos 80 y 443 accesibles desde Internet para HTTPS.
5. Registra un subdominio gratuito, por ejemplo con DuckDNS, y apunta su registro A a la IP pública de la instancia. Espera a que el nombre resuelva antes de iniciar Caddy.
6. Desde PowerShell conéctate usando `ssh -i "$env:USERPROFILE\.ssh\id_ed25519" ubuntu@IP_PUBLICA`. Sustituye `IP_PUBLICA` por la dirección que muestra Oracle. Instala Docker Engine y Compose Plugin con la [guía oficial de Docker para Ubuntu](https://docs.docker.com/engine/install/ubuntu/) y Git.
7. En el servidor clona el repositorio privado/público que contiene la academia y entra a la carpeta `jheyvx`:

   ```sh
   git clone https://github.com/jheyssun-stack/Mi-Portafolio.git
   cd Mi-Portafolio/jheyvx
   cp .env.vps.example .env
   nano .env
   ```

   Cambia `ACADEMY_DOMAIN`, `FRONTEND_ORIGIN` y `FRONTEND_RETURN_URL` por el subdominio que registraste. Sustituye las tres claves de ejemplo de MySQL y JWT por valores secretos largos. Deja `ADMIN_EMAIL=jheyssun@gmail.com`. No publiques ni envíes el `.env`.
8. Inicia la app con `docker compose --profile vps up -d --build`. Caddy obtendrá el certificado HTTPS cuando el DNS ya apunte al servidor y los puertos 80/443 estén abiertos. Espera unos minutos y abre `https://TU-DOMINIO`.

## Google y Facebook

En Google Cloud Console y Meta for Developers crea las credenciales OAuth de JHEYVX Academy. En cada proveedor registra como URI de retorno `https://TU-DOMINIO/login/oauth2/code/google` o `https://TU-DOMINIO/login/oauth2/code/facebook`. Agrega los IDs y secretos únicamente al `.env` del servidor y aplica los cambios con `docker compose --profile vps up -d --force-recreate api`.

La cuenta administradora permitida es `jheyssun@gmail.com` y debe iniciar con Google. Las altas por contraseña, Google y Facebook crean estudiantes. No hay opción pública para escoger rol de administrador.

## Abrir el aula desde el portafolio

Después de elegir el subdominio, cambia en `acceso.html` los enlaces para que **Crear cuenta** vaya a `https://TU-DOMINIO/?registro=1` y **Entrar** a `https://TU-DOMINIO/`; publica luego el portafolio. La web de la VPS sirve React y la API desde el mismo dominio, por lo que no depende de cookies entre sitios.

Comandos útiles dentro de `jheyvx`:

```sh
docker compose --profile vps ps
docker compose --profile vps logs -f api web caddy
docker compose --profile vps up -d --build
```

Los datos de MySQL persisten en el volumen `mysql-data`. No ejecutes `docker compose down -v` si quieres conservarlos.
