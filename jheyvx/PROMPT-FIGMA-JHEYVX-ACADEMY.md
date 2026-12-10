# Encargo de diseño para Figma — JHEYVX Academy

Diseña una plataforma educativa web llamada **JHEYVX Academy**, creada por **Jheyssun Breydi Vargas Taipe** en Perú. Es un proyecto académico independiente. El sitio se abrirá desde un enlace en la actividad “Desarrollo de Apps” del portafolio, en una pestaña o página propia. No mezcles su navegación ni sus secciones con el portafolio.

## Objetivo

Presentar una academia digital clara, confiable, elegante y actual. Debe permitir descubrir cursos gratuitos y de pago, entender qué incluye cada curso y encontrar rápidamente el acceso al aula. Toma como referencia funcional Leo Academy (plataformaacademy.tech) para cubrir el recorrido completo de una academia online —portada, catálogo, detalle, acceso y campus con áreas por rol—. Diseña una identidad visual y una composición propias; no copies su marca, textos, componentes visuales, recursos ni distribución exacta. Tampoco reutilices el antiguo estilo verde/teal de AulaVX.

## Dirección visual

- Estilo editorial tecnológico, refinado y memorable; evita la plantilla genérica de cursos.
- Paleta: tinta azul casi negra como base; violeta profundo en superficies; lila eléctrico para enlaces y estados; plata fría para texto secundario; dorado champán para énfasis premium. Usa los acentos con moderación y comprueba contraste.
- Fondo oscuro con manchas de luz líquida violeta y dorada, desenfocadas y lentas. El efecto acompaña al contenido, nunca reduce la lectura. Incluye una variante sin movimiento para accesibilidad.
- Un halo discreto sigue al cursor en escritorio y resalta el área cercana. No debe dejar rastros, parpadear ni ejecutarse en pantallas táctiles o con movimiento reducido.
- Tipografía Mulish, jerarquía limpia, títulos grandes pero legibles, tarjetas con bordes suaves, líneas plateadas sutiles y buen espacio en blanco.
- No uses fotografías de stock, avatares inventados que parezcan el dueño ni ilustraciones que prometan funciones inexistentes. Puedes usar diagramas geométricos y composiciones tipográficas.

## Pantallas editables y adaptables

1. **Inicio, primera vista:** barra superior con marca, Cursos, Cómo funciona y acceso al aula; titular con propuesta educativa; botones “Explorar cursos” y “Entrar al aula”; composición visual original que sugiera aprendizaje, código y progreso. Mantén la portada enfocada, sin amontonar las secciones siguientes en la pantalla inicial.
2. **Catálogo:** buscador, filtros por área, nivel y cursos gratuitos/de pago; tarjetas con nombre, resumen, nivel, duración, cantidad de módulos, modalidad y llamada a ver detalles.
3. **Detalle de curso:** objetivo, requisitos, resultados de aprendizaje, temario por módulos, modalidad, duración, precio identificable como real solo si el sistema está configurado y botón de inscripción.
4. **Acceso/registro:** formularios claros y estados de validación; opciones Google y Facebook presentadas como disponibles únicamente cuando OAuth esté configurado; no finjas que un registro funciona si el backend está desconectado.
5. **Aula virtual:** navegación lateral sencilla, curso activo, módulos, progreso y estados de vacío/carga/error.
6. **Administración de muestra:** editor de cursos, categorías, precios y contenido con previsualización. Datos de demostración claramente señalados.
7. **Métodos de pago de demostración:** mostrar Yape, Plin, transferencia BCP y tarjeta como opciones visuales configurables. No pedir, guardar ni mostrar números de tarjeta, CVV, contraseñas, códigos de seguridad o información bancaria personal. Todo cobro real debe pasar por un proveedor seguro y por una cuenta administrada de forma adecuada.

## Información académica

La guía de Taller VII pide informes o manuales de ocho módulos: (1) entorno Full Stack y herramientas; (2) modelo relacional y MySQL; (3) Java y Maven; (4) backend con Spring Boot, MVC, JPA, REST, CRUD y validaciones; (5) frontend con React; (6) integración React/API y CRUD; (7) Spring Security, JWT, roles y protección de rutas; y (8) pruebas, artefactos, Docker, despliegue, manual y código fuente. Representa estos temas como rutas de ejemplo y evita asegurar que ya existen clases o matrículas reales si son solo una maqueta.

## Estructura funcional de referencia (reinterpretada)

- **Inicio público:** carrusel accesible, propuesta de valor, cursos destacados, categorías, métricas reales o marcadas como muestra y pasos para comenzar. Mantén una primera vista despejada con botones para explorar cursos y entrar al aula.
- **Catálogo y ficha:** búsqueda, filtros por categoría, nivel, precio y orden; ficha con descripción, resultados, requisitos, módulos y modalidad.
- **Acceso:** registro, inicio, verificación y recuperación solo como funciones disponibles cuando el backend esté configurado. Google y Facebook deben indicar configuración pendiente si OAuth no está listo.
- **Campus de estudiante:** cursos inscritos, progreso, evaluaciones, insignias y certificados, con estados vacíos, cargando y error.
- **Campus de instructor:** edición de cursos y lecciones, evaluaciones, estudiantes y resumen de actividad.
- **Administración:** usuarios/roles, cursos, categorías, inscripciones, pagos registrados, certificados, insignias, reseñas, anuncios y notificaciones. Usa datos ficticios y etiquetas de demostración hasta conectar backend real.
- **Verificación pública:** consulta de certificado con estados válido/no encontrado, sin exponer datos sensibles.
- **Lenguaje visual propio:** superficies tinta y violeta, plata fría, acento champán, Mulish, halo sutil del cursor y fondo líquido lento. Respeta teclado, contraste y `prefers-reduced-motion`.

## Entregables en Figma

- Componentes reutilizables para navegación, botones, tarjetas de curso, filtros, campos, etiquetas de precio y filas de módulos.
- Variables de color y estilos de texto con nombres ordenados.
- Frames separados de escritorio y móvil; indica claramente estados interactivos y accesibilidad.
- Usa textos en español y la identidad JHEYVX Academy. No copies el diseño de Leo Academy.

El resultado debe parecer una academia educativa real y coherente, ser fácil de recorrer y priorizar legibilidad, confianza y claridad sobre efectos decorativos.
