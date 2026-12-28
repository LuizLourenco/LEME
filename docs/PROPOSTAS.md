# Propostas de Evolução

Ideias para aproximar o LEME dos sistemas de livraria do mercado. **Nada aqui faz parte do escopo até ser aprovado.**
**P01 a P10 aprovadas em 2026-12-26**: P01 a P04 no MVP, P05 a P10 na versão 1.1. Em 2026-12-28, P11 foi adiada e P12 aprovada (sem fase); P13 a P15 seguem sem decisão.
Para aprovar, preencha a coluna **Decisão** (`Aprovada`, `Rejeitada`, `Adiar`). O que for aprovado vai para o
[PRD](PRD.md), o [DESIGN](DESIGN.md) e o [TASKS](../TASKS.md).

## Referências de mercado

Recursos conforme o que cada fornecedor divulga (consulta em 2026-12-26; os produtos não foram testados).

| Sistema | Destaques divulgados |
|---|---|
| [Hubook](https://hubook.com.br/) | PDV com NFC-e, consignação, feiras e eventos, marketplaces, distribuidoras |
| [Literárius](https://www.literarius.com.br/) | Consignação, royalties, PDV que opera offline |
| [Otimizer](https://otimizer.com.br/software-livraria) | Catálogo por ISBN, consignação separada, NF-e/NFC-e, TEF, agenda de lançamentos |
| [SCECloud](https://scesistemas.com.br/livraria/) | Estoque próprio e consignado, acerto gerado automaticamente |
| [BookCase](https://bookcase.montiqtech.com.br/login) | Plano grátis com estoque, PDV e consignação; loja virtual paga |

**Onde o LEME se diferencia:** código aberto, autoria espiritual e mediúnica, feito para voluntários e prestação de
contas à diretoria.

## Propostas

Esforço: **P** (dias), **M** (1 a 2 semanas), **G** (mais de 2 semanas) de trabalho voluntário, estimativa grosseira.

### Recomendadas para o MVP

| ID | Proposta | Por quê | Esforço | Decisão |
|---|---|---|:-:|---|
| P01 | Preencher o cadastro pelo ISBN usando uma base pública (ex.: BrasilAPI), com edição manual | Cadastro muito mais rápido; a cobertura de editoras espíritas precisa ser testada | P | Aprovada |
| P02 | Importar livros e saldo inicial de planilha CSV | Sem isso, a casa precisa digitar o acervo inteiro para começar | M | Aprovada |
| P03 | QR Code PIX no PDV (BR Code com o valor, conferência manual do recebimento) | Agiliza o balcão sem contratar integração | P | Aprovada |
| P04 | Exportar relatórios em CSV e versão para impressão | A prestação de contas sai do sistema pronta | P | Aprovada |

### Recomendadas para a versão 1.1

| ID | Proposta | Por quê | Esforço | Decisão |
|---|---|---|:-:|---|
| P05 | Consignação completa: remessa, saldo por consignante, acerto e devolução | Presente nos concorrentes e é uma dor citada no PRD | G | Aprovada |
| P06 | Inventário com leitor de código de barras e relatório de divergências | Mede e corrige falhas de estoque | M | Aprovada |
| P07 | Estoque mínimo com alerta e lista de reposição por fornecedor | Evita falta de obras básicas | P | Aprovada |
| P08 | Etiquetas com preço, código de barras e localização | Cobre livros sem ISBN e ajuda o voluntário a achar a obra | M | Aprovada |
| P09 | Relatórios por autor espiritual, médium, tema e curva ABC | Diferencial que os sistemas genéricos não destacam | M | Aprovada |
| P10 | Reserva e encomenda de livro para um cliente | Não perder a venda do que está em falta (exige dado de contato: LGPD) | M | Aprovada |

### Avaliar depois

| ID | Proposta | Observação | Esforço | Decisão |
|---|---|---|:-:|---|
| P11 | PDV offline para feiras e seminários | Eventos usam servidor local em rede própria | G | Adiar |
| P12 | Emissão de NFC-e por um serviço emissor | PDV Fiscal; fase depende do contador | G | Aprovada |
| P13 | Catálogo público só para consulta | Não é loja online | M | |
| P14 | Clube do livro espírita: assinantes, título do mês e cobrança registrada | Recorrência para a casa; confirmar se o piloto tem clube | G | |
| P15 | Várias instituições por instalação (federações) | Revê a ADR-007 | G | |

### Não recomendadas

| ID | Ideia | Motivo |
|---|---|---|
| N01 | Loja online e marketplaces | Já está fora do escopo; custo alto de operação |
| N02 | TEF / integração com maquininha | Custo e homologação; registrar a forma de pagamento basta |
| N03 | Royalties e gestão editorial | É necessidade de editora, não de livraria de casa espírita |
| N04 | Empréstimo de biblioteca | Outro produto, com regras próprias |
