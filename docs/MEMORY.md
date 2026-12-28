# Memória do Projeto

Contexto curto para quem chega ao projeto (pessoas ou assistentes de IA). Detalhes ficam nos outros documentos; aqui
só o essencial e o estado atual. **Atualize ao fechar uma decisão ou terminar uma etapa.**

_Última atualização: 2026-12-28_

## Em uma frase
ERP aberto (AGPL-3.0) para livrarias de casas espíritas: catálogo com autoria espiritual/mediúnica, estoque,
consignação, PDV e caixa. Piloto no Amazonas.

## Estado atual
- Projeto Spring Boot com a fundação da Fase 0; os módulos de negócio ainda não foram criados.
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
Não há decisão pendente. O contador orientou que o piloto pode usar o PDV Não Fiscal (livro sem imposto), e o
modelo de aviso de privacidade foi aprovado. Próximo passo: Fase 0 do [TASKS](../TASKS.md).

## Histórico
- 2026-12-14: projeto criado (Spring Initializr), README e PRD iniciais.
- 2026-12-21: documentação completada (arquitetura, ADRs, modelagem, segurança, plano de testes).
- 2026-12-26: propostas de evolução em [PROPOSTAS.md](PROPOSTAS.md), aguardando aprovação; público-alvo passa a ser
  só instituições; "Localização" entra nos cadastros auxiliares.
- 2026-12-26: P01 a P10 aprovadas (P01–P04 no MVP, P05–P10 na versão 1.1).
- 2026-12-28: decididos Obra × Livro, temas, entrada por XML de NF-e, doações no MVP, pagamentos múltiplos, Cliente
  Balcão, preferências (saldo negativo, ordem de baixa, validade de reserva, permissões), perfil Caixa e paleta.
- 2026-12-28: ADR-004 a ADR-008 aceitas.
- 2026-12-28: piloto em VPS, desenvolvimento local, manutenção pelo desenvolvedor do projeto; criado o GUIA_DEV.md.
- 2026-12-28: decididos descontos, cancelamento, revistas e jornais, consignação no MVP, tons de cor, PDV Fiscal e Não
  Fiscal, DPO, alertas, importação com planilha modelo, ADR-012, 2FA opcional e retenção de reservas.
- 2026-12-28: histórico de cadastros e preços, backup e restauração (ADR-014), PDV Fiscal após o MVP, CPF opcional na
  nota; monitoramento proposto (ADR-013).
- 2026-12-28: aprovados o monitoramento (ADR-013) e as metas não funcionais; NFC-e confirmada como requisito legal,
  logo após o MVP.
- 2026-12-28: fundação da Fase 0 (compose, dependências, CI, layout e componentes) no branch `feat/fase-0`.
- 2026-12-28: contador orientou piloto com PDV Não Fiscal; LGPD (encarregado e aviso) aprovada.
