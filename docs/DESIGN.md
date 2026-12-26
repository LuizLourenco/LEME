# Design do Sistema

Este documento cobre a **modelagem do domínio** (entidades, regras e fluxos) e as **diretrizes de interface**.
A arquitetura técnica está em [ARCHITECTURE.md](ARCHITECTURE.md).

> `⚠️ A definir` marca uma decisão em aberto; `✅ Validação` compara a modelagem com práticas de mercado.

---

## 1. Linguagem do Domínio (glossário)

Usar estes termos no código, no banco e na interface, sempre os mesmos.

| Termo | Significado |
|---|---|
| **Livro** | Item vendável com preço e estoque: uma edição específica, normalmente identificada por ISBN |
| **Obra** | O texto em si, independente da editora ou edição (ex.: *Nosso Lar*). Ver 2.1 |
| **Pessoa** | Quem contribui para um livro: autor espiritual, médium, autor, organizador, tradutor |
| **Contribuição** | Ligação entre livro e pessoa com o papel dela (ex.: Chico Xavier como **médium**) |
| **Editora** | Quem publica o livro (atributo do catálogo) |
| **Localização** | Onde o livro fica na livraria (estante, prateleira, depósito) |
| **Fornecedor** | De quem a livraria recebe livros: editora, distribuidora ou federação |
| **Consignação** | Livro recebido sem pagamento antecipado; paga-se só o que for vendido, no acerto |
| **Acerto** | Fechamento periódico com o consignante: vendidos são pagos, sobras podem ser devolvidas |
| **Movimento de estoque** | Registro imutável de qualquer entrada ou saída de exemplares |
| **Saldo** | Quantidade atual de um livro, resultado da soma dos movimentos |
| **Caixa** | Ponto de venda físico (ex.: "Balcão", "Evento") |
| **Sessão de caixa** | Período entre abertura e fechamento de um caixa por um operador |
| **Sangria / suprimento** | Retirada / reforço de dinheiro no caixa durante a sessão |
| **Estorno** | Anulação de uma venda ou movimento, por meio de um registro inverso |

---

## 2. Modelo de Domínio

### 2.1 Catálogo

```mermaid
erDiagram
    LIVRO }o--|| EDITORA : "publicado por"
    LIVRO }o--o| COLECAO : "pertence a"
    LIVRO ||--o{ CONTRIBUICAO : tem
    PESSOA ||--o{ CONTRIBUICAO : faz
    LIVRO }o--o{ TEMA : "classificado em"
    LIVRO }o--o| LOCALIZACAO : "guardado em"
    COLECAO }o--o| EDITORA : "de"

    LIVRO {
        bigint id PK
        varchar titulo
        varchar subtitulo
        varchar isbn UK "ISBN-13, opcional"
        varchar codigo_barras UK "EAN-13; igual ao ISBN-13 quando houver"
        varchar tipo "LIVRO, REVISTA, OUTRO"
        int edicao
        int ano_publicacao
        int volume "na coleção"
        numeric preco_venda
        int estoque_minimo
        boolean ativo
        int version
    }
    PESSOA {
        bigint id PK
        varchar nome "como aparece na capa"
        boolean espirito "autor desencarnado"
    }
    CONTRIBUICAO {
        bigint livro_id FK
        bigint pessoa_id FK
        varchar papel "AUTOR_ESPIRITUAL, MEDIUM, AUTOR, ORGANIZADOR, TRADUTOR"
        int ordem
    }
    EDITORA {
        bigint id PK
        varchar nome UK
    }
    COLECAO {
        bigint id PK
        varchar nome
    }
    TEMA {
        bigint id PK
        varchar nome UK
    }
    LOCALIZACAO {
        bigint id PK
        varchar nome UK "ex.: Estante A, prateleira 2"
    }
```

**Regras**
- `titulo`, `editora` e `preco_venda` são obrigatórios; `preco_venda >= 0`.
- ISBN, quando informado, é validado (dígito verificador do ISBN-10/13) e convertido para ISBN-13; é único.
- Livro com movimentação **não é excluído**: é desativado (`ativo = false`) e some do PDV.
- Mudança de preço vale para vendas futuras; a venda guarda o preço praticado (ver 2.3).
- Localização é opcional, uma por livro, e aparece na busca do catálogo e do PDV.

> ⚠️ **A definir:** um livro pode ficar em mais de um lugar (balcão e depósito), com saldo por local? Sugestão: não no
> MVP; uma localização principal, apenas informativa.

> ✅ **Validação (autoria):** o mercado editorial representa autoria como **pessoa + papel** (padrão ONIX, usado por
> editoras e distribuidoras, com papéis como "autor", "tradutor", "organizador"). Modelar `CONTRIBUICAO` com papel
> resolve o caso espírita sem campos fixos "autor espiritual" e "médium" no livro, e cobre livros com vários
> médiuns, obras sem médium (ex.: Allan Kardec como autor) e traduções. A busca do PDV deve encontrar o livro tanto
> pelo autor espiritual quanto pelo médium.

> ⚠️ **A definir: Obra × Livro (edição).** O mesmo texto (*O Evangelho Segundo o Espiritismo*) existe em várias
> editoras, traduções e formatos. Separar **Obra** (o texto) de **Livro** (a edição com ISBN e preço) é o modelo
> FRBR usado por bibliotecas e permite relatórios como "quanto vendemos do Evangelho, somando todas as editoras".
> **Sugestão para o MVP:** só `LIVRO` (a edição), que é o que tem preço e estoque. Introduzir `OBRA` depois, como
> agrupamento opcional, sem quebrar o modelo.

> ⚠️ **A definir:** temas fixos (lista oficial, ex.: "Mediunidade", "Romance espírita", "Infantojuvenil", "Estudo
> doutrinário") ou livres por instituição? Sugestão: lista inicial carregada por migração, editável pelo coordenador.

### 2.2 Estoque

```mermaid
erDiagram
    LIVRO ||--o{ SALDO_ESTOQUE : tem
    LIVRO ||--o{ MOVIMENTO_ESTOQUE : registra
    FORNECEDOR ||--o{ ENTRADA_ESTOQUE : entrega
    ENTRADA_ESTOQUE ||--|{ ITEM_ENTRADA : contém
    ITEM_ENTRADA }o--|| LIVRO : de
    FORNECEDOR ||--o{ SALDO_ESTOQUE : "dono (consignado)"

    SALDO_ESTOQUE {
        bigint livro_id FK
        varchar propriedade "PROPRIO ou CONSIGNADO"
        bigint consignante_id FK "nulo se PROPRIO"
        int quantidade
        numeric custo_medio
        int version
    }
    MOVIMENTO_ESTOQUE {
        bigint id PK
        bigint livro_id FK
        varchar tipo
        int quantidade "positivo entra, negativo sai"
        numeric custo_unitario
        varchar propriedade
        bigint consignante_id FK
        varchar origem_tipo "ENTRADA, VENDA, INVENTARIO..."
        bigint origem_id
        varchar motivo
        timestamptz criado_em
        bigint criado_por FK
    }
    ENTRADA_ESTOQUE {
        bigint id PK
        bigint fornecedor_id FK
        varchar modalidade "COMPRA, CONSIGNACAO, DOACAO"
        varchar documento "número da nota ou recibo"
        date data_recebimento
        varchar status "RASCUNHO, CONFIRMADA"
    }
    ITEM_ENTRADA {
        bigint entrada_id FK
        bigint livro_id FK
        int quantidade
        numeric custo_unitario
    }
    FORNECEDOR {
        bigint id PK
        varchar nome
        varchar tipo "EDITORA, DISTRIBUIDORA, FEDERACAO, OUTRO"
        varchar documento "CNPJ/CPF, opcional"
    }
```

**Tipos de movimento:** `ENTRADA_COMPRA`, `ENTRADA_CONSIGNACAO`, `ENTRADA_DOACAO`, `SAIDA_VENDA`, `ESTORNO_VENDA`,
`AJUSTE_INVENTARIO`, `DEVOLUCAO_FORNECEDOR`, `PERDA_AVARIA`, `SAIDA_DOACAO`, `SALDO_INICIAL` (importação).

**Regras**
- Movimento é **imutável** (sem `UPDATE`/`DELETE`); erro se corrige com movimento inverso (ADR-008).
- Saldo e movimento são gravados na **mesma transação**; `@Version` no saldo evita duas vendas simultâneas
  "vendendo" o último exemplar.
- Saldo não fica negativo. ⚠️ **A definir:** bloquear a venda sem saldo ou permitir com alerta (comum em livraria
  pequena, em que o cadastro de entrada atrasa). Sugestão: permitir, com configuração, e mostrar no dashboard.
- Ajuste de inventário e perda exigem **motivo** e perfil `COORDENADOR`.
- Custo médio ponderado é recalculado a cada entrada de estoque próprio.
- "Lotes" (citado no PRD) = **entrada de estoque**: um documento com fornecedor, modalidade e itens. Rastreamento de
  lote por exemplar (como em farmácia) não se aplica a livros.

> ✅ **Validação:** livro-razão de movimentos com saldo materializado é o modelo padrão em ERPs (kardex). Permite
> auditoria, recálculo e relatórios de giro. A entrada em **rascunho → confirmada** evita estoque parcial quando o
> voluntário é interrompido no meio do cadastro de uma caixa de livros.

> ⚠️ **A definir: doações.** Casas espíritas recebem livros doados e também distribuem gratuitamente. A modelagem já
> prevê `ENTRADA_DOACAO` e `SAIDA_DOACAO` (custo zero); confirmar se isso entra no MVP.

### 2.3 PDV e Caixa

```mermaid
erDiagram
    CAIXA ||--o{ SESSAO_CAIXA : tem
    USUARIO ||--o{ SESSAO_CAIXA : opera
    SESSAO_CAIXA ||--o{ VENDA : registra
    SESSAO_CAIXA ||--o{ MOVIMENTO_CAIXA : registra
    VENDA ||--|{ ITEM_VENDA : contém
    VENDA ||--|{ PAGAMENTO : "paga com"
    ITEM_VENDA }o--|| LIVRO : de

    CAIXA {
        bigint id PK
        varchar nome "Balcão, Evento"
        boolean ativo
    }
    SESSAO_CAIXA {
        bigint id PK
        bigint caixa_id FK
        bigint operador_id FK
        timestamptz aberta_em
        numeric fundo_troco
        timestamptz fechada_em
        numeric dinheiro_esperado
        numeric dinheiro_contado
        numeric diferenca
        varchar status "ABERTA, FECHADA"
        varchar observacao
        int version
    }
    MOVIMENTO_CAIXA {
        bigint id PK
        bigint sessao_id FK
        varchar tipo "SUPRIMENTO, SANGRIA"
        numeric valor
        varchar motivo
    }
    VENDA {
        bigint id PK
        bigint numero UK "sequencial legível"
        bigint sessao_id FK
        varchar status "FINALIZADA, CANCELADA"
        numeric subtotal
        numeric desconto
        numeric total
        timestamptz finalizada_em
        timestamptz cancelada_em
        bigint cancelada_por FK
        varchar motivo_cancelamento
    }
    ITEM_VENDA {
        bigint venda_id FK
        bigint livro_id FK
        int quantidade
        numeric preco_unitario "preço no momento da venda"
        numeric desconto
        numeric total
    }
    PAGAMENTO {
        bigint venda_id FK
        varchar forma "DINHEIRO, PIX, DEBITO, CREDITO"
        numeric valor
        numeric troco
    }
```

**Regras**
- Só se vende com **sessão de caixa aberta**; um caixa tem no máximo uma sessão aberta (índice único parcial no
  PostgreSQL: `unique (caixa_id) where status = 'ABERTA'`).
- O carrinho vive no navegador (Alpine.js) até a finalização. A venda só é gravada **finalizada**, numa única
  transação: venda + itens + pagamentos + baixa de estoque. Não existe venda "pela metade" no banco.
- `total = soma(itens) − desconto` e `soma(pagamentos) − troco = total`; validado no servidor, nunca só no navegador.
- Troco só em `DINHEIRO`.
- Item guarda `preco_unitario` do momento da venda (mudança futura de preço não altera o histórico).
- Cancelamento: muda status para `CANCELADA`, gera `ESTORNO_VENDA` no estoque, registra quem e por quê. Cancelar venda
  de sessão já fechada exige perfil `COORDENADOR`.
- Fechamento: o operador informa o **dinheiro contado** sem ver o esperado (fechamento "às cegas", prática comum
  para reduzir ajuste de valores); o sistema calcula `esperado = fundo + vendas em dinheiro + suprimentos − sangrias`
  e registra a diferença. Totais de PIX e cartão são apresentados para conferência.
- Sessão fechada é imutável.

> ⚠️ **A definir:** venda em consignação. Quando há saldo próprio e consignado do mesmo livro, qual sai primeiro?
> Sugestão: **consignado primeiro** (reduz o que a casa deve devolver) ou PEPS (primeiro que entra, primeiro que
> sai). A regra afeta o acerto e deve ser confirmada com o coordenador da livraria piloto.

> ⚠️ **A definir:** identificar o cliente na venda (nome, telefone)? Não é necessário para o MVP e traz obrigações
> da LGPD. Sugestão: não coletar.

### 2.4 Consignação (versão 1.1)

- A entrada com modalidade `CONSIGNACAO` cria saldo `CONSIGNADO` do fornecedor.
- **Acerto** por consignante e período: quantidade vendida × custo combinado = valor a pagar; sobras podem ser
  devolvidas (`DEVOLUCAO_FORNECEDOR`) ou mantidas.
- Entidades previstas: `ACERTO_CONSIGNACAO` (consignante, período, valor, status) e `ITEM_ACERTO`.

### 2.5 Recursos aprovados (ver [PROPOSTAS.md](PROPOSTAS.md))

**MVP**
- **Busca por ISBN (P01):** o servidor consulta a base pública (ex.: BrasilAPI) e apenas sugere os dados; o voluntário
  confere antes de salvar. Com tempo limite curto; se a consulta falhar, o cadastro manual segue normalmente.
- **Importação CSV (P02):** pré-visualização com erros por linha; só grava após confirmação, numa única transação.
  Cria os livros e um movimento `SALDO_INICIAL` por livro. ISBN já existente não é duplicado.
- **PIX (P03):** QR Code estático (BR Code) gerado com a chave da instituição e o valor da venda. A chave é cadastrada
  só pelo `ADMIN`. O sistema **não confirma** o recebimento: o operador confere antes de finalizar.
- **Exportação (P04):** CSV e página de impressão para os relatórios de vendas e de fechamento de caixa.

**Versão 1.1**
- **Inventário (P06):** `INVENTARIO` (início, fim, status) e `ITEM_INVENTARIO` (livro, quantidade do sistema,
  quantidade contada). Ao confirmar, cada divergência vira um `AJUSTE_INVENTARIO`.
- **Reposição (P07):** livros com saldo abaixo de `estoque_minimo`, agrupados pelo fornecedor da última entrada.
- **Etiquetas (P08):** preço, código de barras e localização. Livro sem ISBN recebe EAN-13 interno (prefixo `2`,
  reservado para uso em loja).
- **Relatórios (P09):** vendas por autor espiritual, médium, tema e curva ABC; só consultas, sem tabelas novas.
- **Reserva (P10):** `RESERVA` (livro, nome, contato, quantidade, status `ABERTA`, `ATENDIDA`, `CANCELADA`). Não
  altera o saldo.

> ⚠️ **A definir:** reserva exige pagamento antecipado ou sinal? Sugestão: não.

### 2.6 Usuários

| Campo | Observação |
|---|---|
| `nome`, `login` (e-mail ou apelido) | login único |
| `senha_hash` | BCrypt; nunca a senha |
| `perfil` | `ADMIN`, `COORDENADOR`, `VOLUNTARIO` |
| `ativo` | voluntário que sai é desativado, nunca excluído (mantém autoria das vendas) |

**Permissões (proposta)**

| Ação | Voluntário | Coordenador | Admin |
|---|:-:|:-:|:-:|
| Vender, abrir/fechar a própria sessão de caixa | ✅ | ✅ | ✅ |
| Consultar catálogo e estoque | ✅ | ✅ | ✅ |
| Cadastrar/editar livros, entradas de estoque | ⚠️ a definir | ✅ | ✅ |
| Cancelar venda, ajustar inventário, sangria | ❌ | ✅ | ✅ |
| Relatórios financeiros | ❌ | ✅ | ✅ |
| Gerenciar usuários e caixas | ❌ | ❌ | ✅ |

---

## 3. Fluxos Principais (MVP)

1. **Cadastrar livro:** buscar pelo ISBN (evita duplicado) → preencher título, editora, contribuições, preço → salvar.
2. **Entrada de estoque:** escolher fornecedor e modalidade → bipar/adicionar livros com quantidade e custo →
   conferir → confirmar (gera movimentos e atualiza saldos).
3. **Abrir caixa:** escolher caixa → informar fundo de troco.
4. **Vender:** bipar ou buscar livro → ajustar quantidade → informar pagamento(s) → finalizar → comprovante.
5. **Fechar caixa:** informar dinheiro contado → ver resumo (vendas por forma, diferença) → confirmar → imprimir/exportar.
6. **Relatório de vendas:** período → total, quantidade, por forma de pagamento, livros mais vendidos.

---

## 4. Diretrizes de Interface

- **Simplicidade para voluntários:** uma ação principal por tela, botões grandes, rótulos em linguagem do dia a dia
  ("Finalizar venda", não "Persistir transação").
- **PDV usável só com teclado e leitor:** campo de busca sempre focado; Enter adiciona; atalhos visíveis
  (ex.: `F2` pagar, `Esc` cancelar item).
- **Confirmação para ações irreversíveis** (cancelar venda, fechar caixa), dizendo o que vai acontecer.
- **Mensagens de erro que dizem como resolver** ("ISBN inválido: confira os 13 dígitos"), em português.
- **Valores monetários** sempre `R$ 1.234,56`, alinhados à direita em tabelas.
- **Responsivo** para tablet; o PDV deve funcionar em telas de 1024 px.
- **Acessibilidade:** contraste AA, foco visível, rótulos em todos os campos, navegação por teclado.
- **Comprovante:** formato para impressora térmica de 80 mm (CSS `@media print`), com "documento sem valor fiscal"
  enquanto a questão fiscal não for definida (ver [PRD.md](PRD.md)).

> ⚠️ **A definir:** identidade visual (cores, logotipo). Sugestão: tons sóbrios e alto contraste; montar um guia
> mínimo de componentes (botão, campo, tabela, alerta) em fragmentos Thymeleaf antes das telas.

> ⚠️ **A definir:** protótipo das telas de PDV e fechamento de caixa, validado com 2 ou 3 voluntários da livraria
> piloto antes de implementar. É o passo de maior risco de usabilidade.
