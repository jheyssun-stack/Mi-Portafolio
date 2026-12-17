# Pagos de JHEYVX Academy

## Configuración del administrador
En el campus, entra como administrador y abre Pagos y acceso. Registra el nombre del beneficiario, los números de Yape y Plin y sus imágenes QR. Guarda los métodos. Los números y QR se mostrarán a estudiantes autenticados.

Para transferencias directas, el estudiante indica el número de operación. Verifica el abono en tu banco antes de aprobarlo en Operaciones por revisar. La aprobación habilita el curso.

## Culqi
Registra un comercio en Culqi y habilita los medios deseados. En Desarrollo obtén las claves del entorno de pruebas. Configura en el archivo .env privado del servidor CULQI_ENABLED=true, CULQI_PUBLIC_KEY y CULQI_SECRET_KEY. No publiques el archivo .env ni compartas la clave secreta por chat.

Las pruebas de Culqi no habilitan cursos ni generan cobros reales. Para producción se requieren claves live de un comercio habilitado, HTTPS y validación del flujo 3DS con el proveedor. Configura los secretos únicamente en el servidor y recrea el servicio api con Docker Compose. Prueba primero en el entorno de integración.

## Seguridad
La aplicación recibe tokens del checkout. No almacena números de tarjeta, CVV ni códigos de aprobación de Yape. Las transferencias directas requieren verificación manual. Un resultado incierto queda en revisión y debe conciliarse con el proveedor antes de repetir el cobro.

El curso SIS204 tiene un precio inicial de S/ 5.00. Puedes cambiarlo desde Cursos.