# CONFORMIDADE: Vai&Volta 2.0

- **Data:** 2026-12-10
- **Projeto:** `vai-e-volta-developer`, branch `melhoria/2026-12-10-app-2026`
- **Contextos:** C0 + mobile Android + UX/UI (Mo baile adaptado) + dados locais + segurança
- **Modo:** proporcional
- **Executor:** Claude Code (Opus 5.5)
- **Verificador independente:** subagente revisor, sem acesso a segredos (`revisao/revisor-independente.md`)
- **Responsável humano:** dono do repositório
- **Uso de IA:** todo o código, os testes e os documentos desta branch foram gerados por IA e verificados com build, testes e uso no emulador.

## Portões

| Portão | Resultado | Evidência |
| --- | --- | --- |
| G0 Ativação | Atendido | Protocolo do brain-of-agent (modo melhoria §3.1) seguido desde o plano |
| G1 Pedido e plano | Atendido | Pedido no chat; escolhas do usuário: público sem a chave, Compose completo, Mo baile adaptado, as 4 frentes de funcionalidade, local + Firebase opcional |
| G2 Oráculo | Atendido | Bug M-06: `semente_concorrente_nao_duplica` vermelho sem o `Mutex` e verde com ele. Achados R-01 a R-03 do revisor: testes vermelhos antes, verdes depois. Suíte: 41 testes, 0 falhas |
| G3 Ambiente | Atendido | JDK JBR 21 do Android Studio, Gradle 9.3.1, emulador API 36 |
| G4 Destrutivo | N/A | Nada apagado fora da branch. O código legado foi removido só na branch, e `main` continua intacta |
| G5 Produção | N/A | Sem deploy nem publicação. Push só com aprovação |
| G6 Entrega | Atendido | Este arquivo, `MELHORIAS.md` e `COMO-TESTAR.md` |

## Requisito a requisito

| Requisito do pedido | Status | Evidência |
| --- | --- | --- |
| Subir para o git | Passou | Repositório público `vai-e-volta`, `main` em `ca615cc`, sem `google-services.json` (ignorado pelo `.gitignore`) |
| Aplicar as boas práticas do brain-of-agent | Passou | Branch local, 1 commit por melhoria, teste antes da correção (G2), revisor independente, estes três documentos |
| Design | Passou | Design system Mo baile adaptado (`designsystem/`); contraste medido abaixo; telas conferidas em claro, escuro e fonte 150% |
| Funcionalidades | Passou | Fluxo de empréstimo, fotos, chat, busca, favoritos e avaliações; roteiro do `COMO-TESTAR.md` passos 1 a 8 |
| Base local com o login mock | Passou | Room + "Entrar com a Conta Demo"; funciona sem rede e sem Firebase |
| App de 2026 | Passou | Compose BOM 2026.09, Navigation 3, Kotlin 2.4, edge-to-edge, splash API, ícone monocromático, voltar preditivo |
| Firebase opcional | Parcial | Código e chave de ativação prontos; não testado contra um projeto real |

## Contraprova

- Revisor independente (subagente somente leitura): aprovado com ressalvas, 9 achados; 7 corrigidos e 2 em decisão pendente. Relatório em `revisao/revisor-independente.md`.

## Contraste (WCAG 2.2, mínimo 4,5:1 para texto)

| Tema | Par | Cores | Razão |
| --- | --- | --- | --- |
| Claro | Texto principal | #211A16 / #FFF8F4 | 16,3:1 |
| Claro | Texto secundário | #53433B / #FFF8F4 | 8,9:1 |
| Claro | Preço e links | #B23A08 / #FFF8F4 | 5,7:1 |
| Claro | Botão principal | #FFFFFF / #B23A08 | 6,0:1 |
| Claro | Chip ativo | #00201B / #A6F2E3 | 13,4:1 |
| Claro | Erro | #BA1A1A / #FFF8F4 | 6,1:1 |
| Claro | Selo "Aguardando" | #261A00 / #FFE08F | 13,3:1 |
| Claro | Selo "Devolvido" | #002109 / #C8F2CC | 13,9:1 |
| Escuro | Texto principal | #F0DFD8 / #1A120E | 14,3:1 |
| Escuro | Texto secundário | #D8C2B8 / #1A120E | 10,8:1 |
| Escuro | Preço e links | #FFB59A / #1A120E | 10,8:1 |
| Escuro | Botão principal | #5C1A00 / #FFB59A | 7,7:1 |
| Escuro | Chip ativo | #A6F2E3 / #005045 | 7,4:1 |
| Escuro | Erro | #FFB4AB / #1A120E | 10,9:1 |
| Marca | Laranja do logo | #FF4E0A / #FFF8F4 | 3,1:1: **reprova para texto**, por isso só aparece no logo e no ícone |

## Checklist Mo baile (adaptado ao Material 3)

- [x] Cores em 3 camadas: marca → pares acessíveis → esquema do tema.
- [x] Modo escuro e alto contraste. O alto contraste vem de `UiModeManager.contrast` no API 34+.
- [x] Espaçamento em grade de 4 dp; alvo de toque de 48 dp no mínimo.
- [x] Raios concêntricos (chip 8, campo 12, cartão 16, folha 28).
- [x] Movimento com mola. "Remover animações" troca por corte seco.
- [x] Estado nunca só por cor: selo com ícone + cor + texto, e semântica "Status: X" para leitor de tela.
- [x] Números tabulares em preço e telefone.
- [x] Títulos de seção marcados como cabeçalho para o TalkBack.
- [ ] Vidro e transparências do macOS: fora, por decisão do usuário ("Mo baile adaptado").

## Exceções

| Regra | Motivo | Risco aceito | Quem decidiu | Revisar quando |
| --- | --- | --- | --- | --- |
| Teto de 6 melhorias / ~600 linhas (§3.1 passo 4) | Pedido de reescrita completa ("transforme em um app de 2026") | Diff grande (185 arquivos) para revisar | Usuário, ao escolher "Compose completo" | Em PRs futuros, voltar ao teto |
| Troca de stack e de regra de negócio exigem aprovação | Aprovado no chat: Compose completo; CPF removido; diária e multa; fluxo de estados | Dados da versão 2021 não migram (banco novo) | Usuário, nas respostas às perguntas | Se houver usuários reais da versão antiga |
| Validação funcional com Playwright (§3.2) | App Android nativo sem superfície web | Sem matriz Playwright | N/A objetivo | Nunca, enquanto for nativo |

## Avisos de lint mantidos

| Aviso | Por quê |
| --- | --- |
| GradleDependency / NewerVersionAvailable | Versões estáveis escolhidas de propósito; por exemplo, Hilt 2.60.1 em vez da 2.61, recém-lançada |
| OldTargetApi | targetSdk 36 até o Android 17 sair do beta |
| UnusedAttribute (`enableOnBackInvokedCallback`) | Ignorado abaixo do API 33, sem efeito colateral |
| DataExtractionRules | `allowBackup=false` e regras de extração já excluem o banco; o aviso pede `fullBackupContent`, irrelevante com backup desligado |

## Pendências humanas

- [ ] Aprovar o push da branch e o PR para `main`.
- [ ] Decidir se a Conta Demo fica ligada no release; keystore e `applicationId` para a loja (R-04).
- [ ] Antes de ligar a sincronização: Firebase Auth anônimo e regras por `uid` (R-05).
- [ ] Aprovar o envio dos aprendizados ao brain-of-agent (§8.3).

## Não verificado

- TalkBack de ponta a ponta, alto contraste do sistema e movimento reduzido: implementados, mas não testados no emulador.
- Galeria com várias fotos: só a câmera foi testada.
- Firebase real.

## Resumo para o chat

`Guia: contextos C0+mobile+UX+dados+segurança · requisitos 7 (6 passaram, 1 parcial) · exceções 3 · pendências humanas 4 · conformidade: docs/melhorias/2026-12-10/CONFORMIDADE.md`
