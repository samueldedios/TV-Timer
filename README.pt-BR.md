![Pausa TV: tempo de TV com regras claras](docs/img/banner-pt-BR.png)

[Español](README.md) | [English](README.en.md) | **Português**

# Pausa TV

**Ajuda mães e pais a controlar o tempo e os apps da TV box.**

Você define a regra uma vez e a TV cumpre: avisa antes de acabar, mostra uma tela de "Volte em 2 horas" e só desbloqueia com o seu PIN. Para Android TV e Google TV. Sem conta e sem anúncios. Os dados ficam na TV, a menos que você ative o envio para o seu próprio servidor.

> Versão 2.3, em testes. As regras de tempo têm testes automáticos, mas o app ainda não foi validado em uma TV real.

## Telas

| | |
|:---:|:---:|
| ![Bloqueio ao fim da sessão](docs/img/pt-BR/bloqueo.png)<br>Bloqueio ao fim da sessão | ![PIN dos pais](docs/img/pt-BR/pin.png)<br>PIN dos pais |
| ![Tempo extra com PIN](docs/img/pt-BR/tiempo-extra.png)<br>Tempo extra com PIN | ![Menu principal](docs/img/pt-BR/menu.png)<br>Menu principal |
| ![Limite por app](docs/img/pt-BR/limites.png)<br>Limite por app | ![Resumo de hoje](docs/img/pt-BR/hoy.png)<br>Resumo de hoje |

<sub>Recriações feitas a partir do código do app, com dados de exemplo. Não são capturas de uma TV; serão substituídas com <code>docs/capturas.sh</code>.</sub>

## Recursos

- **YouTube em sessões:** 30 minutos de uso e 2 horas de pausa com a TV inteira bloqueada. Os dois tempos podem ser alterados.
- **Limite diário por app**, de 15 em 15 minutos. Em zero, o app fica bloqueado. O horário pode ser igual todos os dias, dividido entre semana e fim de semana, ou diferente a cada dia.
- **Tempo total de TV** por dia.
- **Hora de dormir**, com horários separados para as noites de domingo a quinta e de sexta e sábado.
- **Mais um programa:** contagem de 5 minutos a 2 horas e depois a TV bloqueia.
- **Bloquear a TV agora**, até digitar o PIN.
- **Tempo extra** de 15, 30 ou 60 minutos na tela de bloqueio, com PIN.
- **Avisos** quando faltam 5 minutos e 1 minuto.
- **Shorts e canais:** bloquear Shorts, bloquear canais ou permitir só os marcados.
- **Português, espanhol e inglês:** segue o idioma da TV ou o que você escolher em **Idioma**. Outros idiomas usam o inglês.
- **Resumo de hoje:** tempo usado, tempo restante e pausas de cada app.
- **Medição opcional no seu home lab:** API própria com Prometheus e Home Assistant. Veja [servidor](servidor/README.md) (em espanhol).
- O dia reinicia às 4:00 (configurável). Mudar a hora manualmente não zera os limites.
- Se a Acessibilidade for desativada, os apps com limite ficam bloqueados pelo resto do dia (requer as permissões de reserva).

## Baixar

| | [Direta](https://github.com/samueldedios/TV-Timer/raw/main/apk/PausaTV-2.3-directa.apk) | [Completa](https://github.com/samueldedios/TV-Timer/raw/main/apk/PausaTV-2.3.apk) |
|---|---|---|
| Instalação | Na TV, sem computador | Com computador e `adb` |
| Limites, hora de dormir, sessões, PIN e tempo extra | Sim | Sim |
| Shorts, canais e contagem de pausas | Não | Sim |
| Bloqueio do botão Início na tela de bloqueio | Não; a tela continua por cima | Sim |
| Permissões | Sobrepor a outros apps e Acesso ao uso | Também Acessibilidade e notificações |

São versões de teste para Android 5.1 ou posterior. Certificado de assinatura, SHA-256: `1eec33f5758c36ed4bfb35b535b00ef318ecbcd7fc2cd9e759c508629240c279`

## Instalar a edição direta

1. Na TV, abra `PausaTV-2.3-directa.apk` com um gerenciador de arquivos.
2. Abra o Pausa TV, crie o PIN e entre em **Permissões e PIN**.
3. Ative **Sobrepor a outros apps** e **Acesso ao uso**. O menu deve mostrar "Proteção ativa".
4. Teste em **YouTube: sessão e pausa > Testar bloqueio de 1 minuto**.

## Instalar a edição completa

1. Na TV, ative as opções do desenvolvedor e a depuração pela rede.
2. Em um computador com `adb`, baixe este repositório e execute dentro da pasta:

```
configurar-tv.bat IP_DA_TV:5555      (Windows)
./configurar-tv.sh IP_DA_TV:5555     (Linux ou macOS)
```

Com "Depuração por Wi-Fi", pareie primeiro com `adb pair IP:PORTA` e use a porta mostrada na TV.

3. Crie o PIN na TV e teste em **YouTube: sessão e pausa > Testar bloqueio de 1 minuto**.
4. Desative a depuração.

Para que ninguém altere as permissões, coloque o app **Configurações** da TV em zero em **Limites por app**.

### Se aparecer o aviso de app bloqueado para proteger o dispositivo

O Google Play Protect [bloqueia](https://developers.google.com/android/play-protect/warning-dev-guidance) apps abertos pelo navegador, por um chat ou por um gerenciador de arquivos quando eles declaram acesso à Acessibilidade ou a notificações. A edição completa precisa dos dois: instale com `configurar-tv` (adb), como indicado acima. Não é preciso desativar o Play Protect.

## Permissões

| Permissão | Para quê |
|---|---|
| Acessibilidade | Saber qual app está na tela e mostrar o bloqueio |
| Sobrepor a outros apps e Acesso ao uso | Reserva caso a Acessibilidade seja desativada |
| Notificações | Ver o título e o canal do que toca no YouTube. Não lê notificações |
| Internet | Usada só se você ativar o envio para o seu servidor. Desativada por padrão |
| Administrador (opcional) | Dificultar a desinstalação |

## Android 16 e anteriores

Funciona a partir do Android 5.1 (API 22) e tem como alvo o Android 16 (API 36). A revisão está em [docs/ANDROID-16.md](docs/ANDROID-16.md) (em espanhol).

## Limitações conhecidas

- **A detecção de Shorts é aproximada:** o Android não informa se um vídeo é um Short. São bloqueados vídeos de até 61 segundos ou com `#short` no título, então alguns vídeos curtos comuns também são bloqueados e Shorts mais longos podem passar.
- As regras de canais dependem de o app do YouTube informar o nome do canal.
- O tempo conta com o app aberto, mesmo em pausa. O YouTube dentro de um navegador não é detectado.
- Uma restauração de fábrica remove o app.

## Se esquecer o PIN

`adb uninstall pe.homelab.pausatv` (se você ativou o administrador, remova-o antes nas configurações de segurança da TV).

## Compilar

No Ubuntu, `./compilar.sh` executa os testes e gera `PausaTV.apk`. A primeira execução cria `clave.jks`. Guarde esse arquivo: sem ele não é possível atualizar um app já instalado. Ele não é enviado ao repositório.
