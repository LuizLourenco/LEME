# Arquitetura

> `⚠️ A definir` marca uma decisão em aberto; as decisões fechadas e seus motivos estão em [DECISIONS.md](DECISIONS.md).

## Visão Geral

**Monólito modular** em Spring Boot, com páginas renderizadas no servidor (Thymeleaf) e interatividade pontual com
Alpine.js. Um único artefato (`.jar` ou imagem Docker) e um banco PostgreSQL.

> ✅ **Validação:** para uma equipe pequena e voluntária, com um único cliente por instalação, o monólito modular é a
> escolha recomendada pelo mercado: um deploy, uma base de código, transações simples. Microsserviços e SPA
> (React/Angular) trariam custo de operação e de aprendizado sem benefício aqui. A organização por módulos permite
> extrair partes no futuro, se um dia for preciso.

```
Navegador (Thymeleaf + Alpine.js + Tailwind)
        │  HTTP (formulários HTML, fetch para trechos interativos)
        ▼
Spring MVC — Controllers (camada web)
        │  DTOs / formulários validados
        ▼
Services (regras de negócio, @Transactional)
        │  Entidades JPA
        ▼
Repositories (Spring Data JPA)
        │  JDBC
        ▼
PostgreSQL  ◄── Flyway (migrações versionadas)
```


## Stack

| Camada | Tecnologia | Situação |
|---|---|---|
| Linguagem | Java 25 (LTS) | ✅ definido (`pom.xml`) |
| Framework | Spring Boot 4.2 (Spring MVC) | ✅ definido |
| Views | Thymeleaf + Layout por fragmentos | ✅ definido |
| Interatividade | htmx e Alpine.js (build CSP) | ✅ definido (ADR-012) |
| Estilização | Tailwind CSS | ✅ definido, CLI standalone (ADR-004) |
| Persistência | Spring Data JPA (Hibernate) | ✅ definido |
| Histórico de alterações | Hibernate Envers (tabelas criadas por Flyway) | ⚠️ falta adicionar ao `pom.xml` |
| Banco | PostgreSQL 17 | ✅ definido (ADR-012) |
| Migrações | Flyway | ✅ definido |
| Validação | Jakarta Bean Validation | ✅ definido |
| Autenticação | Spring Security (login por formulário, sessão) | ⚠️ falta adicionar ao `pom.xml` (ADR-005) |
| Testes | JUnit 5, Spring Boot Test, Testcontainers | ⚠️ falta adicionar Testcontainers (ver [TEST_PLAN.md](TEST_PLAN.md)) |
| Build | Maven Wrapper | ✅ definido |
| Implantação | Docker Compose (app + PostgreSQL) | ✅ definido (ADR-006) |
| CI | GitHub Actions (`./mvnw verify`) | ⚠️ A criar |

> ⚠️ **Lombok:** está no projeto. Recomenda-se usar só em entidades (`@Getter`, `@Setter`) e preferir `record` do Java
> para DTOs e formulários. Evitar `@Data` em entidades JPA, porque o `equals`/`hashCode` gerado quebra com proxies
> do Hibernate e coleções preguiçosas.


## Estrutura de Pastas

Organização **por funcionalidade** (package-by-feature), não por camada técnica. Cada módulo agrupa seu controller,
service, repository, entidades e templates.

```
src/main/java/br/org/faknet/leme/
├── LemeApplication.java
├── shared/                 # código comum: entidade base, auditoria, dinheiro, exceções, util
│   ├── domain/             # BaseEntity, Dinheiro, value objects
│   ├── web/                # tratamento global de erros, layout, mensagens flash
│   └── config/             # configurações transversais (Security, Jackson, i18n)
├── usuario/                # autenticação, usuários e perfis
├── catalogo/               # obras, livros, pessoas, editoras, coleções, temas
├── estoque/                # movimentações, saldos, inventário
├── consignacao/            # consignantes, remessas, acertos (versão 1.1)
├── pdv/                    # vendas e itens de venda
├── caixa/                  # sessões de caixa, sangria, suprimento, fechamento
├── importacao/             # planilha CSV e XML de NF-e: chama os services de catálogo e estoque
├── configuracao/           # preferências e dados da instituição
├── backup/                 # backup, restauração e modo somente leitura
├── reserva/                # reservas e encomendas (versão 1.1)
├── relatorio/              # consultas de leitura para relatórios e dashboard
└── painel/                 # dashboard

Dentro de cada módulo (ex.: catalogo/):
├── Livro.java              # entidade JPA
├── LivroRepository.java    # Spring Data
├── LivroService.java       # regras de negócio, transações
├── LivroController.java    # rotas web
└── LivroForm.java          # record com validação para o formulário

src/main/resources/
├── application.yaml        # configuração comum
├── application-dev.yaml    # perfil de desenvolvimento
├── db/migration/           # V1__criar_catalogo.sql, V2__..., (Flyway)
├── templates/
│   ├── layout/             # layout base, cabeçalho, menu
│   ├── fragments/          # componentes reutilizáveis (tabela, paginação, alerta)
│   └── <modulo>/           # telas de cada módulo (catalogo/lista.html, catalogo/form.html)
├── static/                 # css compilado, js (alpine), imagens
└── messages.properties     # textos da interface (i18n)
```

> A estrutura anterior (`app/`, `components/`, `features/`, `lib/`, `types/`) era de um projeto React/Next.js e não se
> aplica a Spring + Thymeleaf. O equivalente a "components" aqui são os **fragmentos Thymeleaf**.


## Regras Arquiteturais

1. **Controllers são finos.** Recebem e validam o formulário, chamam um service e escolhem a view. Sem regra de
   negócio e sem acesso direto a repositório.
2. **Regras de negócio e transações ficam nos services.** `@Transactional` só na camada de service.
3. **Templates não acessam o banco** nem recebem entidades com relacionamentos preguiçosos; recebem DTOs ou entidades
   já carregadas (`spring.jpa.open-in-view: false`).
4. **Um módulo não acessa o repositório de outro.** Conversa pela API pública (service) do outro módulo.
   Ex.: `pdv` chama `EstoqueService.baixar(...)`, nunca `MovimentoEstoqueRepository`.
5. **Dependências entre módulos sem ciclos:** `pdv → estoque → catalogo`, `pdv → caixa`, `relatorio → (todos, só leitura)`.
6. **Esquema do banco só muda por migração Flyway.** `spring.jpa.hibernate.ddl-auto: validate`. Migração aplicada
   nunca é editada; corrige-se com uma nova.
7. **Dinheiro é `BigDecimal`** (no banco, `numeric(12,2)`), nunca `double`/`float`. Arredondamento `HALF_EVEN`.
8. **Datas e horas:** `Instant`/`OffsetDateTime` no domínio e `timestamptz` no banco; fuso da instituição só na exibição.
9. **Registros financeiros e de estoque são imutáveis.** Correção se faz com movimento de estorno, nunca com
   `UPDATE`/`DELETE` (ver [DESIGN.md](DESIGN.md)).
10. **Autorização no servidor.** Esconder um botão não é controle de acesso; toda rota é protegida pelo Spring Security.
11. **Configuração por variáveis de ambiente** (12-factor). Nenhuma senha no repositório; ver `.env.example`.

As regras 4 e 5 são verificadas por testes com **Spring Modulith** (ADR-012).


## Frontend

- Páginas completas renderizadas pelo Thymeleaf, com layout comum por fragmentos.
- Alpine.js para interatividade local: carrinho do PDV, modais, máscaras, confirmação.
- No PDV, a busca de livro chama um endpoint que devolve JSON (ou um fragmento HTML), sem recarregar a página.
- Leitor de código de barras USB funciona como teclado: o campo de busca do PDV fica sempre focado e aceita Enter.

- **htmx** troca trechos da página por fragmentos Thymeleaf do servidor; Alpine.js cuida do estado local.
- htmx e Alpine.js são arquivos versionados em `static/`, sem CDN. O CSS do Tailwind é gerado no build (ADR-004).


## Persistência

- PostgreSQL como único banco, também nos testes (Testcontainers), para evitar diferenças de comportamento com H2.
- Chaves primárias `bigint` geradas por sequência (`GenerationType.SEQUENCE`), que funcionam melhor com lote no Hibernate.
- Colunas de auditoria em todas as tabelas: `criado_em`, `criado_por`, `atualizado_em`, `atualizado_por`
  (Spring Data JPA Auditing).
- Bloqueio otimista (`@Version`) em entidades editadas por mais de uma pessoa (livro, saldo de estoque, sessão de caixa).
- Nomes de tabelas e colunas em português, `snake_case`, no singular (`livro`, `movimento_estoque`).


## Autenticação

Ver [SECURITY.md](SECURITY.md). Resumo: Spring Security com login por formulário, sessão no servidor, senha com hash
BCrypt (ou Argon2), proteção CSRF ativa e perfis `ADMIN`, `COORDENADOR`, `CAIXA` e `VOLUNTARIO` com permissões
configuráveis (ADR-011).


## Implantação

| Ambiente | Onde | Como |
|---|---|---|
| Desenvolvimento | Máquina local | Perfil `dev` ([GUIA_DEV.md](GUIA_DEV.md)) |
| Piloto | VPS | Docker Compose, perfil `prod` |

A manutenção é do desenvolvedor do projeto (ADR-006).

**Eventos sem internet:** o mesmo sistema roda num servidor local, numa rede montada no evento.

> No piloto: `Dockerfile` (ou imagem gerada por `./mvnw spring-boot:build-image`), `docker-compose.yml` com
> app e PostgreSQL, HTTPS por proxy reverso (Caddy ou Nginx) e backup diário com `pg_dump` fora da máquina.


## Observabilidade

- Spring Boot Actuator com `health` exposto (para o Docker e o monitor); demais endpoints protegidos.
- Logs estruturados no console, sem dados pessoais nem senhas.
- Tela **Situação do sistema** (`ADMIN`): banco, espaço em disco e último backup; aviso ao entrar se o backup atrasou.
- Containers com `restart: unless-stopped`, para voltar sozinhos após falha ou reinício da máquina.

**Quem avisa quando algo para** (ADR-013)

| Falha | VPS | Servidor local |
|---|---|---|
| Sistema fora do ar | Monitor externo consulta `/actuator/health` e envia e-mail | Quem está usando percebe na hora; a máquina religa o sistema sozinha |
| Backup não feito | O backup avisa um serviço de "batimento"; sem aviso no prazo, ele envia e-mail | Aviso na tela; e-mail quando houver internet |
| Disco cheio ou erros | E-mail enviado pelo sistema | Aviso na tela; e-mail quando houver internet |

Um monitor externo não alcança um servidor numa rede local, e o servidor local é desligado fora do expediente; por isso
ele não é monitorado de fora. Opções de monitor para a VPS: serviço gratuito (UptimeRobot, Healthchecks.io) ou Uptime
Kuma em **outra** máquina. Prometheus e Grafana são mais do que este porte precisa.


## Perfis de Configuração

| Perfil | Uso | Banco |
|---|---|---|
| `dev` | desenvolvimento local | PostgreSQL em Docker (ver [GUIA_DEV.md](GUIA_DEV.md); `docker-compose.yml` a criar) |
| `test` | testes automatizados | Testcontainers |
| `prod` | produção | variáveis de ambiente |
