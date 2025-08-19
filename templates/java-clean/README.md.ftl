# ${artifactId!'demo-service'}

Projeto gerado automaticamente via plataforma de scaffolding.

## Stack
- Java 17
- Spring Boot 3
- Clean Architecture (mínimo, sem endpoints)

## Estrutura sugerida
```
src/main/java
  └── ${package!'com.example.demo'}/
      ├── application/        # use cases
      │   └── usecase/
      ├── domain/             # entidades e regras de negócio
      └── adapters/
          ├── inbound/        # controllers/rest, messaging, cli
          │   └── rest/
          └── outbound/       # gateways (db, http clients, etc)
```

## Como rodar
```bash
mvn spring-boot:run
```

> Este template **não cria endpoints**. Crie seus use cases (em `application/usecase`) e exponha-os via adapters inbound (ex.: `adapters/inbound/rest`).
