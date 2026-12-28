# Documento de Requisitos do Produto

> **Como ler este documento**
> - `⚠️ A definir` marca uma decisão de produto ainda em aberto.
> - `✅ Validação` resume como o requisito se compara às práticas de mercado.
> - Decisões fechadas vão para [DECISIONS.md](DECISIONS.md); a modelagem está em [DESIGN.md](DESIGN.md).

## Produto
LEME ERP (Livraria Espírita para o Movimento Espírita)


## Problema
Livrarias de casas espíritas frequentemente operam com equipes rotativas de voluntários, dependem de controles manuais
(planilhas ou cadernos) e lidam com particularidades do mercado editorial espírita (como autoria espiritual/mediúnica e
consignações), o que gera falhas de estoque e dificuldade na prestação de contas à diretoria.


## Público-Alvo
- Instituições espíritas do Amazonas (público inicial / piloto)
- Instituições espíritas do Brasil (casas, centros e federações)

### Personas (sugeridas)
| Persona | Quem é | O que precisa |
|---|---|---|
| **Voluntário de balcão** (perfil Caixa) | Trabalha 1 a 2 vezes por semana, pouca familiaridade com sistemas | Vender rápido, achar o livro pelo título ou código de barras, fechar o caixa sem erro |
| **Coordenador da livraria** | Responsável pelo estoque e pelas compras | Cadastrar obras, registrar entradas, ver o que repor, acertar consignações |
| **Tesoureiro / diretoria** | Presta contas à instituição | Relatórios de vendas e caixa confiáveis, histórico auditável |
| **Administrador do sistema** | Pessoa técnica da casa ou da federação | Gerenciar usuários e perfis, fazer backup |


## Objetivo
Desenvolver um sistema ERP de código aberto, leve e intuitivo para gestão de estoque, catálogo editorial e vendas (PDV),
desenhado especificamente para a realidade operacional de livrarias vinculadas a instituições espíritas.


## Proposta de Valor
Oferecer uma ferramenta gratuita, sem custos de licenciamento, com curva de aprendizado mínima para voluntários e dados
estruturados para apoiar a sustentabilidade financeira da instituição.


## Recursos Principais

1. Autenticação e Perfis de Voluntários
2. Painel (Dashboard)
3. Catálogo Editorial Espírita (Obras, Autores, Médiuns e Coleções)
4. Cadastros Auxiliares (Editoras, Distribuidoras, Temas e Localização)
5. Gestão de Estoque e Lotes
6. Controle de Consignações
7. Ponto de Venda (PDV) Simplificado
8. Controle Financeiro e Fluxo de Caixa
9. Relatórios Gerenciais e Indicadores

> ✅ **Validação:** os módulos correspondem ao núcleo de um ERP de varejo (cadastro, estoque, PDV, caixa, relatórios).
> O diferencial está em (3), autoria espiritual e mediúnica, e em (6), consignação. Os dois devem ser modelados desde
> o início, mesmo que a tela de consignação fique para depois do MVP (ver [DESIGN.md](DESIGN.md)).


## MVP

- Criação de usuários pelo administrador e login
- Painel principal (Dashboard)
- Cadastrar obras no catálogo espírita
- Editar e consultar livros
- Registrar entrada de estoque
- Realizar venda no PDV (com baixa automática)
- Abrir e fechar o caixa
- Visualizar relatório básico de vendas
- Preencher o cadastro do livro pelo ISBN (base pública), com edição manual
- Importar acervo e saldo inicial por planilha CSV
- Mostrar QR Code PIX no PDV (conferência manual do recebimento)
- Exportar relatórios em CSV e versão para impressão
- Separar Obra (texto) de Livro (edição)
- Dar entrada de estoque por XML de NF-e
- Registrar doações recebidas e distribuídas
- Pagar uma venda com várias formas ou vários cartões
- Ajustar preferências: saldo negativo, ordem de baixa, permissões, contatos (LGPD e alertas)
- Vender revistas e jornais, além de livros
- Aplicar desconto até o máximo do item; acima disso, com autorização
- Importar cadastro e estoque de implantação por uma planilha modelo fornecida pelo sistema
- PDV Não Fiscal
- Backup e restauração pela própria interface
- Histórico de alterações de cadastros e preços


**Regras decididas**
- Sem autocadastro: o primeiro administrador é criado na instalação; os demais usuários são criados por ele (ADR-005).
- Uma instituição por instalação (ADR-007).
- Pagamento em dinheiro, PIX, débito e crédito, combináveis. O sistema só **registra**; não integra com adquirente.
- **Descontos:** cada item tem um desconto máximo; acima dele, só com autorização de Coordenador ou Admin.
- **Cancelamento:** no MVP, só a venda inteira, respeitando o Código de Defesa do Consumidor (abaixo).
- **Itens vendidos:** livros, revistas e jornais. Marcadores não.
- **Consignação:** o MVP já registra o saldo consignado e, por padrão, vende o consignado primeiro.
- **Eventos sem internet:** servidor local numa rede montada no evento, sem PDV offline no navegador.

Além disso: o **PDV Fiscal vem depois do MVP**, com parecer do contador, e as vendas de evento voltam ao sistema
principal por **backup e restauração** ([DESIGN.md](DESIGN.md#28-backup-e-restauração-no-mvp)).


## Requisitos Não Funcionais

Metas aprovadas em 2026-12-28.

| Requisito | Meta |
|---|---|
| Usabilidade | Um voluntário novo conclui uma venda sem treinamento formal em até 5 minutos de orientação |
| Desempenho | Busca de livro no PDV responde em menos de 1 s com até 20 mil títulos |
| Dispositivos | Funciona em navegador de desktop e tablet; leitor de código de barras USB (modo teclado) |
| Disponibilidade | Horário de funcionamento da livraria; sem exigência de 24x7 |
| Dados | Backup diário automático com teste de restauração mensal |
| Auditoria | Toda venda, estorno, movimentação de estoque e operação de caixa registra usuário e data/hora |
| Privacidade | Conformidade com a LGPD para dados de voluntários e de clientes (ver [SECURITY.md](SECURITY.md)) |
| Idioma | Português do Brasil; datas `dd/MM/aaaa`, moeda `R$`, fuso `America/Manaus` configurável |
| Acessibilidade | WCAG 2.1 nível AA nas telas principais |


## Questões Fiscais e Legais

O PDV terá **duas versões de interface**, escolhidas nas preferências:

| Versão | Comprovante | Fase |
|---|---|---|
| **PDV Não Fiscal** | Recibo com "documento sem valor fiscal" | MVP |
| **PDV Fiscal** | NFC-e emitida por um serviço emissor, com CPF opcional | Depois do MVP |

**A emissão de NFC-e é requisito legal (decidido):** o PDV Fiscal será implementado logo depois do MVP.

**Piloto com o PDV Não Fiscal (decidido):** conforme orientação do contador, como o livro não tem imposto, o piloto
pode funcionar com o PDV Não Fiscal até o PDV Fiscal ficar pronto. Recomenda-se guardar essa orientação por escrito,
indicando se vale também para revistas e jornais.

Pontos para o PDV Fiscal:
- Livros, jornais e periódicos têm **imunidade tributária** (Constituição, art. 150, VI, "d"), mas isso **não
  dispensa** o documento fiscal. Confirmar o enquadramento da instituição na SEFAZ-AM.
- O PDV Fiscal exige credenciamento, certificado digital e um serviço emissor (não implementar a comunicação com a
  SEFAZ). O cancelamento de NFC-e tem prazo curto definido pela SEFAZ.

### Código de Defesa do Consumidor (Lei 8.078/1990)

> Resumo para orientar o desenvolvimento; **confirmar no [texto oficial](https://www.planalto.gov.br/ccivil_03/leis/l8078compilado.htm)**
> e, se houver dúvida, com um advogado.

- **Arrependimento (art. 49):** 7 dias para compras fora do estabelecimento (internet, telefone, domicílio). Na venda de
  balcão não há troca obrigatória por arrependimento; a casa pode oferecer por liberalidade.
- **Defeito (art. 18):** o fornecedor tem até 30 dias para resolver; depois, o cliente escolhe troca, devolução do valor
  ou abatimento.
- **Prazo para reclamar (art. 26):** 90 dias para produtos duráveis e 30 para não duráveis.

No sistema, sem devolução parcial no MVP:
- **Troca de exemplar defeituoso** pelo mesmo título: registrar `PERDA_AVARIA` de 1 exemplar, citando a venda.
- **Devolução do dinheiro** de um item: cancelar a venda inteira e registrar nova venda com os itens que ficaram; o
  exemplar defeituoso é baixado como `PERDA_AVARIA`.
- O recibo mostra número e data da venda.


## Fora do Escopo

- Loja online
- Emissão de documento fiscal no MVP (PDV Fiscal vem depois)
- Integração com adquirentes de cartão e conciliação bancária
- PDV offline no navegador (eventos usam servidor local)
- Devolução parcial de venda no MVP
- Contabilidade completa (plano de contas, DRE); o LEME gera dados para a prestação de contas, não substitui o contador


## Critérios de Sucesso

O usuário deve ser capaz de:
1. Ser convidado pelo administrador e definir a senha
2. Fazer login
3. Cadastrar uma obra no catálogo espírita
4. Consultar e editar dados de um livro
5. Registrar a entrada de exemplares no estoque
6. Abrir o caixa
7. Realizar uma venda no PDV com baixa automática no estoque
8. Fechar o caixa e visualizar o resumo de vendas

> ✅ **Validação:** os critérios são verificáveis e cobrem o fluxo de ponta a ponta. Sugestão: transformar cada um em um
> teste de aceitação automatizado (ver [TEST_PLAN.md](TEST_PLAN.md)) e acrescentar métricas de adoção do piloto:
> - a livraria piloto usa o LEME em 100% das vendas por 4 semanas seguidas;
> - a diferença entre estoque do sistema e inventário físico fica abaixo de 2% no primeiro inventário;
> - o fechamento de caixa leva menos de 10 minutos.


## Possíveis Evoluções (sem decisão, ver [PROPOSTAS.md](PROPOSTAS.md))
- Vendas para clientes específicos (ex.: outras casas espíritas), em funcionalidade própria
- PDV offline no navegador
- PDV Fiscal (NFC-e), depois do MVP
- Catálogo público para consulta de disponibilidade
- Clube do livro espírita
- Múltiplas instituições por instalação (federações)
