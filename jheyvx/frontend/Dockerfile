FROM node:22-alpine AS build
WORKDIR /app/frontend
COPY frontend/package*.json ./
RUN npm ci
COPY frontend/src ./src
COPY frontend/public ./public
COPY frontend/index.html frontend/vite.config.js ./
COPY assets /app/assets
RUN npm run build
FROM nginx:stable-alpine
COPY frontend/nginx.conf /etc/nginx/conf.d/default.conf
COPY index.html acceso.html curso.html cursos.html administracion.html docente.html estudiante.html /usr/share/nginx/html/
COPY assets/ /usr/share/nginx/html/assets/
COPY --from=build /app/frontend/dist /usr/share/nginx/html/frontend/dist
EXPOSE 80
