# NexoTracker

Estadísticas de League of Legends: perfil de invocador con rango y maestrías, historial y detalle de
partidas, partida en vivo, rankings por servidor y estadísticas de campeones calculadas con las
partidas guardadas. Los datos vienen de la API de Riot Games y se guardan en MySQL para respetar sus
límites de uso.

## Tecnologías

| Parte | Tecnología |
|---|---|
| Backend | Java 25, Spring Boot 4.2, Spring Data JPA, Flyway, MapStruct, Caffeine, springdoc-openapi |
| Base de datos | MySQL 8.4 |
| Frontend | Angular 22, Tailwind CSS 4, Vitest |
| Infraestructura | Docker Compose, nginx, GitHub Actions |

## Requisitos

- Una API key de Riot Games: <https://developer.riotgames.com> (las de desarrollo caducan cada 24 h).
- Docker con Compose v2 para levantar todo el stack.
- Para desarrollo local: JDK 25+, Node.js 22.12+ y npm.

## Ejecución con Docker

```bash
cp .env.example .env   # y completa RIOT_API_KEY
docker compose up --build
```

| URL | Qué es |
|---|---|
| http://localhost:8080 | Aplicación |
| http://localhost:8081/actuator/health | Salud del backend |

## Desarrollo local

```bash
docker compose up -d db                 # MySQL

cd backend && ./mvnw spring-boot:run    # API en http://localhost:8081 (perfil dev, lee ../.env)

cd frontend && npm install && npm start # http://localhost:4200, con proxy de /api al backend
```

Swagger UI: http://localhost:8081/swagger-ui.html

## Configuración

Todas las variables están en [`.env.example`](.env.example). La única obligatoria es `RIOT_API_KEY`;
el resto tiene valores por defecto para desarrollo. El archivo `.env` está ignorado por Git.

## Pruebas

```bash
cd backend && ./mvnw verify        # unitarias, slices web/JPA e integración (H2 en modo MySQL)
cd frontend && npm run test:ci     # Vitest con cobertura
cd frontend && npm run lint
```

## Estructura

```
backend/   Spring Boot: un paquete por funcionalidad (summoner, match, ranking, livegame, champion,
           status) más common, security y riot (cliente de la API de Riot)
frontend/  Angular: core (layout, http, tema, Data Dragon), shared (UI, modelos) y features (una por página)
```

Para una funcionalidad nueva: en el backend, un paquete con controller, service, repository, entidad
y `dto/`, más su migración en `db/migration`; en el frontend, una carpeta en `features/` con la
página, sus componentes y su servicio en `data/`, y la ruta en `app.routes.ts`.

NexoTracker no está avalado por Riot Games.
