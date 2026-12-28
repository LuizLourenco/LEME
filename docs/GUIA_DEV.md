# Guia do Desenvolvedor

Como rodar o projeto. Leia antes: [PRD](PRD.md), [ARCHITECTURE](ARCHITECTURE.md) e as convenções em
[MEMORY](MEMORY.md). A ordem das tarefas está no [TASKS](../TASKS.md).

## 1. Ferramentas

- JDK 25
- Docker (banco local e testes)
- Git. O Maven vem pelo wrapper (`./mvnw`); **Node não é necessário**.

## 2. Banco e aplicação

```bash
cp .env.example .env
```

Preencha `SPRING_DATASOURCE_PASSWORD` e `POSTGRES_PASSWORD` no `.env` (nunca o commite).

```bash
docker compose up -d
```

O Spring Boot não lê o `.env` sozinho; carregue as variáveis no terminal:

```bash
set -a; source .env; set +a
```

```bash
./mvnw spring-boot:run
```

Abra `http://localhost:8080/guia` (perfil `dev`). Até existir o login próprio (Fase 1), o usuário é `user` e a senha é
gerada a cada início e mostrada no log. No Windows, use `mvnw.cmd` e defina as variáveis na IDE.

## 3. Testes

```bash
./mvnw verify
```

Precisa do Docker ligado (Testcontainers cria o PostgreSQL); não precisa do `.env`.

## 4. Tailwind CSS (ADR-004)

O `./mvnw` chama [scripts/tailwind.sh](../scripts/tailwind.sh), que baixa a CLI standalone fixada, confere o checksum e
gera `target/classes/static/css/app.css`. A paleta está em `src/main/frontend/app.css`. Para recompilar enquanto edita
os templates:

```bash
scripts/tailwind.sh --watch
```

No Windows, o build pede o Git Bash no `PATH`; sem ele, use `-Dtailwind.skip`.

## 5. Fluxo de trabalho

Cada mudança de banco é uma migração Flyway nova. Siga as fases do [TASKS](../TASKS.md).

Branch a partir de `main`, Pull Request, `./mvnw verify` verde antes do merge. Nunca commitar `.env`, senhas ou XML de
nota fiscal real.
