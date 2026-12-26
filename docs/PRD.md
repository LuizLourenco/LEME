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
| **Voluntário de balcão** | Trabalha 1 a 2 vezes por semana, pouca familiaridade com sistemas | Vender rápido, achar o livro pelo título ou código de barras, fechar o caixa sem erro |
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

- Cadastro e login de voluntários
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


## Versão 1.1

- Consignação completa: remessa, saldo por consignante, acerto e devolução
- Inventário com leitor de código de barras e relatório de divergências
- Estoque mínimo com alerta e lista de reposição por fornecedor
- Etiquetas com preço, código de barras e localização
- Relatórios por autor espiritual, médium, tema e curva ABC
- Reserva e encomenda de livro para um cliente

> ⚠️ **A definir antes de começar o código:**
> 1. **Cadastro de conta.** Autocadastro aberto é arriscado num sistema que movimenta dinheiro. Prática de mercado:
>    o administrador convida ou cria o usuário, que define a própria senha no primeiro acesso. Sugestão: o primeiro
>    usuário (administrador) é criado na instalação; os demais, pelo administrador.
> 2. **Uma instituição por instalação ou várias?** Uma federação pode querer atender vários centros numa só instalação
>    (multi-inquilino). Isso muda o modelo de dados inteiro. Sugestão para o MVP: **uma instituição por instalação**,
>    deixando multi-inquilino como evolução (ver [DECISIONS.md](DECISIONS.md), ADR-007).
> 3. **Formas de pagamento.** Quais o PDV registra? Sugestão: dinheiro, PIX e cartão (débito/crédito em maquininha
>    externa). O sistema só **registra** a forma; não integra com adquirente no MVP.
> 4. **Descontos.** Há desconto para trabalhadores da casa, campanhas ou eventos? Quem pode autorizar?
> 5. **Cancelamento e devolução de venda.** Prática de mercado: venda finalizada nunca é apagada; é estornada,
>    com motivo e usuário registrados, e o estoque volta.
> 6. **Venda em eventos sem internet.** O README cita seminários. Se o local não tiver internet, o PDV precisa
>    funcionar offline, o que é bem mais complexo. Sugestão: MVP só on-line (pode rodar num notebook na rede local)
>    e offline como evolução.
> 7. **Itens que não são livros** (revistas, DVDs, marcadores, cartões). Se a livraria vende, o catálogo precisa de
>    um tipo de item genérico. Sugestão: prever `tipo` no item vendável desde o início.


## Requisitos Não Funcionais

> ⚠️ **A definir / validar:** a seção não existia. Valores sugeridos com base em sistemas de PDV pequenos:

| Requisito | Meta sugerida |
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

> ⚠️ **A definir com um contador da instituição (bloqueia o PDV em produção, não o desenvolvimento):**
> - Livros têm **imunidade tributária** (Constituição, art. 150, VI, "d"), mas isso **não dispensa automaticamente**
>   a emissão de documento fiscal. A obrigação de emitir NFC-e/NF-e depende do enquadramento da instituição e
>   da legislação estadual (SEFAZ-AM no piloto).
> - Se houver obrigação, o LEME precisa integrar com um emissor de NFC-e. Isso é um módulo grande; recomenda-se
>   integrar com um serviço emissor pronto em vez de implementar a comunicação com a SEFAZ.
> - Até a decisão, o comprovante do PDV deve dizer **"documento sem valor fiscal"**.


## Fora do Escopo

- Loja online
- Emissão de documento fiscal (até a definição acima)
- Integração com adquirentes de cartão e conciliação bancária
- PDV offline
- Contabilidade completa (plano de contas, DRE); o LEME gera dados para a prestação de contas, não substitui o contador


## Critérios de Sucesso

O usuário deve ser capaz de:
1. Criar uma conta (ou ser convidado; ver item 1 de "A definir")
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
- PDV offline para eventos
- Emissão de NFC-e por serviço emissor
- Catálogo público para consulta de disponibilidade
- Clube do livro espírita
- Múltiplas instituições por instalação (federações)
