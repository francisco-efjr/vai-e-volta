# Revisão independente

- **Revisor:** subagente separado do implementador, somente leitura, sem acesso a `google-services.json`, `local.properties` ou chaves.
- **Escopo:** diff `main...melhoria/2026-12-10-app-2026`.
- **Veredito:** Aprovado com ressalvas.

## Achados e tratamento

| # | Severidade | Onde | Problema | Cenário que falha | Tratamento |
| --- | --- | --- | --- | --- | --- |
| R-01 | Média | `domain/LoanPricing.kt` (`parseBrlToCents`) | O "." era tratado sempre como separador de milhar | No teclado numérico, "15.50" virava R$ 1.550,00; valores enormes davam a volta no `Long` sem aviso | **Corrigido.** Ponto único com até 2 dígitos depois vira decimal, e o teto é R$ 10.000,00. Testes: `ponto do teclado numerico vale como virgula` e `valor absurdo e recusado` (vermelho → verde) |
| R-02 | Média | `data/repository/LoanRepository.kt` (`perform`) | Aprovar e entregar não olhavam a data | Pedido aprovado depois da data de retirada já nascia atrasado e cobrando multa | **Corrigido.** Aprovar exige retirada ≥ hoje; entregar exige devolução ≥ hoje; recusar e cancelar continuam livres. Teste `nao_aprova_nem_entrega_com_data_vencida` (vermelho sem a regra, verde com ela) |
| R-03 | Média | `data/repository/ItemRepository.kt` (`setActive`) | Única mutação sem checar o dono no repositório | Hoje não dava para explorar, porque a UI protege; com sync ligado, iria para a nuvem | **Corrigido.** `setActive(userId, …)` com `require(dono)`. Teste `so_o_dono_pausa_o_anuncio` |
| R-04 | Média | `app/build.gradle.kts` | Release assinado com a chave de debug, `applicationId com.example`, demo ligada | Não pode ir para a Play Store assim | **Decisão pendente do dono.** Para portfólio está ok; para a loja, criar keystore própria lida de variáveis de ambiente, trocar o `applicationId` e desligar a demo |
| R-05 | Média | `data/sync/FirestoreSync.kt` | Sem Firebase Auth: as regras teriam de aceitar escrita anônima; `set()` assíncrono não era observado | Projeto Firebase aberto a qualquer um | **Decisão pendente do dono.** A sincronização vem desligada por padrão. Antes de ligar: Auth anônima e regras por `uid` |
| R-06 | Baixa | `ui/loan/LoanViewModels.kt` (`LoansViewModel`) | A aba inicial era recalculada a cada mudança da lista | Depois de aprovar o último pedido, a lista pulava de "Emprestei" para "Peguei" | **Corrigido.** A aba inicial é fixada na primeira emissão |
| R-07 | Baixa | `ui/item/EditItemViewModel.kt`, `ui/profile/ProfileViewModels.kt` | Erro ao salvar não era tratado | O botão ficava girando ou o app fechava | **Corrigido.** Erro vira mensagem, e o botão volta. Estado do formulário em `SavedStateHandle`: próximo passo |
| R-08 | Baixa | `data/media/PhotoStorage.kt`, `EditItemViewModel.kt` | Fotos órfãs | Foto tirada do anúncio e temporário da câmera ficavam no disco | **Corrigido.** Fotos removidas são apagadas depois de salvar, e o cache da câmera é limpo após cada importação |
| R-09 | Baixa | `data/local/Daos.kt`, `res/xml/data_extraction_rules.xml` | Filtro por categoria mostrava os próprios anúncios; a transferência entre aparelhos levava sessão e fotos sem o banco | Inconsistência na busca; sessão apontando para usuário inexistente no aparelho novo | **Corrigido.** Mesmo filtro da busca; backup e transferência excluem banco, preferências e arquivos. O "CPF" saiu do comentário. `isLent` ignorar APPROVED é intencional: o selo diz "Emprestado agora" |

## O que o revisor destacou como bom

- A regra de estados fica num lugar só (`LoanRules`), usada pela UI e pelo repositório, e o papel é decidido dentro da transação.
- Preço congelado no pedido, intervalo fechado sem off-by-one e tudo em centavos.
- PBKDF2 com 120 mil iterações e sal de 16 bytes, comparação em tempo constante, e-mail único sem diferenciar maiúsculas.
- `allowBackup=false`, FileProvider restrito, fotos só no armazenamento interno.
- Acessibilidade: estrelas como grupo de rádio, erro em `liveRegion`, alvos de 48 dp, confirmação em ações destrutivas.

## Não verificado pelo revisor

O revisor não rodou os testes instrumentados nem o release, porque o emulador estava em uso. Os dois foram rodados pelo orquestrador (ver `COMO-TESTAR.md`).
