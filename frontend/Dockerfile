# syntax=docker/dockerfile:1

# ---------- Build ----------
FROM node:24-alpine AS build
WORKDIR /app

# Dependencies first: cached until package-lock.json changes.
COPY package.json package-lock.json ./
RUN npm ci

COPY . .
RUN npm run build

# ---------- Runtime: unprivileged nginx (runs as non-root on port 8080) ----------
FROM nginxinc/nginx-unprivileged:1.29-alpine

# Processed by the image entrypoint with envsubst at startup.
COPY docker/default.conf.template /etc/nginx/templates/default.conf.template
COPY docker/security-headers.conf /etc/nginx/security-headers.conf
# Scripts in /docker-entrypoint.d run before nginx starts.
COPY --chmod=755 docker/40-runtime-config.sh /docker-entrypoint.d/40-runtime-config.sh
COPY --from=build --chown=nginx:nginx /app/dist/nexotracker/browser /usr/share/nginx/html

# API_UPSTREAM: where nginx proxies /api (the backend container).
# APP_API_URL: API base URL used by the browser (relative = same origin through this proxy).
ENV API_UPSTREAM=http://backend:8081 \
    APP_API_URL=/api

EXPOSE 8080

HEALTHCHECK --interval=10s --timeout=3s --retries=3 CMD wget -q -O /dev/null http://127.0.0.1:8080/healthz || exit 1
