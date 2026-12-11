# Como testar o Vai&Volta 2.0

## Pré-requisitos

- **Android Studio** recente, com o JDK embutido (JBR 21). Não é preciso instalar outro JDK.
- **Android SDK** com a plataforma 37 (compileSdk) e um emulador ou aparelho com Android 8.0 (API 26) ou superior. O teste foi feito no Android 16 (API 36).
- **`google-services.json`:** não é necessário. Sem ele, o app roda 100% local. Com ele em `app/`, aparece a opção "Sincronizar com a nuvem" no Perfil.
- Conta: toque em **Entrar com a Conta Demo**. Não precisa de senha.

## Comandos

Rode da raiz do projeto. No macOS, para usar o JDK do Android Studio:

```bash
export JAVA_HOME="/Applications/Android Studio.app/Contents/jbr/Contents/Home"
```

No Windows (PowerShell):

```powershell
$env:JAVA_HOME = "C:\Program Files\Android\Android Studio\jbr"
```

| O quê | bash | PowerShell | Esperado |
| --- | --- | --- | --- |
| Build debug | `./gradlew assembleDebug` | `.\gradlew.bat assembleDebug` | BUILD SUCCESSFUL |
| Instalar no emulador | `./gradlew installDebug` | `.\gradlew.bat installDebug` | Installed on 1 device |
| Testes de unidade | `./gradlew testDebugUnitTest` | `.\gradlew.bat testDebugUnitTest` | 29 testes, 0 falhas |
| Testes no emulador | `./gradlew connectedDebugAndroidTest` | `.\gradlew.bat connectedDebugAndroidTest` | 12 testes, 0 falhas (desinstala o app no fim) |
| Lint | `./gradlew lintDebug` | `.\gradlew.bat lintDebug` | 0 erros |
| Release (R8) | `./gradlew assembleRelease` | `.\gradlew.bat assembleRelease` | `app/build/outputs/apk/release/app-release.apk` |

Relatórios:

- Testes: `app/build/reports/tests/testDebugUnitTest/index.html`
- Testes instrumentados: `app/build/reports/androidTests/connected/debug/index.html`
- Lint: `app/build/reports/lint-results-debug.html`

## Roteiro manual

A data de hoje no aparelho define os estados da semente. A serra, por exemplo, aparece sempre com 2 dias de atraso.

1. **Entrar.** Toque em "Entrar com a Conta Demo". A Início mostra "Olá, Alex" e "Para resolver agora" com 3 cartões: devolver a serra (vermelho), João pediu a barraca e retirar a JBL.
2. **Atraso e multa.** Toque em "Devolva Serra tico-tico". Esperado: 9 diárias × R$ 18,00 = R$ 162,00, mais 2 dias de atraso × R$ 6,00 = R$ 12,00, total R$ 174,00.
3. **Chat.** No mesmo empréstimo, toque em "Conversa", escreva e envie. A mensagem aparece na hora, e o teclado não cobre o campo.
4. **Aprovar.** Na Início, toque em "João pediu Barraca de camping" e depois em "Aprovar Pedido", e confirme. O status muda para Aprovado, e as ações passam a ser "Confirmar Entrega" e "Cancelar Empréstimo".
5. **Pedir emprestado.**
   - Busque "fura", abra a Furadeira Bosch e toque em "Pedir Emprestado".
   - Escolha 3 dias. O rodapé mostra 3 diárias × R$ 15,00 = R$ 45,00.
   - Toque em "Continuar". O voltar do sistema leva de volta ao calendário.
   - Toque em "Enviar Pedido". O status fica "Aguardando resposta", e o botão é "Cancelar Pedido".
6. **Anunciar com foto.**
   - Na Início, toque em "Anunciar Objeto" e depois em "Câmera" (ou "Galeria").
   - Preencha nome, categoria, descrição, diária e multa, e toque em "Publicar Anúncio".
   - O anúncio abre com a foto, e o contador em Perfil → Meus anúncios aumenta.
7. **Avaliar.** Em Empréstimos → Peguei → Prancha de surf (devolvida), escolha as estrelas e envie. Aparece "Sua avaliação".
8. **Conta nova.**
   - Saia em Perfil → Sair e toque em "Criar Conta" com dados fictícios. A conta entra direto.
   - Troque a senha em Perfil → Alterar senha, saia e entre com a senha nova.
9. **Acessibilidade.**
   - Ative o tema escuro e a fonte em 150% (Configurações → Tela).
   - Os textos não se cortam, e o contato do empréstimo fica com o nome e o telefone numa linha e os botões embaixo.
   - Com "Remover animações" ativo, as transições ficam instantâneas.

## Verificado nesta sessão (2026-12-10, emulador Medium Phone API 36.1)

- **Passou:**
  - Build debug e release, lint, 29 testes de unidade e 12 instrumentados.
  - Passos 1 a 7 do roteiro.
  - Passo 8: cadastro, troca de senha e entrada com a senha nova.
  - Passo 9: tema escuro e fonte 150%.
  - Release com R8: entrar, busca, empréstimos e detalhe, sem crash.
- **Não verificado no emulador:**
  - Mensagem de erro com a senha antiga. A automação de digitação ficou instável, mas o caso está coberto pelo teste `senha errada mostra o erro do repositorio`.
  - Galeria com várias fotos (testado só com a câmera).
  - Alto contraste do sistema.
  - TalkBack.
  - Movimento reduzido.
- **Não verificado em nenhum ambiente:** sincronização com um projeto Firebase real (não há `google-services.json` nesta máquina para o teste).

## Como desfazer

```bash
git switch main
```

Para apagar a branch local:

```bash
git branch -D melhoria/2026-12-10-app-2026
```

Para limpar os dados do app no emulador:

```bash
adb shell pm clear com.example.vaivoltaapp
```
