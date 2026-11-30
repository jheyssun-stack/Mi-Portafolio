# Semana 09 · Módulo 1: Fundamentos y configuración del entorno

**Autor:** Jheyssun Breydi Vargas Taipe  
**Curso:** Taller VII: Desarrollo de Aplicaciones  
**Tipo:** Informe de estudio y manual práctico

## Propósito

Explicar los 6 temas del Módulo 1 y relacionarlos con una plataforma educativa Full-Stack. Esta guía presenta procedimientos y criterios: registra como realizadas solamente las prácticas que ejecutes y compruebes.

## Desarrollo de las actividades

### 1. Full-Stack y arquitectura cliente-servidor

Full-Stack integra interfaz, lógica del servidor y datos. El navegador envía HTTP; la API valida y aplica reglas; MySQL persiste; React presenta la respuesta JSON. Separa responsabilidades y no confíes en valores enviados por el cliente.

### 2. Instalación y configuración del JDK

Instala el JDK requerido por el curso. Define JAVA_HOME con su ruta y agrega %JAVA_HOME%\bin al Path. Abre una terminal nueva y verifica java -version y javac -version; deben corresponder a la misma instalación.

### 3. Apache NetBeans

Instala NetBeans y registra el JDK en Tools > Java Platforms. Crea un proyecto de prueba, identifica paquetes, bibliotecas y clase principal, ejecútalo y prueba un breakpoint. Si Java no aparece, revisa la ruta configurada.

### 4. Apache Maven

Maven usa pom.xml para identificar el proyecto y administrar dependencias. Verifica mvn -version; entiende groupId, artifactId, versión y propiedades. El ciclo validate, compile, test, package construye el proyecto; declara bibliotecas en pom.xml.

### 5. MySQL y MySQL Workbench

MySQL es el servidor de datos y Workbench su cliente visual. Inicia el servicio, crea una conexión local, prueba SELECT VERSION() y registra el host y puerto. Usa usuario de permisos limitados; jamás publiques contraseñas.

### 6. Node.js, npm y React

Node.js ejecuta herramientas de frontend y npm administra paquetes y scripts. Verifica node -v y npm -v; crea un proyecto React con Vite, ejecuta npm install y npm run dev. No subas node_modules ni secretos al repositorio.

## Evidencia y revisión

Prepara una infografía propia y evidencia de la práctica del Módulo 1. Usa `../infografias/guia-semana-01-infografia.svg` como resumen visual. Documenta resultados reales, no supuestos.

- [ ] Puedo explicar cada tema con mis palabras.
- [ ] Usé datos ficticios y protegí credenciales.
- [ ] Revisé errores y anoté resultados observados.
- [ ] La evidencia corresponde a las actividades solicitadas.

## Fuentes

- Guía de Actividades de Taller VII proporcionada para el portafolio.
- Documentación oficial de las herramientas mencionadas.
