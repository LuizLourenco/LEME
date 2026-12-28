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

- **Sem autocadastro:** o administrador cria o usuário com uma senha temporária, entregue em mãos; a troca é
  obrigatória no primeiro acesso (sem envio de e-mail no MVP).
- **Senha esquecida:** no MVP, redefinição só pelo administrador (ADR-005).

- **Segundo fator (opcional, preferência `2fa_admin`):** para `ADMIN`, só quando o sistema estiver na web (VPS). Código
  TOTP de aplicativo autenticador, com códigos de recuperação; sem SMS.
- **Rede local de evento:** o cookie `Secure` exige HTTPS; usar o proxy com certificado local.

## 3. Autorização

- Perfis `ADMIN`, `COORDENADOR`, `CAIXA`, `VOLUNTARIO`; permissões configuráveis (ADR-011), matriz de permissões em [DESIGN.md](DESIGN.md#26-usuários).
- Toda rota exige autenticação, exceto `/login`, recursos estáticos e `/actuator/health`.
- Regras por URL no `SecurityFilterChain` **e** por método nos services sensíveis (`@PreAuthorize`), para que a regra
  não dependa só da rota. As regras verificam a **permissão**, não o nome do perfil.
- `ADMIN` é imutável; gerenciar usuários e definir permissões não podem ser concedidos a outro perfil. Mudança de
  permissão ou preferência é registrada em log e vale já na próxima requisição.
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

**CSP:** estrita, sem `unsafe-eval`. Alpine.js no build `@alpinejs/csp` e htmx com `allowEval: false`, ambos servidos
pelo próprio sistema (ADR-012).

**Recursos aprovados com cuidado próprio**
- Importação CSV: limite de tamanho, validação linha a linha no servidor.
- XML de NF-e: parser com DTD e entidades externas **desligadas** (XXE), limite de tamanho, validações de
  [DESIGN.md](DESIGN.md#entrada-por-xml-de-nf-e-no-mvp). O XML traz e-mails e telefones: guardar só os campos
  mapeados, não o arquivo, e **nunca commitar uma nota real** (usar XML fictício nos testes).
- Exportação CSV: prefixar com `'` células que começam com `=`, `+`, `-` ou `@` (injeção de fórmula em planilha).
- Consulta por ISBN: URL fixa, só o ISBN validado é enviado, resposta tratada como dado não confiável.
- Chave PIX: alteração restrita ao `ADMIN` e registrada em log.
- Reserva: coletar só nome e um contato; apagar os dados `reserva_retencao_dias`
  (padrão 10) depois de atender, cancelar ou expirar.

## 5. Segredos e Configuração

- Nenhum segredo no repositório. Configuração por variáveis de ambiente; modelo em `.env.example` (sem valores reais).
- `.env` está no `.gitignore`.
- Senha do banco diferente por ambiente; usuário do banco da aplicação sem permissão de superusuário.
- O Flyway usa o mesmo usuário da aplicação, dono apenas do esquema dela.
- Credenciais de e-mail (SMTP) só em variáveis de ambiente.

## 6. Privacidade (LGPD)

| Dado | Titular | Finalidade | Base legal sugerida |
|---|---|---|---|
| Nome, login, e-mail | Voluntário | Acesso ao sistema e autoria das operações | Legítimo interesse / execução das atividades |
| Registros de operações | Voluntário | Auditoria e prestação de contas | Legítimo interesse / obrigação de prestação de contas |
| Nome e contato de cliente (só na reserva, versão 1.1) | Cliente | Avisar da chegada do livro | Consentimento |

- Coletar o mínimo necessário (não pedir CPF, endereço ou telefone de voluntário sem necessidade).
- Voluntário desligado: conta desativada; o nome permanece vinculado às operações pela necessidade de auditoria.

**Encarregado (DPO) e aviso de privacidade.** Nas preferências, a instituição informa nome, e-mail e telefone do
encarregado; o sistema os mostra no aviso de privacidade ligado à tela de login. A LGPD (art. 41) pede identidade e
contato divulgados; a Resolução CD/ANPD nº 2/2022 pode dispensar a indicação para agentes de pequeno porte, mas exige
ao menos um canal de contato. A instituição informa o encarregado nas preferências.

> ⚠️ **Atenção:** vínculo com organização religiosa é **dado sensível** (art. 5º, II). Os cadastros de usuários de uma
> casa espírita podem revelar isso: acesso restrito, sem exportar a lista de usuários.

Modelo do aviso (**aprovado**; os campos são preenchidos na instalação):

> A [instituição], CNPJ [número], trata seu nome, login e o registro das operações que você faz no LEME para controlar o
> acesso e prestar contas. Dúvidas e pedidos sobre seus dados: [nome do encarregado], [e-mail], [telefone].

## 7. Auditoria

- Colunas `criado_por`, `criado_em`, `atualizado_por`, `atualizado_em` em todas as tabelas (Spring Data Auditing).
- Vendas, movimentos de estoque e de caixa são imutáveis (ver [DESIGN.md](DESIGN.md)).
- Log de segurança: login com sucesso e com falha, bloqueio, troca de senha, mudança de perfil.
- Histórico consultável de operações (estoque, caixa, vendas) e de alterações de cadastros e preços com Hibernate
  Envers (ver [DESIGN.md](DESIGN.md#26-usuários)). Senha e dados de reserva ficam fora do histórico.

## 8. Infraestrutura e Backup

- HTTPS obrigatório fora da rede local (proxy reverso com certificado automático, ex.: Caddy).
- Banco não exposto à internet (só na rede interna do Docker).
- Backup diário com `pg_dump`, guardado **fora da máquina** e criptografado; retenção sugerida: 7 diários,
  4 semanais, 12 mensais.
- **Teste de restauração mensal**: backup não testado não é backup.
- Atualização de segurança do sistema operacional e da imagem Docker pelo menos mensal.
- **Backup e restauração pela interface:** só `ADMIN`; arquivo criptografado (contém dados pessoais), upload tratado
  como não confiável e restaurado só se gerado pelo próprio LEME; toda operação vai para o log.
- **Alertas** por e-mail para o endereço das preferências (falha de backup e erros graves). Queda do sistema precisa de
  um **monitor externo** ([ARCHITECTURE.md](ARCHITECTURE.md#observabilidade)): um sistema fora do ar não envia e-mail.

## 9. Relato de Vulnerabilidades

Usar o **Private vulnerability reporting** do GitHub (aba *Security* do repositório). Não abrir issue pública para
falhas de segurança.
