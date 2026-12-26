# Segurança

> `⚠️ A definir` marca uma decisão em aberto. Referências: [OWASP Top 10](https://owasp.org/Top10/) e
> [OWASP ASVS](https://owasp.org/www-project-application-security-verification-standard/) nível 1.

## 1. Contexto de Risco

O LEME movimenta **dinheiro** (caixa, vendas) e guarda **dados pessoais** de voluntários. Os riscos mais prováveis
numa livraria de casa espírita não são ataques sofisticados, e sim:

| Risco | Exemplo | Mitigação principal |
|---|---|---|
| Senha fraca ou compartilhada | Todos os voluntários usam o mesmo login | Um usuário por pessoa; política de senha; sessão expira |
| Erro ou desvio no caixa | Venda cancelada após o fechamento para ajustar valores | Registros imutáveis, auditoria, perfis |
| Computador compartilhado | Voluntário esquece a sessão aberta no balcão | Expiração por inatividade, botão "Sair" visível |
| Perda de dados | Disco da máquina falha | Backup diário fora da máquina, com teste de restauração |
| Sistema exposto na internet | Instalação em VPS sem HTTPS | HTTPS obrigatório, cabeçalhos de segurança, atualizações |

## 2. Autenticação

- Spring Security com **login por formulário** e **sessão no servidor** (ADR-005).
- Senha com hash **BCrypt** via `PasswordEncoderFactories.createDelegatingPasswordEncoder()`, o que permite migrar
  para Argon2 depois sem invalidar senhas.
- Política de senha (alinhada ao NIST SP 800-63B): **mínimo 8 caracteres**, sem regras de composição obrigatória,
  bloqueio das senhas mais comuns; sem expiração periódica forçada.
- **Limite de tentativas:** após 5 falhas seguidas, bloqueio temporário de 15 minutos por login.
- Sessão: expira após **30 minutos de inatividade** (configurável); novo ID de sessão a cada login (proteção contra
  fixação, padrão do Spring Security); cookie `HttpOnly`, `Secure` e `SameSite=Lax`.
- Mensagem de erro de login genérica ("usuário ou senha inválidos"), sem revelar qual dos dois está errado.
- **Primeiro acesso:** o administrador inicial é criado na instalação com senha definida por variável de ambiente ou
  gerada e exibida uma vez no log; troca obrigatória no primeiro login.

> ⚠️ **A definir:**
> - Autocadastro aberto ou convite pelo administrador. **Recomendado: convite** (o administrador cria o usuário e
>   ele define a senha no primeiro acesso). Autocadastro aberto permitiria a qualquer pessoa criar acesso a um
>   sistema financeiro.
> - Recuperação de senha por e-mail (exige SMTP e token de uso único com validade curta) ou só redefinição pelo
>   administrador. Sugestão para o MVP: só pelo administrador.
> - Autenticação em dois fatores para `ADMIN`: desejável após o MVP.

## 3. Autorização

- Perfis `ADMIN`, `COORDENADOR`, `VOLUNTARIO`; matriz de permissões em [DESIGN.md](DESIGN.md#26-usuários).
- Toda rota exige autenticação, exceto `/login`, recursos estáticos e `/actuator/health`.
- Regras por URL no `SecurityFilterChain` **e** por método nos services sensíveis (`@PreAuthorize`), para que a regra
  não dependa só da rota.
- Negar por padrão: rota nova sem regra explícita exige pelo menos autenticação.
- Operações sensíveis (cancelar venda, ajuste de inventário, sangria) registram quem executou.

## 4. Proteções da Aplicação Web

| Ameaça (OWASP) | Proteção |
|---|---|
| Injeção de SQL | Spring Data JPA com parâmetros; proibido concatenar strings em consultas (`@Query` com `:parametro`) |
| XSS | Thymeleaf escapa por padrão (`th:text`); **proibido `th:utext`** com dado do usuário; no Alpine.js usar `x-text`, nunca `x-html` com dado do usuário |
| CSRF | Ativo (padrão do Spring Security); Thymeleaf inclui o token nos formulários; requisições `fetch` enviam o cabeçalho `X-CSRF-TOKEN` |
| Controle de acesso | Seção 3; testes automatizados para cada perfil ([TEST_PLAN.md](TEST_PLAN.md)) |
| Atribuição em massa | Formulários são `record`s próprios, nunca a entidade JPA diretamente no `@ModelAttribute` |
| Dados sensíveis expostos | Páginas de erro sem stack trace (`server.error.include-stacktrace: never`); logs sem senhas nem dados pessoais |
| Componentes vulneráveis | Dependabot no GitHub; atualizar o Spring Boot a cada versão de correção |
| Configuração insegura | Actuator só com `health` público; cabeçalhos de segurança do Spring Security (CSP, `X-Content-Type-Options`, `X-Frame-Options`) |

> ⚠️ **A definir:** política CSP (Content-Security-Policy). Alpine.js na versão padrão usa `eval`; com CSP estrita
> é preciso o build `@alpinejs/csp`. Decidir junto com a forma de servir o Alpine (ver [ARCHITECTURE.md](ARCHITECTURE.md)).

**Recursos aprovados com cuidado próprio**
- Importação CSV: limite de tamanho, validação linha a linha no servidor.
- Exportação CSV: prefixar com `'` células que começam com `=`, `+`, `-` ou `@` (injeção de fórmula em planilha).
- Consulta por ISBN: URL fixa, só o ISBN validado é enviado, resposta tratada como dado não confiável.
- Chave PIX: alteração restrita ao `ADMIN` e registrada em log.
- Reserva: coletar só nome e um contato; apagar os dados após atender ou cancelar
  (⚠️ **A definir:** prazo de retenção).

## 5. Segredos e Configuração

- Nenhum segredo no repositório. Configuração por variáveis de ambiente; modelo em `.env.example` (sem valores reais).
- `.env` está no `.gitignore`.
- Senha do banco diferente por ambiente; usuário do banco da aplicação sem permissão de superusuário.
- ⚠️ **A definir:** o Flyway roda com o mesmo usuário da aplicação ou com um usuário de migração separado.
  Sugestão: mesmo usuário no MVP, dono apenas do esquema da aplicação.

## 6. Privacidade (LGPD)

| Dado | Titular | Finalidade | Base legal sugerida |
|---|---|---|---|
| Nome, login, e-mail | Voluntário | Acesso ao sistema e autoria das operações | Legítimo interesse / execução das atividades |
| Registros de operações | Voluntário | Auditoria e prestação de contas | Legítimo interesse / obrigação de prestação de contas |
| Nome e contato de cliente (só na reserva, versão 1.1) | Cliente | Avisar da chegada do livro | Consentimento |

- Coletar o mínimo necessário (não pedir CPF, endereço ou telefone de voluntário sem necessidade).
- Voluntário desligado: conta desativada; o nome permanece vinculado às operações pela necessidade de auditoria.

> ⚠️ **A definir com a diretoria:** quem é o **controlador** dos dados (a instituição) e o **encarregado** (contato
> para pedidos dos titulares); texto curto de aviso de privacidade na tela de login.

## 7. Auditoria

- Colunas `criado_por`, `criado_em`, `atualizado_por`, `atualizado_em` em todas as tabelas (Spring Data Auditing).
- Vendas, movimentos de estoque e de caixa são imutáveis (ver [DESIGN.md](DESIGN.md)).
- Log de segurança: login com sucesso e com falha, bloqueio, troca de senha, mudança de perfil.
- ⚠️ **A definir:** histórico de alterações de cadastro (quem mudou o preço do livro e quando). Opção pronta:
  Hibernate Envers. Sugestão: só para `livro` e `usuario` no MVP.

## 8. Infraestrutura e Backup

- HTTPS obrigatório fora da rede local (proxy reverso com certificado automático, ex.: Caddy).
- Banco não exposto à internet (só na rede interna do Docker).
- Backup diário com `pg_dump`, guardado **fora da máquina** e criptografado; retenção sugerida: 7 diários,
  4 semanais, 12 mensais.
- **Teste de restauração mensal**: backup não testado não é backup.
- Atualização de segurança do sistema operacional e da imagem Docker pelo menos mensal.

## 9. Relato de Vulnerabilidades

> ⚠️ **A definir:** canal para relatar falhas de segurança sem expô-las publicamente (e-mail do projeto ou
> "Private vulnerability reporting" do GitHub). Recomenda-se ativar o recurso do GitHub e citar neste arquivo.
