# Plano de Testes

> `⚠️ A definir` marca uma decisão em aberto.

## 1. Estratégia

Pirâmide de testes: muitos testes rápidos de regra de negócio, alguns de integração com banco real e poucos de ponta
a ponta cobrindo os critérios de sucesso do [PRD](PRD.md).

| Nível | O que testa | Ferramenta | Quando roda |
|---|---|---|---|
| Unitário | Regras de domínio sem Spring: cálculo de total, troco, custo médio, validação de ISBN, fechamento de caixa | JUnit 5, AssertJ | Sempre (`./mvnw test`) |
| Repositório | Consultas, restrições do banco, migrações Flyway | `@DataJpaTest` + Testcontainers (PostgreSQL) | Sempre |
| Web | Rotas, validação de formulário, permissões por perfil, CSRF | `@WebMvcTest` + `spring-security-test` | Sempre |
| Integração | Fluxos completos com Spring inteiro e banco real (venda → estoque → caixa) | `@SpringBootTest` + Testcontainers | Sempre (`./mvnw verify`) |
| Ponta a ponta | Os 8 critérios de sucesso no navegador | Playwright for Java | Antes de cada versão |
| Arquitetura | Dependências entre módulos (sem ciclos, sem acesso a repositório de outro módulo) | Spring Modulith ou ArchUnit | Sempre |
| Manual / aceitação | Usabilidade com voluntários reais | Roteiro (seção 5) | Antes de cada versão do piloto |

> ✅ **Validação:** usar **PostgreSQL real via Testcontainers** em vez de H2 é a prática recomendada pelo próprio
> Spring Boot (`@ServiceConnection`): índices parciais, `timestamptz` e `numeric` se comportam igual à produção.

## 2. Situação Atual e Ajustes Necessários

- O único teste (`LemeApplicationTests.contextLoads`) **deve falhar hoje**: JPA e Flyway estão no `pom.xml` e não há
  banco configurado.
- Para corrigir: adicionar ao `pom.xml` `spring-boot-testcontainers` e o módulo PostgreSQL do Testcontainers (escopo
  `test`), e uma classe de configuração de teste com `@ServiceConnection PostgreSQLContainer`.
- Adicionar `spring-security-test` quando o Spring Security entrar.
- Exige Docker na máquina do desenvolvedor e no CI (o GitHub Actions `ubuntu-latest` já tem).

## 3. Metas de Qualidade

- `./mvnw verify` verde é condição para merge (GitHub Actions em todo Pull Request).
- Cobertura: **sem meta numérica global**; exigir testes para toda regra de negócio de dinheiro e estoque e para
  toda regra de permissão. JaCoCo mede a cobertura só como informação.
- Bug corrigido ganha um teste que o reproduz.
- Testes independentes da ordem e da data/hora atual (injetar `Clock` nos services que usam horário).

## 4. Casos de Teste Prioritários

### Catálogo
- [ ] Cadastra livro com obra, título, editora e preço de capa; rejeita sem esses campos
- [ ] Valida ISBN-10 e ISBN-13 (dígito verificador) e converte ISBN-10 para ISBN-13
- [ ] Rejeita ISBN duplicado
- [ ] Livro com autor espiritual e médium aparece na busca pelos dois nomes
- [ ] Livro com movimentação não pode ser excluído, só desativado; desativado não aparece no PDV

### Estoque
- [ ] Entrada confirmada gera um movimento por item e atualiza o saldo
- [ ] Entrada em rascunho não altera saldo
- [ ] Custo médio ponderado correto após duas entradas com custos diferentes
- [ ] Saldo recalculado a partir dos movimentos é igual ao saldo materializado
- [ ] Ajuste de inventário sem motivo é rejeitado; voluntário não consegue ajustar
- [ ] Duas vendas simultâneas do último exemplar: uma conclui, a outra recebe conflito (bloqueio otimista)

### PDV
- [ ] Não é possível vender sem sessão de caixa aberta
- [ ] Venda finalizada baixa o estoque de todos os itens na mesma transação
- [ ] Falha em qualquer item desfaz a venda inteira (nada gravado, estoque intacto)
- [ ] Total calculado no servidor ignora total adulterado enviado pelo navegador
- [ ] Pagamento dividido (PIX + dinheiro) com troco calculado corretamente
- [ ] Troco só é aceito em dinheiro
- [ ] Mudança de preço do livro não altera vendas antigas
- [ ] Cancelamento devolve o estoque, guarda motivo e usuário; voluntário não cancela venda de sessão fechada

### Caixa
- [ ] Não abre segunda sessão para o mesmo caixa
- [ ] Esperado = fundo + vendas em dinheiro + suprimentos − sangrias; diferença calculada
- [ ] Sessão fechada não aceita venda, sangria nem alteração
- [ ] Resumo de fechamento soma por forma de pagamento

### Segurança
- [ ] Toda rota (exceto login, estáticos e health) redireciona para o login sem autenticação
- [ ] Cada perfil acessa só o permitido pela matriz de [DESIGN.md](DESIGN.md#26-usuários), inclusive após mudar as permissões
- [ ] Formulário sem token CSRF é rejeitado
- [ ] Bloqueio após 5 tentativas de login inválidas
- [ ] Senha gravada com hash (nunca em texto)
- [ ] Texto com `<script>` em título de livro é exibido escapado

### Migrações
- [ ] Todas as migrações aplicam do zero num banco vazio
- [ ] O Hibernate valida o esquema (`ddl-auto: validate`) sem erro

### Recursos aprovados (P01 a P04)
- [ ] Falha ou demora na consulta de ISBN não impede o cadastro manual
- [ ] CSV com linha inválida mostra o erro e não grava nada; reimportar não duplica livros
- [ ] BR Code PIX tem valor e CRC16 corretos
- [ ] CSV exportado neutraliza células que começam com `=`, `+`, `-` ou `@`

Os casos das propostas P05 a P10 são escritos ao iniciar a versão 1.1.

### Decisões de 2026-12-28
- [ ] Duas edições da mesma obra somam no relatório por obra
- [ ] XML de NF-e fictício gera rascunho com fornecedor, itens, número da nota e modalidade sugerida
- [ ] XML repetido, de outro destinatário, não autorizado ou com DTD/entidade externa é recusado
- [ ] Item de XML sem livro correspondente impede a confirmação até o cadastro
- [ ] Doação recebida entra com custo zero; doação distribuída baixa o estoque
- [ ] Venda paga com dinheiro + 2 cartões fecha o total; troco só sobre o dinheiro
- [ ] Venda sem saldo é bloqueada ou aceita conforme a preferência
- [ ] Toda venda do PDV usa o Cliente Balcão, que não pode ser excluído
- [ ] Permissões do `ADMIN` não podem ser alteradas; outro perfil não recebe gestão de usuários ou permissões
- [ ] (versão 1.1) Reserva expira pela validade; `CONSIGNADO_PRIMEIRO` e `PEPS` baixam o estoque certo

- [ ] Desconto até o máximo passa; acima exige autorização válida e grava quem autorizou
- [ ] Cancelar venda de sessão fechada não altera a sessão e lança `ESTORNO_VENDA` na aberta
- [ ] Revista e jornal são cadastrados sem obra e editora; ISSN inválido é recusado; números diferentes podem repetir
  ISSN e código de barras
- [ ] A planilha modelo, preenchida, importa sem erro
- [ ] Com `2fa_admin` ligado, `ADMIN` não entra sem o código
- [ ] Dados de reserva são apagados após o prazo de retenção

- [ ] Mudar preço registra usuário, valor anterior e novo; senha e dados de reserva não aparecem no histórico
- [ ] Backup restaurado num banco vazio reproduz saldos e vendas; só `ADMIN` acessa
- [ ] Restauração de arquivo inválido ou de versão mais nova é recusada sem alterar os dados
- [ ] Modo somente leitura bloqueia vendas, entradas e cadastros
- [ ] (PDV Fiscal) CPF informado vai só para a nota

## 5. Roteiro de Aceitação (critérios de sucesso do PRD)

Executar com um voluntário da livraria piloto (com perfil `COORDENADOR`, pois o roteiro cadastra livros), sem ajuda, cronometrando:

1. Entrar com o usuário recebido do administrador e definir a senha
2. Cadastrar uma obra (ex.: *Nosso Lar*, autor espiritual André Luiz, médium Francisco Cândido Xavier)
3. Consultar e corrigir o preço desse livro
4. Registrar a entrada de 10 exemplares
5. Abrir o caixa com R$ 50,00 de fundo de troco
6. Vender 2 exemplares, metade em PIX e metade em dinheiro com troco
7. Fechar o caixa e conferir o resumo (saldo do livro deve ser 8)
8. Ver o relatório de vendas do dia

Registrar: tempo por etapa, dúvidas, erros cometidos e sugestões. Meta: concluir sem ajuda em até 20 minutos.

## 6. Dados de Teste

- Migração de dados de exemplo só no perfil `dev` (ex.: `db/dev-data/`, carregada por Flyway com `locations`
  por perfil): editoras, temas e 20 livros espíritas conhecidos.
- Passar os dados atuais da livraria piloto para a [planilha modelo](modelos/importacao_itens.csv) e importá-los. Isso
  também testa a modelagem (casos reais de autoria e consignação).
