# Tarefas

Backlog do MVP em ordem sugerida. Cada fase entrega algo utilizável de ponta a ponta.
Detalhes em [docs/PRD.md](docs/PRD.md) e [docs/DESIGN.md](docs/DESIGN.md).

## Fase 0 — Decisões e fundação
- [ ] Responder os itens `⚠️ A definir` que bloqueiam o MVP (ver [docs/MEMORY.md](docs/MEMORY.md))
- [ ] Validar a modelagem com o coordenador da livraria piloto (autoria, consignação, formas de pagamento)
- [ ] Commitar o esqueleto do projeto (`pom.xml`, `src/`, `mvnw`, `.gitignore`) e tirar `.idea/` do git
- [ ] Configurar datasource por variáveis de ambiente e `docker-compose.yml` com PostgreSQL para dev
- [ ] Adicionar Testcontainers e fazer o `contextLoads` passar
- [ ] GitHub Actions rodando `./mvnw verify` em todo Pull Request
- [ ] Layout base Thymeleaf, Alpine.js e CSS servidos localmente (ADR-004)

## Fase 1 — Acesso
- [ ] Spring Security: login, logout, sessão, CSRF
- [ ] Usuário administrador inicial na instalação
- [ ] Cadastro de usuários pelo administrador, perfis e desativação
- [ ] Testes de permissão por perfil

## Fase 2 — Catálogo
- [ ] Migração: editora, pessoa, tema, coleção, localização, livro, contribuição
- [ ] CRUD de editoras, pessoas, temas e localizações
- [ ] Cadastro, edição, consulta e desativação de livros com validação de ISBN
- [ ] Busca por título, ISBN, autor espiritual e médium
- [ ] Preenchimento do cadastro pelo ISBN (P01); testar a cobertura com editoras espíritas antes

## Fase 3 — Estoque
- [ ] Migração: fornecedor, entrada, movimento, saldo
- [ ] Entrada de estoque (rascunho → confirmada) com custo médio
- [ ] Consulta de saldo e extrato de movimentos por livro
- [ ] Importação CSV de acervo e saldo inicial (P02)

## Fase 4 — Caixa e PDV
- [ ] Migração: caixa, sessão, movimento de caixa, venda, item, pagamento
- [ ] Abrir e fechar sessão de caixa (fechamento às cegas), sangria e suprimento
- [ ] Tela de PDV com leitor de código de barras e carrinho
- [ ] QR Code PIX no PDV (P03)
- [ ] Finalizar venda com baixa de estoque na mesma transação
- [ ] Comprovante para impressora térmica 80 mm
- [ ] Cancelamento de venda com estorno

## Fase 5 — Painel e relatórios
- [ ] Relatório de vendas por período e forma de pagamento
- [ ] Resumo de fechamento de caixa
- [ ] Exportação CSV e impressão dos relatórios (P04)
- [ ] Dashboard: vendas do dia, livros mais vendidos, livros abaixo do mínimo

## Fase 6 — Piloto
- [ ] Imagem Docker, `docker-compose.yml` de produção, HTTPS e backup automático
- [ ] Carga inicial a partir da planilha da livraria piloto
- [ ] Roteiro de aceitação com voluntários ([docs/TEST_PLAN.md](docs/TEST_PLAN.md))
- [ ] README: como instalar e executar

## Versão 1.1 (após o piloto)
- [ ] Consignação: remessa, saldo por consignante, acerto e devolução (P05)
- [ ] Inventário com leitor de código de barras (P06)
- [ ] Estoque mínimo e lista de reposição (P07)
- [ ] Etiquetas (P08)
- [ ] Relatórios por autor espiritual, médium, tema e curva ABC (P09)
- [ ] Reserva e encomenda (P10)
