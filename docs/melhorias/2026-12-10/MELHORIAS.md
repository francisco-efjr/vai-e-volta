# Vai&Volta 2.0: o TCC de 2021 virou um app de 2026

Branch `melhoria/2026-12-10-app-2026`, a partir de `main` (`ca615cc`). Local, sem push.

## Resumo

O app de 2021 usava Activities com XML e dependia do Firebase para tudo. Era preciso ter conta real até para abrir a primeira tela. A versão 2.0 é uma reescrita completa:

- **Stack:** Kotlin 2.4, Jetpack Compose com Material 3, Hilt, Room como fonte da verdade e Navigation 3.
- **Design system próprio:** método Mo baile adaptado ao Material 3, com as cores do logo, modo escuro, alto contraste e movimento reduzido.
- **Fluxo completo de empréstimo:**
  - Etapas: pedido, aprovação ou recusa, entrega, devolução e cancelamento.
  - Diária e multa por atraso em centavos, com preço congelado no pedido.
  - Calendário que bloqueia datas já reservadas.
- **Outras funções:** fotos do objeto (câmera ou galeria, guardadas no aparelho), chat por empréstimo, busca com filtros, favoritos e avaliações.
- **Sem servidor:** a Conta Demo entra com um toque e traz dados de exemplo.
- **Firebase opcional:** fica desligado por padrão. Só liga se houver `google-services.json` e o usuário ativar a sincronização no Perfil, e nunca envia nome, telefone ou fotos.

O pedido era amplo ("transforme em um app de 2026") e o usuário aprovou a troca de stack e a reescrita das regras. Por isso o teto de 6 melhorias e ~600 linhas do protocolo não se aplica. A exceção está registrada no `CONFORMIDADE.md`.

## Linha de base × depois

| Item | Antes (`main`) | Depois (branch) |
| --- | --- | --- |
| Build debug | Passava (após os ajustes de 2026-12) | `assembleDebug` passa |
| Build release (R8) | Não testado | `assembleRelease` passa, APK de 3,2 MB; testado no emulador sem crash |
| Testes de unidade | 1 (exemplo do template) | 29, 0 falhas |
| Testes instrumentados | 1 (exemplo do template) | 12, 0 falhas (emulador API 36) |
| Lint | Não rodado | 0 erros; avisos restantes listados no `CONFORMIDADE.md` |
| Telas | 9 Activities com XML | 15 destinos Compose, 1 Activity |
| Código | Java/Kotlin legado com Firebase obrigatório | +6.714 / −8.718 linhas em 185 arquivos |

## Melhorias

| ID | Área | Problema antes | Mudança | Antes → depois | Como foi provado | Commit |
| --- | --- | --- | --- | --- | --- | --- |
| M-01 | Build | Gradle Groovy, versões de 2021, sem catálogo | Gradle 9.3, AGP 9.1, Kotlin 2.4, catálogo `libs.versions.toml`, Kotlin DSL; Firebase só aplicado se houver `google-services.json` | Não compilava sem a chave → compila em qualquer máquina | `assembleDebug` e `assembleRelease` | `02aff0a` |
| M-02 | Design | Cores e medidas soltas no XML, sem modo escuro | Design system em `designsystem/`: cores em 3 camadas (marca → pares acessíveis → esquemas claro, escuro e alto contraste), espaçamento de 4 dp, raios concêntricos, movimento com mola que respeita "remover animações", status sempre com ícone + cor + texto | Sem tema → 4 esquemas, contraste AA medido | Tabela de contraste no `CONFORMIDADE.md`; telas no emulador em claro, escuro e fonte 150% | `6a7d304` |
| M-03 | Dados | Firebase obrigatório; CPF e senha em texto no modelo | Room com 7 tabelas; senha com PBKDF2 (120 mil iterações, sal aleatório); CPF removido; dinheiro em centavos; semente com 3 usuários, 12 objetos e 5 empréstimos em estados diferentes; sincronização Firestore opcional e sem dados pessoais | Dados só na nuvem → tudo no aparelho, nuvem opcional | `LoanRepositoryTest` (Room em memória) e `SecurityAndValidationTest` | `36bd750` |
| M-04 | Funcionalidades | Cadastro e lista simples, sem fluxo de empréstimo | Telas Compose: Início com "Para resolver agora", Busca com filtros e ordenação, Detalhe com galeria, Pedido em 2 passos com calendário, Detalhe do empréstimo com linha do tempo e ações, Chat, Anunciar/Editar com até 5 fotos, Perfil, Meus anúncios, Favoritos, Editar perfil, Alterar senha | Cadastro de objeto → ciclo completo de empréstimo | Roteiro manual no emulador (seção "Verificado" do `COMO-TESTAR.md`) e `LoginScreenTest` | `07b4adb` |
| M-05 | Testes | Só os exemplos do template | Regras de preço e estados, segurança e validação, ViewModel de login, prioridade da Início, repositório com Room, tela de login | 2 → 37 testes (41 após M-08) | `testDebugUnitTest` 27/27; `connectedDebugAndroidTest` 10/10 | `558612c` |
| M-06 | Bug | Abrir o app e tocar em "Conta Demo" logo em seguida derrubava o app (`UNIQUE constraint failed: users.email`): duas sementes corriam ao mesmo tempo | `SeedData.seedIfEmpty()` passa a usar `Mutex` | Crash → entra normalmente | G2: `semente_concorrente_nao_duplica` falhou sem o mutex e passou com ele | `2260f4e` |
| M-08 | Revisão | 9 achados do revisor independente (`revisao/revisor-independente.md`) | Preço com "." do teclado numérico, aprovar/entregar com data vencida, `setActive` sem dono, aba que pulava, erro ao salvar, fotos órfãs, filtro por categoria e regras de backup | 7 corrigidos, 2 viraram decisão pendente | 4 testes novos, vermelho → verde | ver `git log` |
| M-07 | Polimento | Achados no teste manual | Voltar do sistema no passo 2 do pedido volta ao calendário; "Cancelar Pedido" para quem pediu; botões sobre a foto com fundo; "1 visualização" no singular; contato aguenta fonte em 150% | 5 desvios → corrigidos | Emulador, antes e depois | `c8bf276` |

## Propostas descartadas

- **Login real com Firebase Auth:** o pedido foi "base local com esse mocky de login". O cadastro local com hash de senha cobre o uso sem servidor.
- **Pagamento dentro do app:** fora do escopo e com risco regulatório. O app mostra o valor, e o pagamento é combinado entre as pessoas.
- **Notificações push:** dependem de servidor. A Início e o selo na aba Empréstimos fazem esse papel localmente.
- **targetSdk 37:** fica em 36 até o Android 17 sair do beta. O compileSdk 37 é exigido pelo Compose 1.12.

## Decisões pendentes

1. **Enviar a branch ao GitHub** (`git push -u origin melhoria/2026-12-10-app-2026`) e abrir um PR para `main`. Precisa da sua aprovação.
2. **Conta Demo no release:** está ligada (`DEMO_LOGIN=true`) para o app funcionar de cara. Para publicar na loja, desligue em `app/build.gradle.kts`.
3. **Sincronização Firebase:** o código está pronto, mas não foi testado contra um projeto real. Antes de ativar, adicione Firebase Auth anônimo e regras por `uid` no Firestore (achado R-05).
4. **Publicar na loja:** keystore própria, `applicationId` definitivo no lugar de `com.example` e Conta Demo desligada (achado R-04).

## Próximos passos

- Tela de perfil público de outro usuário, com as avaliações recebidas.
- Lembrete local (WorkManager) um dia antes da devolução.
- Testes de tela para o pedido e o detalhe do empréstimo (Compose UI test).
- Tradução do calendário: hoje ele segue o idioma do sistema.
