# Memória do Projeto

Contexto curto para quem chega ao projeto (pessoas ou assistentes de IA). Detalhes ficam nos outros documentos; aqui
só o essencial e o estado atual. **Atualize ao fechar uma decisão ou terminar uma etapa.**

_Última atualização: 2026-12-26_

## Em uma frase
ERP aberto (AGPL-3.0) para livrarias de casas espíritas: catálogo com autoria espiritual/mediúnica, estoque,
consignação, PDV e caixa. Piloto no Amazonas.

## Estado atual
- Projeto Spring Boot recém-criado: só `LemeApplication` e o teste `contextLoads` (que falha por falta de banco).
- Documentação de produto, arquitetura, modelagem, segurança e testes escrita em `docs/`, com decisões em aberto
  marcadas com `⚠️ A definir`.
- Nenhuma migração, entidade ou tela ainda.

## Convenções
- Código, banco e interface em **português**, com os termos do glossário de [DESIGN.md](DESIGN.md#1-linguagem-do-domínio-glossário).
- Pacotes por funcionalidade em `br.org.faknet.leme.<modulo>`.
- Dinheiro em `BigDecimal` / `numeric(12,2)`; datas em `Instant` / `timestamptz`.
- Esquema só por migração Flyway (`V<n>__descricao.sql`); migração aplicada nunca é editada.
- Vendas, movimentos de estoque e de caixa são imutáveis; correção por estorno.
- Formulários são `record`s; entidades nunca vão direto para o `@ModelAttribute`.
- Decisões de arquitetura registradas em [DECISIONS.md](DECISIONS.md).

## Decisões em aberto mais importantes
1. Autocadastro × convite de usuários (recomendado: convite) — [SECURITY.md](SECURITY.md)
2. Obrigação de documento fiscal (NFC-e) — consultar contador — [PRD.md](PRD.md)
3. Onde roda o piloto e quem mantém — ADR-006
4. Tailwind × Bootstrap; Alpine.js com ou sem htmx — ADR-004, ADR-002
5. Regra de baixa entre estoque próprio e consignado — [DESIGN.md](DESIGN.md)
6. Venda sem saldo: bloquear ou permitir com alerta — [DESIGN.md](DESIGN.md)

## Histórico
- 2026-12-14: projeto criado (Spring Initializr), README e PRD iniciais.
- 2026-12-21: documentação completada (arquitetura, ADRs, modelagem, segurança, plano de testes).
- 2026-12-26: propostas de evolução em [PROPOSTAS.md](PROPOSTAS.md), aguardando aprovação; público-alvo passa a ser
  só instituições; "Localização" entra nos cadastros auxiliares.
- 2026-12-26: P01 a P10 aprovadas (P01–P04 no MVP, P05–P10 na versão 1.1).
