# Guia do Desenvolvedor

Como começar quando o desenvolvimento iniciar. Leia antes: [PRD](PRD.md), [ARCHITECTURE](ARCHITECTURE.md) e as
convenções em [MEMORY](MEMORY.md). A ordem das tarefas está no [TASKS](../TASKS.md).

> Estes passos ainda **não foram executados** neste projeto. Ajuste o guia ao encontrar diferenças.

## 1. Ferramentas

- JDK 25
- Docker (banco local e testes)
- Git. O Maven vem pelo wrapper (`./mvnw`); **Node não é necessário**.

## 2. Banco e aplicação

Enquanto não houver `docker-compose.yml`, suba o PostgreSQL direto:

```bash
cp .env.example .env
```

Preencha as senhas no `.env` (nunca o commite) e carregue as variáveis no terminal. O Spring Boot não lê o arquivo
sozinho.

```bash
set -a; source .env; set +a
```

```bash
docker run -d --name leme-db -p 127.0.0.1:5432:5432 -e POSTGRES_DB -e POSTGRES_USER -e POSTGRES_PASSWORD -v leme-pg:/var/lib/postgresql/data postgres:17
```

```bash
./mvnw spring-boot:run
```

No Windows, use `mvnw.cmd` e defina as variáveis na IDE.

## 3. Tailwind CSS (ADR-004)

Faça junto com o layout base (Fase 0). Usa a CLI standalone da versão 4.

**a)** Baixe o executável do seu sistema nas
[releases oficiais](https://github.com/tailwindlabs/tailwindcss/releases) (referência: `v4.3.5`). Fixe a versão e
confira o checksum da release antes de executar.

```bash
mkdir -p .tools && curl -fL -o .tools/tailwindcss https://github.com/tailwindlabs/tailwindcss/releases/download/v4.3.5/tailwindcss-linux-x64 && chmod +x .tools/tailwindcss
```

**b)** Adicione ao `.gitignore`: `.tools/` e `src/main/resources/static/css/app.css` (arquivo gerado).

**c)** Crie `src/main/frontend/app.css` com a paleta do [DESIGN](DESIGN.md#identidade-visual-paleta-papel--tinta):

```css
@import "tailwindcss" source(none);
@source "../resources/templates";

@theme {
  --color-papel: #F9F8F6;
  --color-primaria: #1E3A5F;
  --color-secundaria: #C86D51;
  --color-texto: #22252A;
  --color-texto-suave: #5C6470;
  --color-linho: #E2DFD9;
  --color-sucesso: #2E7D32;
  --color-alerta: #D97706;
  --color-erro: #C62828;
  --color-info: #0284C7;
  /* texto pequeno sobre fundo claro */
  --color-link: #A8543A;
  --color-alerta-texto: #B45309;
  --color-info-texto: #0369A1;
}
```

Isso gera classes como `bg-primaria` e `text-texto-suave`. Para texto pequeno, use `text-link`, `text-alerta-texto` e `text-info-texto`.

**d)** Durante o desenvolvimento, deixe rodando em outro terminal:

```bash
.tools/tailwindcss -i src/main/frontend/app.css -o src/main/resources/static/css/app.css --watch
```

**e)** Para o build, crie um script que baixa a versão fixada (conforme o sistema), confere o checksum e roda com
`--minify`; chame-o na fase `generate-resources` do Maven (ex.: `exec-maven-plugin`). Assim o CI e a imagem Docker
geram o CSS sozinhos.

## 4. Primeiros passos no código

1. Fazer o `contextLoads` passar com Testcontainers ([TEST_PLAN](TEST_PLAN.md)).
2. Criar o `docker-compose.yml` de desenvolvimento e o CI com `./mvnw verify`.
3. Layout base e guia de componentes em `templates/layout` e `templates/fragments`.
4. Seguir as fases do [TASKS](../TASKS.md). Cada mudança de banco é uma migração Flyway nova.

## 5. Fluxo de trabalho

Branch a partir de `main`, Pull Request, `./mvnw verify` verde antes do merge. Nunca commitar `.env`, senhas ou XML de
nota fiscal real.
