# Validação com o coordenador da livraria

Conversa de cerca de 1 hora. Peça para mostrar como faz hoje (caderno, planilha, notas) antes de explicar o sistema.
Anote a resposta e, quando algo não bater, o exemplo real.

| # | Pergunta | O que o LEME assume hoje | Resposta |
|---|---|---|---|
| 1 | Como você identifica um livro? Há livros sem ISBN? | ISBN opcional; obra separada da edição | |
| 2 | Quais livros têm mais de um médium, ou tradutor? Traga 3 exemplos | Autoria como pessoa + papel | |
| 3 | Como organiza as estantes? O mesmo livro fica em dois lugares? | Uma localização por item | |
| 4 | Como recebe livros: compra, consignação, doação? Vem nota? | Entrada manual ou por XML da NF-e | |
| 5 | Como é o acerto da consignação? De quanto em quanto tempo? | Vende o consignado primeiro; acerto na versão 1.1 | |
| 6 | Que descontos dá, a quem, e quem autoriza? | Máximo por item; acima, Coordenador ou Admin | |
| 7 | Quais formas de pagamento recebe? Há fiado? | Dinheiro, PIX, débito e crédito. **Não há fiado** | |
| 8 | Como abre e fecha o caixa? O que faz quando sobra ou falta? | Fechamento às cegas, com diferença registrada | |
| 9 | Já precisou cancelar, trocar ou devolver? Como foi? | Só cancela a venda inteira | |
| 10 | Que números a diretoria pede na prestação de contas? | Vendas por período e forma; fechamento de caixa | |
| 11 | Quantos títulos e exemplares há? Quantas vendas por dia? | Até 20 mil títulos | |
| 12 | Quem pode cadastrar livro e dar entrada? | Coordenador e Admin | |

**O que mudaria na modelagem:**

## Coleta dos dados atuais (planilha modelo)

1. Abra [importacao_itens.csv](../modelos/importacao_itens.csv) e apague as linhas de exemplo.
2. Comece com **20 itens variados** (com e sem ISBN, com médium, consignado, revista) e revise antes de fazer o resto.
3. `tipo`: `LIVRO`, `REVISTA` ou `JORNAL`. Livro exige título, obra, editora e preço de capa.
4. Preços com vírgula (`50,00`). `desconto_maximo` em percentual. Vários nomes no mesmo campo separados por `|`.
5. `quantidade` é a **contada na estante**. `consignante` só para o que é consignado.
6. Salve como CSV UTF-8, separado por `;`. No Excel, confira se ISBN e código de barras não viraram `9,78E+12`.
