# Registro de Decisões de Arquitetura (ADR)

Cada decisão importante do projeto fica registrada aqui com contexto, decisão e consequências, no formato
[ADR de Michael Nygard](https://cognitect.com/blog/2011/11/15/documenting-architecture-decisions).

**Status possíveis:** `Proposta` (em discussão) · `Aceita` · `Substituída por ADR-XXX` · `Rejeitada`.

Para propor uma decisão: copie o modelo do fim do arquivo, use o próximo número e abra um Pull Request.

| ADR | Título | Status |
|---|---|---|
| 001 | Monólito modular em Spring Boot | Aceita |
| 002 | Renderização no servidor com Thymeleaf + Alpine.js | Aceita |
| 003 | PostgreSQL com migrações Flyway | Aceita |
| 004 | Estilização com Tailwind CSS | Aceita |
| 005 | Autenticação com Spring Security e sessão | Aceita |
| 006 | Implantação com Docker Compose | Aceita |
| 007 | Uma instituição por instalação no MVP | Aceita |
| 008 | Estoque como livro-razão de movimentações | Aceita |
| 009 | Licença AGPL-3.0 | Aceita |
| 010 | Separar Obra e Livro (FRBR simplificado) | Aceita |
| 011 | Permissões por perfil configuráveis | Aceita |
| 012 | htmx, CSP, Spring Modulith e PostgreSQL 17 | Aceita |
| 013 | Monitoramento e alertas | Aceita |
| 014 | Backup e restauração pela interface | Aceita |

---

## ADR-001: Monólito modular em Spring Boot

- **Status:** Aceita
- **Data:** 2026-12-14

**Contexto.** Equipe pequena e voluntária, uma instalação por instituição, volume baixo (dezenas de vendas por dia).
É preciso facilitar contribuições e manter a operação barata.

**Decisão.** Uma única aplicação Spring Boot, organizada em módulos por funcionalidade (`catalogo`, `estoque`, `pdv`,
`caixa`...), com dependências entre módulos controladas (ver [ARCHITECTURE.md](ARCHITECTURE.md)).

**Consequências.**
- (+) Um deploy, transações locais simples (venda e baixa de estoque na mesma transação), fácil de depurar.
- (+) Java/Spring é amplamente conhecido, o que facilita encontrar voluntários.
- (−) Exige disciplina para não acoplar módulos; mitigar com Spring Modulith ou ArchUnit.

---

## ADR-002: Renderização no servidor com Thymeleaf + Alpine.js

- **Status:** Aceita
- **Data:** 2026-12-14

**Contexto.** Telas são principalmente formulários e listas. Uma SPA exigiria uma segunda base de código, uma API
completa e outro ecossistema (Node, build de frontend).

**Decisão.** Thymeleaf para as páginas; Alpine.js só onde houver interatividade local (carrinho do PDV, modais).

**Consequências.**
- (+) Uma linguagem e um projeto; validação e regras ficam no servidor.
- (+) Proteção CSRF e sessão do Spring Security funcionam sem configuração extra.
- (−) Interações muito dinâmicas (PDV) exigem cuidado. **Avaliar htmx** para trocar trechos de página sem escrever
  JavaScript (pode virar uma ADR própria).

---

## ADR-003: PostgreSQL com migrações Flyway

- **Status:** Aceita
- **Data:** 2026-12-14

**Decisão.** PostgreSQL em todos os ambientes, inclusive nos testes (Testcontainers). Esquema versionado por Flyway;
o Hibernate só valida (`ddl-auto: validate`).

**Consequências.**
- (+) Banco livre, robusto, transações confiáveis para dados financeiros.
- (+) Histórico do esquema no git; qualquer instalação chega ao mesmo estado.
- (−) Testes precisam de Docker na máquina do desenvolvedor e no CI.

---

## ADR-004: Estilização com Tailwind CSS

- **Status:** Aceita
- **Data:** 2026-12-28

**Contexto.** Interface precisa ser simples e consistente; contribuidores podem não ser designers.

**Opções.**
1. **Tailwind CSS** com CLI standalone (binário sem Node) ou `frontend-maven-plugin` (instala Node no projeto) gerando o CSS.
2. **Bootstrap 5** via WebJar: zero build de CSS, componentes prontos (modal, tabela), visual mais genérico.
3. **CSS sem classes** (Pico.css): mínimo esforço, pouca flexibilidade.

**Decisão.** Tailwind CSS com **CLI standalone**, acionada pelo build do Maven por um script, sem
Node (passos em [GUIA_DEV.md](GUIA_DEV.md)). Se isso atrapalhar os contribuidores, rever com uma nova ADR.

---

## ADR-005: Autenticação com Spring Security e sessão

- **Status:** Aceita
- **Data:** 2026-12-28

**Decisão.** Login por formulário, sessão HTTP no servidor, senha com hash BCrypt (padrão do
`DelegatingPasswordEncoder`), CSRF ativo, perfis `ADMIN`, `COORDENADOR`, `CAIXA`, `VOLUNTARIO` (ADR-011). Sem JWT: a aplicação é
renderizada no servidor e não tem clientes externos.

Não há autocadastro: o administrador cria o usuário com senha temporária, trocada no primeiro acesso. No MVP, a redefinição
de senha é feita pelo administrador (sem e-mail).

Detalhes em [SECURITY.md](SECURITY.md).

---

## ADR-006: Implantação com Docker Compose

- **Status:** Aceita
- **Data:** 2026-12-28

**Decisão.** Distribuir uma imagem Docker da aplicação e um `docker-compose.yml` com app, PostgreSQL e proxy
HTTPS (Caddy). Backup diário com `pg_dump` enviado para fora da máquina.

**Ambientes.** O piloto roda numa VPS; o desenvolvimento, em máquina local (perfil `dev`). A manutenção é do
desenvolvedor do projeto; futuramente podem entrar outros contribuidores.

---

## ADR-007: Uma instituição por instalação no MVP

- **Status:** Aceita
- **Data:** 2026-12-28

**Contexto.** Federações podem querer atender vários centros numa só instalação (multi-inquilino). Isso afeta todas as
tabelas, consultas e permissões.

**Decisão.** O MVP atende **uma instituição por instalação**. Não criar `instituicao_id` agora (YAGNI);
manter os acessos ao banco concentrados nos repositories, para que a evolução futura seja localizada
(coluna discriminadora + filtro do Hibernate, ou um esquema do PostgreSQL por instituição).

**Consequências.**
- (+) Modelo e permissões muito mais simples no MVP.
- (−) Migração para multi-inquilino exigirá alterar tabelas e dados existentes.

---

## ADR-008: Estoque como livro-razão de movimentações

- **Status:** Aceita
- **Data:** 2026-12-28

**Contexto.** Falhas de estoque são o principal problema citado no PRD. Guardar só a "quantidade atual" e alterá-la
perde o histórico e impede saber por que o número mudou.

**Decisão.** Toda alteração de estoque é um registro imutável em `movimento_estoque` (entrada, venda, estorno,
ajuste de inventário, devolução ao fornecedor...), com usuário, data e documento de origem. O saldo atual é
mantido em `saldo_estoque`, atualizado na mesma transação, com bloqueio otimista. Correção se faz com novo movimento.

**Consequências.**
- (+) Auditoria completa; o saldo pode ser recalculado a qualquer momento a partir dos movimentos.
- (+) Permite custo médio e relatório de giro.
- (−) Um pouco mais de código que um campo `quantidade`.

Modelagem em [DESIGN.md](DESIGN.md).

---

## ADR-009: Licença AGPL-3.0

- **Status:** Aceita
- **Data:** 2026-12-14

**Decisão.** Código sob AGPL-3.0: quem oferecer o LEME como serviço precisa disponibilizar o código modificado.

**Consequências.**
- (+) Garante que melhorias voltem para o movimento.
- (−) Dependências precisam ser compatíveis (Apache 2.0, MIT, BSD e LGPL são; verificar antes de adicionar uma nova).

---

## ADR-010: Separar Obra e Livro (FRBR simplificado)

- **Status:** Aceita
- **Data:** 2026-12-28

**Contexto.** O mesmo texto existe em várias editoras, traduções e edições.

**Decisão.** Duas tabelas: `obra` (título, autoria, temas) e `livro` (edição com ISBN, editora, preço de capa e
estoque). Os níveis "expressão" e "item" do FRBR não viram tabelas.

**Consequências.** (+) Relatórios por obra somando edições; autoria digitada uma vez. (−) O cadastro tem um passo a
mais; importações (CSV e XML) precisam localizar ou criar a obra.

---

## ADR-011: Permissões por perfil configuráveis

- **Status:** Aceita
- **Data:** 2026-12-28

**Decisão.** Perfis fixos (`VOLUNTARIO`, `CAIXA`, `COORDENADOR`, `ADMIN`) e conjunto fixo de permissões; a
associação entre eles é editável nas preferências. `ADMIN` tem sempre todas e não é editável. A autorização no código
verifica a **permissão**, nunca o nome do perfil. Ver [DESIGN.md](DESIGN.md#26-usuários).

**Consequências.** (+) Cada casa se organiza como quiser. (−) Mais testes; mudança de permissão precisa de auditoria.

---

## ADR-012: htmx, CSP, Spring Modulith e PostgreSQL 17

- **Status:** Aceita
- **Data:** 2026-12-28

**Decisão.** htmx junto com Alpine.js (build CSP), ambos servidos pelo sistema; CSP sem `unsafe-eval`; fronteiras entre
módulos verificadas com Spring Modulith; PostgreSQL 17; Flyway com o mesmo usuário da aplicação.

**Consequências.** (+) Menos JavaScript próprio e sem dependência de CDN. (−) O build CSP do Alpine limita as expressões
nos templates.

---

## ADR-013: Monitoramento e alertas

- **Status:** Aceita
- **Data:** 2026-12-28

**Contexto.** Um sistema fora do ar não envia o próprio alerta, e o sistema roda em VPS ou em servidor local.

**Decisão.** Na VPS, monitor externo para disponibilidade e "batimento" para o backup. No servidor local, avisos
na tela e religamento automático. Sem Prometheus/Grafana. Ver [ARCHITECTURE.md](ARCHITECTURE.md#observabilidade).

**Consequências.** (+) Simples e sem custo. (−) Depende de um serviço de terceiros (ou de uma segunda máquina); queda
do servidor local não gera e-mail.

---

## ADR-014: Backup e restauração pela interface

- **Status:** Aceita
- **Data:** 2026-12-28

**Decisão.** O sistema faz e restaura backups do PostgreSQL (`pg_dump`/`pg_restore`, incluídos na imagem) pela tela do
`ADMIN`. É também o caminho para levar os dados ao servidor local de um evento e trazê-los de volta. Ver
[DESIGN.md](DESIGN.md#28-backup-e-restauração-no-mvp).

**Consequências.** (+) Sem sincronização entre bancos. (−) Só um servidor pode vender por vez; restaurar substitui tudo.

---

## Modelo

```markdown
## ADR-XXX: Título

- **Status:** Proposta
- **Data:** AAAA-MM-DD

**Contexto.** Qual problema ou força motiva a decisão.

**Opções.** Alternativas consideradas, com prós e contras.

**Decisão.** O que foi escolhido.

**Consequências.** O que fica mais fácil, o que fica mais difícil.
```
