# Biblioteca API

CRUD de livros em Spring Boot com PostgreSQL.

## Requisitos
Java 21, Maven 3.9+ e Docker com Docker Compose.

## Executar
1. Copie `.env.example` para `.env` e defina a senha.
2. `mvn clean package`
3. `docker compose up -d --build`

A API fica em `http://localhost:8080`.

## Variáveis
| Variável | Uso |
|----------|-----|
| `DB_NAME`, `DB_USER`, `DB_PASSWORD` | Lidas pelo Docker Compose no `.env` |
| `DB_URL`, `DB_USER`, `DB_PASSWORD` | Necessárias para rodar o JAR fora do Docker |

## Endpoints
| Método | Rota | Resposta |
|--------|------|----------|
| POST | `/livros` | 201, 400 ou 409 |
| GET | `/livros` | 200 |
| GET | `/livros/{id}` | 200 ou 404 |
| PUT | `/livros/{id}` | 200, 400 ou 404 |
| DELETE | `/livros/{id}` | 204 ou 404 |
| GET | `/actuator/health` | 200 |

## Testes
`mvn test` (não precisa de banco).
