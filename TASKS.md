# Tarefas

Backlog do MVP em ordem sugerida. Cada fase entrega algo utilizável de ponta a ponta.
Detalhes em [docs/PRD.md](docs/PRD.md) e [docs/DESIGN.md](docs/DESIGN.md).

## Fase 0 — Decisões e fundação
- [x] Responder os itens `⚠️ A definir` que bloqueiam o MVP
- [ ] Validar a modelagem com o coordenador da livraria piloto (autoria, consignação, formas de pagamento) — [roteiro](docs/validacao/COORDENADOR.md)
- [ ] Testar o protótipo do PDV com 2–3 voluntários — [roteiro](docs/validacao/PROTOTIPO.md)
- [ ] Coletar os dados atuais na [planilha modelo](docs/modelos/importacao_itens.csv)
- [x] Commitar o esqueleto do projeto (`pom.xml`, `src/`, `mvnw`, `.gitignore`)
- [x] Configurar datasource por variáveis de ambiente e `compose.yaml` com PostgreSQL para dev
- [x] Adicionar Testcontainers e fazer o `contextLoads` passar
- [ ] GitHub Actions rodando `./mvnw verify` em todo Pull Request (configurado; falta ver rodar no primeiro PR)
- [x] Layout base Thymeleaf, Alpine.js e CSS servidos localmente (ADR-004)
- [x] Guia mínimo de componentes (botão, campo, tabela, alerta) com a paleta "Papel & Tinta"

## Fase 1 — Acesso
- [ ] Spring Security: login, logout, sessão, CSRF
- [ ] Usuário administrador inicial na instalação
- [ ] Cadastro de usuários pelo administrador, perfis e desativação
- [ ] Preferências: permissões por perfil, saldo negativo, dados da instituição (ADR-011)
- [ ] Testes de permissão por perfil

## Fase 2 — Catálogo
- [ ] Migração: editora, pessoa, tema (com lista inicial), coleção, localização, obra, livro, contribuições
- [ ] CRUD de editoras, pessoas, temas e localizações
- [ ] Cadastro, edição, consulta e desativação de livros, revistas e jornais, com validação de ISBN e ISSN
- [ ] Busca por título, ISBN, autor espiritual e médium
- [ ] Preenchimento do cadastro pelo ISBN (P01); testar a cobertura com editoras espíritas antes

## Fase 3 — Estoque
- [ ] Migração: fornecedor, entrada, movimento, saldo
- [ ] Entrada de estoque (rascunho → confirmada) com custo médio
- [ ] Consulta de saldo e extrato de movimentos por livro
- [ ] Entrada por XML de NF-e, com XML fictício nos testes
- [ ] Doações recebidas e distribuídas
- [ ] Importação de cadastro e estoque de implantação, com planilha modelo (P02)

## Fase 4 — Caixa e PDV
- [ ] Migração: caixa, sessão, movimento de caixa, cliente (Balcão), venda, item, pagamento
- [ ] Protótipo de PDV e fechamento testado com 2 ou 3 voluntários
- [ ] Desconto máximo por item e autorização
- [ ] Ordem de baixa: consignado primeiro (padrão) ou PEPS
- [ ] Abrir e fechar sessão de caixa (fechamento às cegas), sangria e suprimento
- [ ] Tela de PDV com leitor de código de barras e carrinho
- [ ] QR Code PIX no PDV (P03)
- [ ] Finalizar venda com baixa de estoque na mesma transação e vários pagamentos
- [ ] Comprovante para impressora térmica 80 mm
- [ ] Cancelamento de venda com estorno

## Fase 5 — Painel e relatórios
- [ ] Relatório de vendas por período e forma de pagamento
- [ ] Resumo de fechamento de caixa
- [ ] Exportação CSV e impressão dos relatórios (P04)
- [ ] Histórico de estoque, caixa e vendas, e de alterações de cadastros e preços (Envers)
- [ ] Aviso de privacidade, encarregado e e-mail de alertas nas preferências
- [ ] Dashboard: vendas do dia, livros mais vendidos, livros sem saldo ou negativos

## Fase 6 — Piloto
- [ ] Guardar por escrito a orientação do contador sobre o piloto com PDV Não Fiscal
- [ ] Imagem Docker, `docker-compose.yml` de produção, HTTPS e backup automático
- [ ] Carga inicial a partir da planilha da livraria piloto
- [ ] Roteiro de aceitação com voluntários ([docs/TEST_PLAN.md](docs/TEST_PLAN.md))
- [ ] README: como instalar e executar
- [ ] Segundo fator opcional para `ADMIN`
- [ ] Backup e restauração pela interface, com modo somente leitura (ADR-014)
- [ ] Tela "Situação do sistema", monitor externo e alerta de falha de backup (ADR-013)
- [ ] Ativar o relato privado de vulnerabilidades no GitHub
- [ ] Procedimento de servidor local para eventos

## Versão 1.1 (após o piloto)
- [ ] Consignação: remessa, saldo por consignante, acerto e devolução (P05)
- [ ] Inventário com leitor de código de barras (P06)
- [ ] Estoque mínimo e lista de reposição (P07)
- [ ] Etiquetas (P08)
- [ ] Relatórios por autor espiritual, médium, tema e curva ABC (P09)
- [ ] Reserva e encomenda (P10)

## Depois do MVP
- [ ] PDV Fiscal (NFC-e por serviço emissor), com CPF opcional (requisito legal; primeiro item após o MVP)
- [ ] Modelar os campos fiscais (NCM, CFOP) junto com o emissor escolhido
