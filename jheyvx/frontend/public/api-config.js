// Same-origin requests are proxied to Spring Boot by Nginx.
// Do not put passwords, JWT secrets or OAuth client secrets in this public file.
window.JHEYVX_CONFIG = window.JHEYVX_CONFIG || {};
window.JHEYVX_CONFIG.apiBaseUrl = window.JHEYVX_CONFIG.apiBaseUrl || '';

// Mantener los inicios de sesión y las cookies bajo el dominio del aula.
if(location.hostname === "jheyssun-stack.github.io"){
  location.replace("https://jheyvx.3-22-70-180.sslip.io/frontend/dist/index.html"+location.search);
}
