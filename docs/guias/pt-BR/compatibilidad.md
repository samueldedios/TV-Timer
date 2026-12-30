# Permissões e compatibilidade

[← Voltar à página inicial](../../../README.pt-BR.md)

## Permissões

| Permissão | Para quê |
|---|---|
| Acessibilidade | Saber qual app está na tela e mostrar o bloqueio |
| Sobrepor a outros apps e Acesso ao uso | Reserva caso a Acessibilidade seja desativada |
| Notificações | Ver o título e o canal do que toca no YouTube. Não lê notificações |
| Internet | Controle web dentro da sua rede e envio ao seu servidor. Os dois vêm desligados. A hora é pedida a um servidor público; dá para desligar. Se você puser sua cidade, também a temperatura de open-meteo.com |
| Instalar apps | Só para que o TV Timer instale suas próprias versões novas, quando você pede |
| Administrador (opcional) | Dificultar a desinstalação |

## Compatibilidade

| Aparelho | Recém-instalado | Com todas as funções |
|---|---|---|
| Google TV e Android TV, Android 5.0 a 16 (TCL, Sony, Xiaomi, Hisense, Philips, Chromecast, Onn) | Sim | Sim |
| TV box com Android comum (Amlogic, Rockchip, Allwinner) | Sim; às vezes é preciso dar as permissões com `configurar-inicio` | Sim |
| Aparelhos com pouca memória e Android 10 ou posterior | Não: o Android não permite sobrepor a outros apps | Sim |
| Fire TV com Fire OS | Permissões só com `adb` | Permissões só com `adb` |
| Samsung (Tizen), LG (webOS), Roku, Fire TV com Vega OS | Não usam apps Android | Não |

É o que o projeto do app prevê; só foi visto funcionando em uma TCL. Ele se adapta a 720p, 1080p e 4K mesmo que o aparelho declare densidade de tablet. Não tem código nativo, então serve em ARM de 32 e 64 bits e em x86. Funciona com controle de setas, teclado, controle de jogo, mouse e ponteiro.

## Android 16 e anteriores

Funciona a partir do Android 5.0 (API 21) e tem como alvo o Android 16 (API 36). A revisão está em [docs/ANDROID-16.md](../../../docs/ANDROID-16.md) (em espanhol).
