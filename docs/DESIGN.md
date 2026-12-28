# Design do Sistema

Este documento cobre a **modelagem do domínio** (entidades, regras e fluxos) e as **diretrizes de interface**.
A arquitetura técnica está em [ARCHITECTURE.md](ARCHITECTURE.md).

> `⚠️ A definir` marca uma decisão em aberto; `✅ Validação` compara a modelagem com práticas de mercado.

---

## 1. Linguagem do Domínio (glossário)

Usar estes termos no código, no banco e na interface, sempre os mesmos.

| Termo | Significado |
|---|---|
| **Obra** | O texto em si, independente da editora ou edição (ex.: *Nosso Lar*) |
| **Livro** | Uma edição da obra: item vendável com preço e estoque, normalmente identificada por ISBN |
| **Preço de capa** | Preço de venda do livro |
| **Periódico** | Revista ou jornal; cada número é um item próprio |
| **Desconto máximo** | Percentual que o operador pode dar no item sem autorização |
| **Pessoa** | Quem contribui para uma obra ou edição: autor espiritual, médium, autor, organizador, tradutor |
| **Contribuição** | Ligação entre pessoa e obra (ou edição) com o papel dela (ex.: Chico Xavier como **médium**) |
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
| **Cliente Balcão** | Cliente genérico (registro 1) usado em toda venda do PDV |
| **Preferências** | Opções da instituição que o gestor ajusta sem mexer no código (ver 2.7) |
| **Estorno** | Anulação de uma venda ou movimento, por meio de um registro inverso |

---

## 2. Modelo de Domínio

### 2.1 Catálogo

```mermaid
erDiagram
    OBRA |o--o{ LIVRO : "tem edições"
    OBRA ||--o{ CONTRIBUICAO_OBRA : tem
    PESSOA ||--o{ CONTRIBUICAO_OBRA : faz
    LIVRO ||--o{ CONTRIBUICAO_LIVRO : tem
    PESSOA ||--o{ CONTRIBUICAO_LIVRO : faz
    OBRA }o--o{ TEMA : "classificada em"
    LIVRO }o--o| EDITORA : "publicado por"
    LIVRO }o--o| COLECAO : "pertence a"
    LIVRO }o--o| LOCALIZACAO : "guardado em"
    COLECAO }o--o| EDITORA : "de"

    OBRA {
        bigint id PK
        varchar titulo
        varchar titulo_original "opcional"
    }
    LIVRO {
        bigint id PK
        bigint obra_id FK "obrigatório para LIVRO"
        varchar titulo "como impresso nesta edição"
        varchar subtitulo
        varchar isbn UK "ISBN-13, opcional"
        varchar issn "revistas e jornais"
        varchar codigo_barras "EAN-13; único só para LIVRO"
        varchar tipo "LIVRO, REVISTA, JORNAL"
        int edicao
        int ano_publicacao
        int volume "na coleção"
        numeric preco_capa "preço de venda"
        numeric desconto_maximo "percentual"
        int estoque_minimo
        boolean ativo
        int version
    }
    PESSOA {
        bigint id PK
        varchar nome "como aparece na capa"
        boolean espirito "autor desencarnado"
    }
    CONTRIBUICAO_OBRA {
        bigint obra_id FK
        bigint pessoa_id FK
        varchar papel "AUTOR_ESPIRITUAL, MEDIUM, AUTOR"
        int ordem
    }
    CONTRIBUICAO_LIVRO {
        bigint livro_id FK
        bigint pessoa_id FK
        varchar papel "TRADUTOR, ORGANIZADOR"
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

**Obra × Livro (modelo FRBR, ADR-010)**
- A **obra** guarda o que não muda entre edições: título, autoria (autor espiritual, médium, autor) e temas.
- O **livro** é a edição: ISBN, editora, tradutor, preço de capa, estoque e localização.
- Simplificação do FRBR: os níveis "expressão" (tradução) e "item" (exemplar) não viram tabelas; a tradução é
  atributo do livro e os exemplares são o saldo.
- Ao cadastrar um livro, o sistema busca a obra pelo título ou autor; se não existir, cria na mesma tela.
- Estoque e venda apontam sempre para o `LIVRO`; relatórios podem somar por `OBRA`.

**Regras**
- Todo item tem `titulo`, `tipo` e `preco_capa` (`>= 0`). Para `LIVRO`, também `obra` e `editora`; revistas e jornais
  dispensam as duas. Marcadores não são vendidos pelo sistema.
- `desconto_maximo` vai de 0 a 100 (padrão **0**: qualquer desconto pede autorização).
- **ISSN** (revistas; opcional em jornais): 8 dígitos, com dígito verificador. Identifica a publicação, não o número,
  por isso **não é único**; cada número é um item, distinguido por `edicao`.
- Periódicos podem repetir o código de barras entre números: o PDV mostra a lista para escolher.
- ISBN, quando informado, é validado (dígito verificador do ISBN-10/13) e convertido para ISBN-13; é único.
- Livro com movimentação **não é excluído**: é desativado (`ativo = false`) e some do PDV.
- Mudança do preço de capa vale para vendas futuras; a venda guarda o preço praticado (ver 2.3).
- Localização é opcional, **uma por livro**, informativa (sem saldo por local), e aparece no catálogo e no PDV.
- Temas: lista inicial carregada por migração, editável pelo coordenador.

> ✅ **Validação (autoria):** o mercado editorial representa autoria como **pessoa + papel** (padrão ONIX). Isso cobre
> livros com vários médiuns, obras sem médium (ex.: Allan Kardec como autor) e traduções. A busca do PDV encontra o
> livro pelo autor espiritual ou pelo médium.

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
        bigint item_entrada_id FK "lote consumido ou devolvido"
        varchar motivo
        timestamptz criado_em
        bigint criado_por FK
    }
    ENTRADA_ESTOQUE {
        bigint id PK
        bigint fornecedor_id FK
        varchar modalidade "COMPRA, CONSIGNACAO, DOACAO"
        varchar origem "MANUAL, XML_NFE, IMPORTACAO"
        varchar numero_nf "identifica o lote"
        varchar serie_nf
        varchar chave_acesso UK "44 dígitos, opcional"
        timestamptz emitida_em
        varchar natureza_operacao
        numeric valor_produtos
        numeric valor_desconto
        numeric valor_total
        varchar observacao
        date data_recebimento
        varchar status "RASCUNHO, CONFIRMADA"
    }
    ITEM_ENTRADA {
        bigint entrada_id FK
        bigint livro_id FK
        int quantidade
        int quantidade_restante "para PEPS"
        varchar codigo_fornecedor
        varchar descricao_nota
        numeric preco_unitario_nota
        numeric desconto
        numeric custo_unitario
    }
    FORNECEDOR {
        bigint id PK
        varchar nome
        varchar tipo "EDITORA, DISTRIBUIDORA, FEDERACAO, OUTRO"
        varchar nome_fantasia
        varchar documento UK "CNPJ/CPF, opcional"
        varchar inscricao_estadual
        varchar municipio
        varchar uf
    }
```

**Tipos de movimento:** `ENTRADA_COMPRA`, `ENTRADA_CONSIGNACAO`, `ENTRADA_DOACAO`, `SAIDA_VENDA`, `ESTORNO_VENDA`,
`AJUSTE_INVENTARIO`, `DEVOLUCAO_FORNECEDOR`, `PERDA_AVARIA`, `SAIDA_DOACAO`, `SALDO_INICIAL` (importação).

**Regras**
- Movimento é **imutável** (sem `UPDATE`/`DELETE`); erro se corrige com movimento inverso (ADR-008).
- Saldo e movimento são gravados na **mesma transação**; `@Version` no saldo evita duas vendas simultâneas
  "vendendo" o último exemplar.
- Saldo negativo depende da preferência `permitir_saldo_negativo` (padrão: **não**). Desligada, a venda sem saldo é
  bloqueada; ligada, é aceita com alerta e o livro aparece no dashboard.
- Ajuste de inventário e perda exigem **motivo** e a permissão de ajustar estoque (2.6).
- Todo saldo que entra pertence a um item de entrada (a importação também cria uma entrada), e cada movimento aponta o
  item consumido; é o que permite o `PEPS` e o estorno no lote certo.
- Custo médio ponderado é recalculado a cada entrada de estoque próprio.
- "Lotes" (citado no PRD) = **entrada de estoque**, identificada pelo **número da nota fiscal** (com série e
  fornecedor). Entrada sem nota (ex.: doação informal) usa o número sequencial da própria entrada.

> ✅ **Validação:** livro-razão de movimentos com saldo materializado é o modelo padrão em ERPs (kardex). Permite
> auditoria, recálculo e relatórios de giro. A entrada em **rascunho → confirmada** evita estoque parcial quando o
> voluntário é interrompido no meio do cadastro de uma caixa de livros.

**Doações (no MVP)**
- Recebidas: entrada com modalidade `DOACAO`; movimento `ENTRADA_DOACAO` com custo zero. Os valores da nota, se houver,
  ficam registrados na entrada apenas como documento.
- Distribuídas: saída sem venda, com destinatário ou motivo em texto; movimento `SAIDA_DOACAO`. Exige a permissão de
  ajustar estoque.

#### Entrada por XML de NF-e (no MVP)

Quem tem a permissão (padrão: `ADMIN` e `COORDENADOR`) envia o XML da NF-e (modelo 55, leiaute 4.00) e o sistema
monta uma entrada em **rascunho** para conferência.

| XML (`nfeProc/NFe/infNFe`) | Destino |
|---|---|
| `@Id` (sem o prefixo `NFe`) | `ENTRADA_ESTOQUE.chave_acesso` |
| `ide/nNF`, `ide/serie`, `ide/dhEmi`, `ide/natOp` | `numero_nf`, `serie_nf`, `emitida_em`, `natureza_operacao` |
| `emit/CNPJ`, `xNome`, `xFant`, `IE`, `enderEmit/xMun`, `UF` | `FORNECEDOR` (localizado pelo CNPJ; criado se não existir) |
| `dest/CNPJ` | conferido com o CNPJ da instituição (não é gravado) |
| `det/prod/cEAN` | localiza o item por código de barras ou ISBN |
| `det/prod/NCM` | sugere o tipo (4901: livro; 4902: revista ou jornal) |
| `det/prod/cProd`, `xProd` | `codigo_fornecedor`, `descricao_nota` |
| `det/prod/qCom` | `quantidade` (inteira; fração é recusada) |
| `det/prod/vUnCom` | `preco_unitario_nota`; sugerido como preço de capa em livro novo |
| `det/prod/vDesc` | `desconto` (total do item) |
| (`vProd` − `vDesc`) ÷ `qCom` | `custo_unitario` (zero se doação) |
| `det/prod/CFOP` | sugere a modalidade (tabela abaixo) |
| `total/ICMSTot/vProd`, `vDesc`, `vNF` | `valor_produtos`, `valor_desconto`, `valor_total` |
| `infAdic/infCpl` | `observacao` |

| CFOP (emitente) | Modalidade sugerida |
|---|---|
| 5102 / 6102 e demais vendas | `COMPRA` |
| 5917 / 6917 | `CONSIGNACAO` |
| 5910 / 6910 (bonificação, doação ou brinde) | `DOACAO` |
| outro | o usuário escolhe |

**Fluxo:** enviar XML → validar → conferir modalidade e itens → cadastrar os itens não encontrados (ou ignorar os que
não são vendidos, como marcadores; busca por ISBN, P01) → informar data de recebimento → confirmar.

**Validações**
- Nota autorizada (`protNFe/infProt/cStat = 100`), em produção (`tpAmb = 1`), modelo 55.
- Chave de acesso não importada antes (bloqueia entrada em dobro).
- `dest/CNPJ` igual ao da instituição; se diferente, recusar.
- O XML não traz autor, editora nem obra, e os títulos vêm sem acentos: **nunca** criar livro sem conferência humana.

**Exemplo analisado** (NF-e de doação/cortesia da FEB): `natOp = DOACAO`, CFOP 6910, 6 títulos com 1 exemplar cada,
`cEAN` igual ao ISBN-13, produtos R$ 374,00, desconto R$ 177,90, total R$ 196,10, sem pagamento (`tPag = 90`).
Resultado esperado: modalidade `DOACAO`, 6 itens, custo zero.

A assinatura digital do XML **não** é validada no MVP; bastam as validações acima e a conferência humana.

### 2.3 PDV e Caixa

```mermaid
erDiagram
    CAIXA ||--o{ SESSAO_CAIXA : tem
    CLIENTE ||--o{ VENDA : compra
    USUARIO ||--o{ SESSAO_CAIXA : opera
    SESSAO_CAIXA ||--o{ VENDA : registra
    SESSAO_CAIXA ||--o{ MOVIMENTO_CAIXA : registra
    VENDA ||--|{ ITEM_VENDA : contém
    VENDA ||--|{ PAGAMENTO : "paga com"
    ITEM_VENDA }o--|| LIVRO : de

    CLIENTE {
        bigint id PK "1 = Cliente Balcão"
        varchar nome
    }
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
        varchar tipo "SUPRIMENTO, SANGRIA, ESTORNO_VENDA"
        numeric valor
        varchar motivo
    }
    VENDA {
        bigint id PK
        bigint numero UK "sequencial legível"
        bigint sessao_id FK
        bigint cliente_id FK "PDV usa sempre 1"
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
        bigint autorizado_por FK "se acima do máximo"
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
- Uma venda aceita **várias linhas de pagamento**, inclusive repetindo a forma (dinheiro + crédito, dois ou mais
  cartões). Cada linha tem `valor > 0` e a soma, menos o troco, fecha com o total.
- Troco só em `DINHEIRO`; linhas de cartão e PIX nunca passam do valor restante.
- Toda venda do PDV usa o **Cliente Balcão** (id 1, criado por migração, não pode ser editado nem excluído). O PDV não
  coleta nome nem telefone. Vendas para clientes específicos (ex.: outra casa espírita) terão funcionalidade própria,
  a definir depois.
- **Desconto** é por item (`VENDA.desconto` é a soma). Acima de `desconto_maximo`, exige autorização de quem tem a
  permissão: a própria sessão, se tiver, ou Coordenador/Admin informando login e senha na tela (com o mesmo limite de
  tentativas do login). O servidor valida e grava `autorizado_por`.
- Item guarda `preco_unitario` do momento da venda (mudança futura de preço não altera o histórico).
- Cancelamento: muda status para `CANCELADA`, gera `ESTORNO_VENDA` no estoque, registra quem e por quê. Exige a permissão
  de cancelar venda (2.6), inclusive em sessão já fechada.
  Só a venda inteira (sem cancelamento parcial no MVP).
- Cancelamento de venda de sessão já fechada: a sessão antiga não muda; o dinheiro devolvido entra como
  `ESTORNO_VENDA` na sessão aberta. Cartão e PIX são estornados por fora e só registrados.
- Fechamento: o operador informa o **dinheiro contado** sem ver o esperado (fechamento "às cegas", prática comum
  para reduzir ajuste de valores); o sistema calcula `esperado = fundo + vendas em dinheiro + suprimentos − sangrias − estornos`
  (vendas canceladas na própria sessão não entram)
  e registra a diferença. Totais de PIX e cartão são apresentados para conferência.
- Sessão fechada é imutável.

**Ordem de baixa com saldo próprio e consignado** (preferência `ordem_baixa`, desde o MVP):
- `CONSIGNADO_PRIMEIRO` (padrão): reduz o que a casa deve devolver;
- `PEPS`: sai primeiro o que entrou primeiro, pela `quantidade_restante` dos itens de entrada.

A mudança vale para as vendas seguintes; não recalcula as anteriores.

### Versões do PDV (preferência `modo_pdv`)
- **Não Fiscal** (MVP): recibo com "documento sem valor fiscal".
- **Fiscal** (fase a definir): mesma tela, com emissão de NFC-e ao finalizar, situação da nota e reimpressão do DANFE.
  Exige campos fiscais no item (NCM, CFOP) a modelar na época.

- **CPF na nota (só no Fiscal):** opcional, quando o cliente pedir. Vai apenas para a NFC-e e o registro da nota; não
  cria cliente (a venda segue no Cliente Balcão) e não aparece em relatórios.

### 2.4 Consignação (versão 1.1)

No MVP a entrada em consignação já cria o saldo e a venda baixa conforme `ordem_baixa`; o acerto chega na 1.1.

- A entrada com modalidade `CONSIGNACAO` cria saldo `CONSIGNADO` do fornecedor.
- **Acerto** por consignante e período: quantidade vendida × custo combinado = valor a pagar; sobras podem ser
  devolvidas (`DEVOLUCAO_FORNECEDOR`) ou mantidas.
- Entidades previstas: `ACERTO_CONSIGNACAO` (consignante, período, valor, status) e `ITEM_ACERTO`.

### 2.5 Recursos aprovados (ver [PROPOSTAS.md](PROPOSTAS.md))

**MVP**
- **Busca por ISBN (P01):** o servidor consulta a base pública (ex.: BrasilAPI) e apenas sugere os dados; o usuário
  confere antes de salvar. Com tempo limite curto; se a consulta falhar, o cadastro manual segue normalmente.
- **Importação (P02):** tela própria para cadastro e estoque de implantação. O sistema oferece a **planilha modelo**
  para baixar ([modelo](modelos/importacao_itens.csv): CSV em UTF-8, separado por `;`, abre no Excel e no LibreOffice).
  Pré-visualização com erros por linha; só grava após confirmação, numa única transação. Cria o que faltar (itens,
  obras, pessoas, editoras, temas, localizações) e uma entrada de implantação com um movimento `SALDO_INICIAL` por item com quantidade. ISBN já
  existente não é duplicado. Vários nomes no mesmo campo são separados por `|`. `consignante` preenchido indica saldo
  consignado; vazio, próprio.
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
- **Reserva (P10):** `RESERVA` (livro, nome, contato, quantidade, status `ABERTA`, `ATENDIDA`, `CANCELADA`, `EXPIRADA`). Não
  altera o saldo, não exige sinal nem pagamento antecipado, e tem `valida_ate`.
  A validade vem da preferência `reserva_validade_dias`; com **0**, o operador informa a data em cada reserva.
  Passada a data, a reserva aparece como `EXPIRADA`.
  Nome e contato são apagados `reserva_retencao_dias` (padrão **10**) depois de atendida, cancelada ou expirada.

### 2.6 Usuários

| Campo | Observação |
|---|---|
| `nome`, `login` (e-mail ou apelido) | login único |
| `senha_hash` | BCrypt; nunca a senha |
| `perfil` | `VOLUNTARIO`, `CAIXA`, `COORDENADOR`, `ADMIN` |
| `ativo` | voluntário que sai é desativado, nunca excluído (mantém autoria das vendas) |

**Permissões:** o gestor ajusta nas preferências o que cada perfil pode fazer. As permissões do `ADMIN` são
**imutáveis** (sempre todas). A tabela abaixo é o padrão de fábrica.

| Permissão | Voluntário | Caixa | Coordenador | Admin |
|---|:-:|:-:|:-:|:-:|
| Consultar catálogo e estoque | ✅ | ✅ | ✅ | ✅ |
| Vender, abrir/fechar a própria sessão de caixa | ❌ | ✅ | ✅ | ✅ |
| Cadastrar/editar livros e cadastros auxiliares | ❌ | ❌ | ✅ | ✅ |
| Entradas de estoque, inclusive por XML | ❌ | ❌ | ✅ | ✅ |
| Cancelar venda, sangria e suprimento | ❌ | ❌ | ✅ | ✅ |
| Ajustar estoque, inventário e doar | ❌ | ❌ | ✅ | ✅ |
| Autorizar desconto acima do máximo | ❌ | ❌ | ✅ | ✅ |
| Relatórios financeiros | ❌ | ❌ | ✅ | ✅ |
| Alterar preferências | ❌ | ❌ | ✅ | ✅ |
| Gerenciar usuários e caixas | ❌ | ❌ | ❌ | ✅ |
| Definir permissões dos perfis | ❌ | ❌ | ❌ | ✅ (fixa) |

"Gerenciar usuários" e "Definir permissões" são exclusivas do `ADMIN` e não podem ser concedidas, para ninguém
aumentar o próprio acesso.

**Histórico consultável**, com usuário, data e hora:
- **Operações:** entradas e saídas de estoque, aberturas e fechamentos de caixa e vendas (incluindo cancelamentos). Vem
  dos próprios registros imutáveis e das colunas de auditoria; a entrada guarda também quem a confirmou.
- **Cadastros e preços:** quem mudou o quê, com o valor anterior e o novo (ex.: preço de capa, desconto máximo), em
  itens, obras, pessoas, editoras, fornecedores, usuários, permissões e preferências. Usa **Hibernate Envers**; senha e
  dados de reserva ficam fora do histórico.

### 2.7 Preferências do sistema

| Preferência | Valores | Padrão |
|---|---|---|
| `permitir_saldo_negativo` | sim / não | não |
| `ordem_baixa` | `CONSIGNADO_PRIMEIRO`, `PEPS` | `CONSIGNADO_PRIMEIRO` |
| `modo_pdv` | Não Fiscal, Fiscal | Não Fiscal |
| `reserva_retencao_dias` | 1 ou mais | 10 |
| Encarregado de dados (DPO) | nome, e-mail, telefone (exibidos no aviso de privacidade) | — |
| E-mail de alertas | e-mail | — |
| `2fa_admin` | sim / não (só faz sentido com o sistema na web) | não |
| `reserva_validade_dias` | 0 ou mais (0 = operador informa) | 0 |
| Permissões por perfil | matriz de 2.6 | tabela acima |
| Dados da instituição | nome, CNPJ (usado na importação de XML), chave PIX | — |

Toda alteração registra quem mudou e quando. Chave PIX só o `ADMIN` altera.

---

### 2.8 Backup e restauração (no MVP)

Tela exclusiva do `ADMIN` (permissão fixa):
- **Fazer backup agora:** gera e baixa o arquivo do banco, protegido por senha.
- **Backup automático:** horário e retenção configuráveis; a tela mostra data e resultado do último.
- **Restaurar:** envia um arquivo de backup. Antes, o sistema mostra a data e a versão do arquivo, avisa que **os dados
  atuais serão substituídos**, pede confirmação digitada e salva um backup de segurança do estado atual. Recusa backup
  de versão mais nova que a do sistema; um mais antigo é atualizado pelas migrações.

**Roteiro para evento sem internet**
1. Na VPS: parar as vendas, ativar o **modo somente leitura** e fazer o backup.
2. No servidor local: restaurar e usar durante o evento.
3. No servidor local: fazer o backup ao terminar.
4. Na VPS: restaurar e desligar o modo somente leitura.

O modo somente leitura evita perda: o que fosse lançado na VPS durante o evento seria apagado na restauração. Balcão e
evento não vendem em paralelo em dois servidores.

---

## 3. Fluxos Principais (MVP)

1. **Cadastrar livro:** buscar pelo ISBN (evita duplicado) → escolher ou criar a obra → preencher editora e preço de capa → salvar.
2. **Entrada de estoque:** manual (fornecedor, modalidade, número da nota, livros, quantidade e custo) ou por XML de
   NF-e → conferir → confirmar (gera movimentos e atualiza saldos).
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

### Identidade visual: paleta "Papel & Tinta"

Modelo de referência (os dados na imagem são ilustrativos):

![Modelo visual de referência](assets/WebApp_Modelo.jpeg)

| Papel na interface | Nome | HEX | Uso |
|---|---|---|---|
| Fundo principal | Papel Suave | `#F9F8F6` | Fundo das telas |
| Superfícies | Branco Puro | `#FFFFFF` | Cards, modais, tabelas, campos |
| Primária | Azul Meia-Noite | `#1E3A5F` | Menu lateral, cabeçalhos, botões primários |
| Secundária | Terracota Literário | `#C86D51` | Detalhes de marca, item ativo, tags |
| Texto principal | Carvão Profundo | `#22252A` | Títulos, valores, dados |
| Texto secundário | Ardósia Suave | `#5C6470` | Rótulos, legendas |
| Bordas | Linho Neutro | `#E2DFD9` | Linhas e contornos decorativos |
| Sucesso / Alerta / Erro / Info | — | `#2E7D32` / `#D97706` / `#C62828` / `#0284C7` | Estados |

**Contraste (WCAG 2.1 AA exige 4,5:1 em texto normal e 3:1 em texto grande e componentes)**

As cores da imagem de referência valem para fundos, menu, botões e detalhes. Para texto pequeno sobre fundo claro,
usam-se os tons escuros (aprovados):

| Uso | Cor da imagem | Tom para texto | Contraste sobre branco |
|---|---|---|:-:|
| Links e destaque | `#C86D51` | `#A8543A` | 5,3 |
| Alerta | `#D97706` | `#B45309` | 5,0 |
| Informação | `#0284C7` | `#0369A1` | 5,9 |

O linho `#E2DFD9` é só decorativo; contorno de campo de formulário usa `#5C6470`. Cor nunca é o único sinal de estado:
usar também texto ou ícone. **Logotipo:** o da referência (ícone de livro e "LEME").

Antes das telas, montar o guia mínimo de componentes (botão, campo, tabela, alerta) em fragmentos Thymeleaf, com as
cores como variáveis CSS.

**Protótipo (decidido):** as telas de PDV e fechamento de caixa são testadas com 2 ou 3 voluntários da livraria piloto
antes de implementar. É o passo de maior risco de usabilidade.
