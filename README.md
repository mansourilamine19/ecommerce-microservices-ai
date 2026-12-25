# ecommerce-microservices-ai — squelette e-commerce microservices + agent IA

Java 21 · Spring Boot 3.5.16 · Spring Cloud 2025.0.3 · Spring AI 1.1.8 (Claude + MCP) · Angular 21 · PostgreSQL · Kafka

```
frontend (Angular 21, nginx)  ──/api──►  api-gateway :8080  (JWT, X-User-Id)
                                            ├─► user-service    :8081  inscription / login (émet le JWT)
                                            ├─► product-service :8082  catalogue  + serveur MCP (/mcp)
                                            ├─► stock-service   :8083  stock      + serveur MCP (/mcp)
                                            ├─► order-service   :8084  commandes  (saga Kafka)
                                            └─► ai-agent-service:8085  ChatClient Claude + client MCP
Kafka : order.created ─► stock-service ─► stock.reservation-result ─► order-service
```

## Démarrer

```bash
cp .env.example .env        # renseigner ANTHROPIC_API_KEY et JWT_SECRET
docker compose up --build
```
Front : http://localhost:4200 — créer un compte, puis ouvrir « 💬 Assistant ».

### En local (sans Docker pour les services)
```bash
docker compose up -d postgres kafka
cd backend && mvn -pl product-service spring-boot:run      # idem pour chaque service
cd frontend && npm install && npm start                     # proxy /api -> :8080
```
Ordre conseillé : product, stock, order, user, ai-agent (le client MCP se connecte au démarrage), gateway.

## Structure
```
backend/
  common/            événements Kafka partagés (records)
  api-gateway/       Spring Cloud Gateway (WebFlux) + validation JWT
  user-service/      JPA, BCrypt, émission JWT HS256
  product-service/   REST + @Tool exposés en MCP (search_products, get_product)
  stock-service/     REST + MCP (check_availability) + consommateur Kafka
  order-service/     REST + producteur/consommateur Kafka
  ai-agent-service/  Spring AI : ChatClient, prompt système, mémoire, outils MCP + locaux
frontend/            Angular 21 standalone, signals, lazy routes, panneau chat
infra/               init PostgreSQL (une base par service)
```

## Tester l'agent via curl
```bash
TOKEN=$(curl -s localhost:8080/api/auth/login -H 'Content-Type: application/json' \
  -d '{"email":"a@b.fr","password":"motdepasse"}' | jq -r .accessToken)
curl localhost:8080/api/ai/chat -H "Authorization: Bearer $TOKEN" -H 'Content-Type: application/json' \
  -d '{"conversationId":"demo","message":"Je cherche un casque sans fil en stock"}'
```

## À faire pour passer en production
Voir la doc d'architecture (section « Feuille de route »). En bref : Flyway, rôles ADMIN,
Outbox, Resilience4j, Testcontainers, observabilité, mémoire de chat persistante,
garde-fous LLM (budget de tokens, évaluation des prompts), et migration Spring Boot 4.
