![TV Timer: app para controlar o uso de telas das crianças](docs/img/banner-pt-BR.png)

[Español](README.md) | [English](README.en.md) | **Português**

# TV Timer

**App para controlar o uso de telas das crianças.**

Você define a regra uma vez e a TV cumpre: avisa antes de acabar, mostra uma tela de "Volte em 2 horas" e só desbloqueia com o seu PIN. Para Android TV e Google TV. Sem conta e sem anúncios. Os dados ficam na TV, a menos que você ative o envio para o seu próprio servidor.

> Versão 3.36, em testes. Em uma TCL com Google TV, a instalação, o bloqueio e a tela escurecida já foram vistos funcionando. O início automático também funciona nessa TV e o bloqueio se mantém; falta testar uma queda de energia. Outros modelos não foram testados. As regras de tempo têm testes automáticos. O que cada versão trouxe: [CHANGELOG.md](CHANGELOG.md) (em espanhol).

## Telas para crianças

| | |
|:---:|:---:|
| ![Hora de uma pausa: brincar](docs/img/pt-BR/n-pelota.gif)<br>Hora de uma pausa: brincar | ![Pintar](docs/img/pt-BR/n-pintar.gif)<br>Pintar |
| ![Andar de bicicleta, com capacete](docs/img/pt-BR/n-bicicleta.gif)<br>Andar de bicicleta, com capacete | ![Patinar](docs/img/pt-BR/n-patines.gif)<br>Patinar |
| ![Ler uma história](docs/img/pt-BR/n-libro.gif)<br>Ler uma história | ![Dançar](docs/img/pt-BR/n-baile.gif)<br>Dançar |
| ![Hora de dormir](docs/img/pt-BR/n-dormir.gif)<br>Hora de dormir | ![Pedir ajuda a um adulto](docs/img/pt-BR/n-adulto.png)<br>Pedir ajuda a um adulto |
| ![Contagem final de 10 segundos](docs/img/pt-BR/n-final.gif)<br>Contagem final de 10 segundos | ![Entrada ao ligar a TV](docs/img/pt-BR/n-intro.gif)<br>Entrada ao ligar a TV |
| ![Cronômetro sobre o YouTube](docs/img/pt-BR/n-cronometro.png)<br>Cronômetro sobre o YouTube | ![Cronômetro nos últimos 5 minutos](docs/img/pt-BR/n-cronometro-5.png)<br>Cronômetro nos últimos 5 minutos |
| ![De dia, tema claro](docs/img/pt-BR/n-claro.png)<br>De dia, tema claro | ![À noite, tema escuro](docs/img/pt-BR/n-oscuro.png)<br>À noite, tema escuro |

## Primeira configuração

Ao instalar, o gato e a ursinha guiam os pais: boas-vindas, PIN e quatro passos. Dá para sair e continuar depois, ou repetir com o botão **Assistente** do menu.

| | |
|:---:|:---:|
| ![Boas-vindas](docs/img/pt-BR/guia-0.png)<br>Boas-vindas | ![1. Perfil](docs/img/pt-BR/guia-1.png)<br>1. Perfil |
| ![2. Permissões](docs/img/pt-BR/guia-2.png)<br>2. Permissões | ![3. Tempos do YouTube e dos apps](docs/img/pt-BR/guia-3.png)<br>3. Tempos do YouTube e dos apps |
| ![4. Revisão e teste](docs/img/pt-BR/guia-4.png)<br>4. Revisão e teste |  |

## Telas para adultos

| | |
|:---:|:---:|
| ![Entrada com PIN e resumo do dia](docs/img/pt-BR/pin.png)<br>Entrada com PIN e resumo do dia | ![Permissões e PIN](docs/img/pt-BR/permisos.png)<br>Permissões e PIN |
| ![Início](docs/img/pt-BR/menu.png)<br>Início | ![Configuração rápida](docs/img/pt-BR/rapida.png)<br>Configuração rápida |
| ![YouTube: sessão e pausa](docs/img/pt-BR/youtube.png)<br>YouTube: sessão e pausa | ![Resumo de hoje](docs/img/pt-BR/hoy.png)<br>Resumo de hoje |
| ![Limites por app, com seus ícones](docs/img/pt-BR/apps.png)<br>Limites por app, com seus ícones | ![Tempo extra com PIN](docs/img/pt-BR/n-extra.png)<br>Tempo extra com PIN |
| ![Conta no lugar do PIN](docs/img/pt-BR/n-operacion.png)<br>Conta no lugar do PIN | ![PIN ou conta](docs/img/pt-BR/acceso.png)<br>PIN ou conta |
| ![Tela escurecida em um bloqueio longo](docs/img/pt-BR/n-reposo.png)<br>Tela escurecida em um bloqueio longo | ![Fim do tempo do dia, com o horário da semana](docs/img/pt-BR/n-limite.png)<br>Fim do tempo do dia, com o horário da semana |
| ![De dia, tema claro](docs/img/pt-BR/menu-claro.png)<br>De dia, tema claro | ![De dia, tema claro](docs/img/pt-BR/apps-claro.png)<br>De dia, tema claro |
| ![Permissões com um botão, verificadas uma a uma](docs/img/pt-BR/asistente.png)<br>Permissões com um botão, verificadas uma a uma | ![Sobre, com novidades e licença](docs/img/pt-BR/acerca.png)<br>Sobre, com novidades e licença |

<sub>As animações e os desenhos vêm do código do app; as outras telas são recriações com dados de exemplo. Não são capturas de uma TV.</sub>

## Controle web

Controle pelo celular ou PC, sem tocar na TV e sem instalar nada: a página é servida pelo próprio app.

![Controle web no celular: agora, bloqueada, histórico e regras](docs/img/pt-BR/web-celular.png)

| | |
|:---:|:---:|
| ![Ativar na TV e escanear o código](docs/img/pt-BR/web.png)<br>Ativar na TV e escanear o código | ![Estatísticas de um mês no PC](docs/img/pt-BR/web-pc.png)<br>Estatísticas de um mês no PC |

1. Na TV, abra **Controle web** e ative. Vem desligado.
2. Escaneie o código QR com o celular, na mesma rede, e escolha seu usuário e crie uma senha de 8 caracteres ou mais. O usuário fica fixo ao entrar; mude em **Regras** ou na TV.
3. Dê um nome à TV em **Controle web > Nome da TV**, por exemplo “TV Sala”. A partir daí você abre com `http://tv-sala.local:8787`, mesmo que o IP mude. Guarde esse endereço nos favoritos: a sessão dura 30 dias e se renova com o uso.

**Relatório em PDF.** Em **Estatísticas**, escolha o período e pressione **Relatório em PDF**. São até 9 lâminas para ver ou comentar em família: o principal, tempo por dia, apps, horas, dias da semana, bloqueios e três perguntas para conversar. É montado no seu navegador; nenhum dado sai da sua rede.

![Relatório em PDF: capa, o principal e tempo por dia](docs/img/pt-BR/informe.png)

**Cópia do histórico.** O detalhe fica 31 dias e o resumo de cada dia, 3 anos. Em **Histórico > Cópia do histórico**, **Exportar** baixa um arquivo e **Importar** o soma à TV: serve se você reinstalar o app ou trocar de TV. Os dias repetidos não se duplicam. Não inclui as capturas.

**Desligar a TV.** Ela fica em espera, como com o botão do controle. Na edição direta precisa da Depuração USB ativada, como para reiniciar. Para ligar, use o controle.

**Se você esquecer a senha**, na TV entre em **Controle web > Esqueci a senha** e pressione OK duas vezes. O usuário, a senha e as sessões são apagados, e aparece um código para criar outros. As regras e o histórico não mudam.

**Se o nome não abrir**, use o IP que a TV mostra. Acontece em celulares com um Android antigo, ou quando o celular e a TV estão em redes separadas. Você também pode criar o nome no roteador; no MikroTik: `/ip dns static add name=tv-sala.lan address=192.168.1.50`, com o IP da TV reservado. O app aceita os finais `.local`, `.lan` e `.home.arpa`.

- **Agora:** a tela da TV **ao vivo**, o que está passando e quanto resta. Bloquear, desbloquear, dar 15, 30 ou 60 minutos, ou «mais um programa». **Zerar o contador** devolve o tempo completo do dia sem apagar estatísticas; também está na TV, em **Hoje**. Também **reiniciar a TV**: usa a depuração da própria TV, então a Depuração USB precisa ficar ativada, com a permissão aceita em **Dar permissões com um botão**.
- **Estatísticas:** tempo por dia, por app e por hora, de 7 ou 31 dias.
- **Histórico:** cada dia em uma linha do tempo, com o que se viu, a que horas e os bloqueios. Fica na TV por 31 dias, desde que você instala a 3.25.
- **Regras:** tempo de TV, sessões do YouTube, hora de dormir, limite por app e Shorts.

**Ao vivo.** Toque em **Ver ao vivo**: a imagem muda a cada segundo e meio, sem som, e não é guardada. A TV avisa quem assiste. Na edição direta, a permissão é dada uma só vez com **Permissões e PIN > Dar permissões com um botão**, sem o aviso de gravação do Android: a imagem sai pela depuração da própria TV, que precisa ficar ativada. Também dá para usar o aviso do Android, mas ele se repete a cada vez que a TV liga. A completa, com Android 11 ou posterior, não precisa disso. Alguns apps, como os de filmes, não deixam copiar o vídeo e aparecem em preto.

**Títulos e capturas.** São opcionais e vêm desligados. Guardam o título, o canal e uma miniatura WebP **por minuto**, só enquanto um app reproduz algo. Ocupam cerca de 1 MB por hora de vídeo e 150 MB no máximo: a partir daí, as mais antigas são apagadas. Se a TV tiver menos de 200 MB livres, não são guardadas. Ao ligar a TV, um aviso informa quem assiste. Os títulos precisam da **edição completa**; as capturas também funcionam na direta com a visão ao vivo ativa. Se a TV entregar o vídeo em preto, usa-se a capa publicada pelo app. Para passar da direta à completa sem perder os ajustes, execute `configurar-tv` por cima.

**Fora de casa** não responde, e não convém abrir a porta no roteador. Entre por uma VPN na sua rede, como o WireGuard. Com a TV fora da rede, a página também não responde. Mais em [SECURITY.md](SECURITY.md).

## Recursos

- **Telas para crianças:** um gato e uma ursinha convidam a brincar, pintar, andar de bicicleta, patinar, ler, dançar ou dormir, com 10 frases que se alternam. Também mostram a hora e a data. São 10 animações Lottie originais, em `animaciones/` (JSON) e `res/raw/` (dotLottie).
- **Configuração rápida:** três perfis prontos: Rígido, Equilibrado e Flexível.
- **Temas claro e escuro:** mudam conforme a hora, claro das 6:00 às 18:00. Dá para ajustar as horas ou fixar um em **Aparência**. A tela de dormir é sempre escura.
- **Informações no bloqueio:** contagem até desbloquear, a hora de voltar, o motivo e o horário permitido da semana, com o dia de hoje destacado. Sem horários definidos, mostra o que foi visto hoje.
- **Sem som atrás do bloqueio:** ao bloquear, o app de vídeo é pausado e parado. Se algo continuar tocando, a TV fica sem som, que volta ao desbloquear.
- **Cuida da tela:** após 2 minutos sem tocar no controle, o bloqueio fica preto com a hora fraca, que muda de lugar a cada minuto. Depois de mais 5 minutos fica preto total, e a edição completa põe a TV em espera (Android 9 ou posterior). Qualquer botão acende a tela. O tempo é ajustado em **Aparência**.
- **Cronômetro na tela:** enquanto o YouTube está aberto, o tempo restante aparece no canto superior direito. Fica amarelo aos 5 minutos e vermelho no último. Também pode aparecer em todos os apps ou ser desativado.
- **Registro de erros:** em **Sobre > Registro de erros** aparece o que o app fez, quando um alto-falante se conectou, se algo cobriu o bloqueio e por que a TV fechou o app. O código QR dessa tela abre o registro no celular, na mesma rede, para copiar, baixar ou enviar por WhatsApp ou e-mail. Não guarda o PIN nem quais vídeos são vistos. Anota qual app estava aberto durante um bloqueio. Os textos estão em espanhol.
- **Engrenagem no bloqueio:** direita e OK abrem os ajustes, sempre com o PIN. O bloqueio sai da frente enquanto eles são vistos e volta ao sair, ou se ninguém tocar em nada.
- **PIN ou conta de matemática:** escolha em **Permissões e PIN > Acesso de adultos**. PIN para tudo, conta para desbloquear e PIN para as configurações, ou só conta. Há dois níveis: uma multiplicação, como no YouTube Kids, ou uma equação para maiores de 12 anos. Cada erro muda a conta. Com PIN ou conta, no terceiro erro é preciso esperar 5 minutos, mesmo desligando a TV.
- **PIN ao ligar:** a TV começa bloqueada até um adulto digitar o PIN. Dá para pedir sempre, só ao reiniciar ou nunca. Depois de reiniciar, a tela aparece quando o Android termina de carregar os apps, não antes. Se houver uma pausa, a hora de dormir ou o limite do dia em curso, desligar e ligar não substitui: a contagem continua.
- **SmartTube e TizenTube incluídos:** o limite do YouTube também vale para eles e o tempo é somado. YouTube Kids e Music ficam à parte no limite diário.
- **YouTube em sessões:** 30 minutos de uso e 2 horas de pausa com a TV inteira bloqueada. Os dois tempos podem ser alterados.
- **Limite diário por app**, de 15 em 15 minutos. Em zero, o app fica bloqueado. O horário pode ser igual todos os dias, dividido entre semana e fim de semana, ou diferente a cada dia.
- **Tempo total de TV** por dia. Soma o uso de apps: a TV ligada na tela inicial não conta.
- **Hora de dormir**, com horários separados para as noites de segunda a quinta, sexta, sábado e domingo.
- **Mais um programa:** contagem de 5 minutos a 2 horas e depois a TV bloqueia.
- **Bloquear a TV agora**, até digitar o PIN.
- **Suspender a proteção:** um botão na tela de bloqueio, com PIN, deixa a TV sem limites nem bloqueios por 3 horas. O tempo se muda em **Permissões e PIN** ou na web, de 15 minutos a 12 horas. O que for visto aparece nas estatísticas, mas não gasta o tempo do dia. Avisa 5 minutos antes de voltar, e dá para retomar antes. Se a TV for desligada e ligada nesse período, continua suspensa e não pede o PIN.
- **Tempo extra** de 15, 30 ou 60 minutos na tela de bloqueio, com PIN.
- **Avisos** quando faltam 5 minutos e 1 minuto.
- **Shorts e canais:** bloquear Shorts, bloquear canais ou permitir só os marcados.
- **Português, espanhol e inglês:** segue o idioma da TV ou o que você escolher em **Idioma**. Outros idiomas usam o inglês.
- **Resumo de hoje:** tempo usado, tempo restante e pausas de cada app.
- **Medição opcional no seu home lab:** API própria com Prometheus e Home Assistant. Veja [servidor](servidor/README.md) (em espanhol).
- O dia reinicia às 4:00 (configurável). Mudar a hora ou o fuso horário não zera os limites. Ao viajar, entre uma vez com o PIN para aceitar a nova hora.
- Uma pausa voluntária tão longa quanto o descanso também renova a sessão do YouTube.
- Se a Acessibilidade for desativada, os apps com limite ficam bloqueados pelo resto do dia (requer as permissões de reserva).

## Baixar

| | [Direta](https://github.com/samueldedios/TV-Timer/raw/main/apk/TV-Timer-3.36-directa.apk) | [Completa](https://github.com/samueldedios/TV-Timer/raw/main/apk/TV-Timer-3.36.apk) |
|---|---|---|
| Instalação | Na TV, sem computador | Com computador e `adb` |
| Limites, hora de dormir, sessões, PIN e tempo extra | Sim | Sim |
| Shorts, canais e contagem de pausas | Não | Sim |
| Desligar a TV em um bloqueio longo | Não; deixa a tela preta | Sim, a partir do Android 9 |
| Bloqueio do botão Início na tela de bloqueio | Não; a tela continua por cima | Sim |
| Permissões | Sobrepor a outros apps e Acesso ao uso | Também Acessibilidade e notificações |

São versões de teste para Android 5.0 ou posterior. Certificado de assinatura, SHA-256: `a436b11e5e7193a32546c0cb86d17b3d69ab9e44e07290e435a5f79823feb9ef`

As mudanças de cada versão estão em [CHANGELOG.md](CHANGELOG.md) (em espanhol).

### Se você tinha uma versão 2.x

O app se chamava Pausa TV. Desde a 3.0 ele tem outro identificador e outra assinatura, então o Android o trata como um app novo. Anote seus limites, desinstale o anterior e instale este. É preciso criar o PIN e dar as permissões de novo. Não deixe os dois instalados: ambos bloqueariam a TV.

## Instalar a edição direta

1. Na TV, abra `TV-Timer-3.36-directa.apk` com um gerenciador de arquivos.
2. Abra o TV Timer, crie o PIN e entre em **Permissões e PIN**.
3. Ative **Sobrepor a outros apps** e **Acesso ao uso**. Ative também **Continuar ativo em segundo plano** se a TV permitir. No Android 15 ou posterior, se aparecerem bloqueados, abra Configurações > Apps > TV Timer e escolha **Permitir configurações restritas**; se a TV não oferecer essa opção, use `configurar-tv`. O menu deve mostrar "Proteção ativa".
   Ou deixe o app fazer: **Dar permissões com um botão** dá as três e verifica.
4. Teste em **YouTube: sessão e pausa > Testar bloqueio de 1 minuto**.
5. Coloque o app **Configurações** da TV em zero em **Apps**, para que ninguém retire as permissões.

### Início automático em outros aparelhos

Nas Android TV e TV box que não restringem o início, ative **Permissões e PIN > Início automático**. O app abre, uma por uma, as permissões que faltam, sem adb nem PC. Depois desligue e ligue o aparelho: ao abrir o TV Timer, você verá se funcionou. O mesmo botão desliga.

### Iniciar em segundos ao ligar uma TCL

As TVs TCL trazem o **Safety Guard**, que pode impedir que outros apps iniciem sozinhos. Siga os passos em ordem e teste depois de cada um:

1. **Quick start.** Na TV, ative **Configurações > Sistema > Energia > Quick start** (início rápido). A TV fica em espera ao desligar e o TV Timer bloqueia nesse momento, então a tela já está lá ao ligar. Gasta um pouco mais de energia em espera.
2. **Safety Guard.** Abra **Permissões e PIN > Iniciar ao ligar a TV > Abrir Safety Guard**. Entre em **Permission Shield > Auto Launch Permission**, desligue **Auto Manager** e permita o TV Timer. É necessário após uma queda de energia e para a TV não fechar o app.
3. **Se essa opção não aparecer, use o botão.** Em **Permissões e PIN > Dar permissões com um botão**, pressione **Dar e verificar permissões**. Se faltar a Depuração USB, ele leva você até ela e continua ao voltar; quando a TV perguntar, escolha **Permitir sempre**. O app dá as permissões por adb nesta mesma TV, lê cada uma de novo e marca ✓ ou ✗. Depois pressione **Reiniciar a TV e testar o início**: ao abrir o TV Timer de novo, você verá se ele iniciou sozinho. Por último, **Terminar e desligar a depuração**. Você também pode executar `configurar-inicio` em um computador. Segundo outros usuários, em algumas TCL a permissão se mantém e em outras se perde ao reiniciar ou faltar luz.
4. **Servidor em casa.** Se a permissão se perder, um contêiner pode abrir o TV Timer quando a TV liga, sem `adb`. Veja [servidor/README.md](servidor/README.md#abrir-tv-timer-al-encender-el-tv) (em espanhol).

Como reserva, o app também programa uma verificação a cada 15 minutos. **Permissões e PIN** mostra se o último reinício funcionou.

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

Para que ninguém altere as permissões, coloque o app **Configurações** da TV em zero em **Apps**.

### Se aparecer o aviso de app bloqueado para proteger o dispositivo

O Google Play Protect [bloqueia](https://developers.google.com/android/play-protect/warning-dev-guidance) apps abertos pelo navegador, por um chat ou por um gerenciador de arquivos quando eles declaram acesso à Acessibilidade ou a notificações. A edição completa precisa dos dois: instale com `configurar-tv` (adb), como indicado acima. Não é preciso desativar o Play Protect.

## Permissões

| Permissão | Para quê |
|---|---|
| Acessibilidade | Saber qual app está na tela e mostrar o bloqueio |
| Sobrepor a outros apps e Acesso ao uso | Reserva caso a Acessibilidade seja desativada |
| Notificações | Ver o título e o canal do que toca no YouTube. Não lê notificações |
| Internet | Controle web dentro da sua rede e envio ao seu servidor. Os dois vêm desligados |
| Administrador (opcional) | Dificultar a desinstalação |

## Compatibilidade

| Aparelho | Edição direta | Edição completa |
|---|---|---|
| Google TV e Android TV, Android 5.0 a 16 (TCL, Sony, Xiaomi, Hisense, Philips, Chromecast, Onn) | Sim | Sim |
| TV box com Android comum (Amlogic, Rockchip, Allwinner) | Sim; às vezes é preciso dar as permissões com `configurar-inicio` | Sim |
| Aparelhos com pouca memória e Android 10 ou posterior | Não: o Android não permite sobrepor a outros apps | Sim |
| Fire TV com Fire OS | Permissões só com `adb` | Permissões só com `adb` |
| Samsung (Tizen), LG (webOS), Roku, Fire TV com Vega OS | Não usam apps Android | Não |

É o que o projeto do app prevê; só foi visto funcionando em uma TCL. Ele se adapta a 720p, 1080p e 4K mesmo que o aparelho declare densidade de tablet. Não tem código nativo, então serve em ARM de 32 e 64 bits e em x86. Funciona com controle de setas, teclado, controle de jogo, mouse e ponteiro.

## Android 16 e anteriores

Funciona a partir do Android 5.0 (API 21) e tem como alvo o Android 16 (API 36). A revisão está em [docs/ANDROID-16.md](docs/ANDROID-16.md) (em espanhol).

## Limitações conhecidas

A revisão independente do app está em [docs/REVISION.md](docs/REVISION.md) (em espanhol).

- **A edição direta é mais fácil de burlar:** sem Configurações em zero, é possível retirar as permissões ou desinstalar o app. Se o Acesso ao uso for retirado, a TV fica bloqueada até um adulto digitar o PIN; se Sobrepor a outros apps for retirado, só é possível avisar com uma notificação.
- **A detecção de Shorts é aproximada:** o Android não informa se um vídeo é um Short. São bloqueados vídeos de até 61 segundos ou com `#short` no título, então alguns vídeos curtos comuns também são bloqueados e Shorts mais longos podem passar.
- As regras de canais dependem de o app do YouTube informar o nome do canal.
- O tempo conta com o app aberto, mesmo em pausa. O YouTube dentro de um navegador não é detectado.
- Uma restauração de fábrica remove o app.

## Se esquecer o PIN

`adb uninstall pe.homelab.tvtimer` (se você ativou o administrador, remova-o antes nas configurações de segurança da TV).

## Para programadores

O código está em Java, sem bibliotecas externas, e é compilado no Ubuntu sem o Android Studio:

```
sudo apt install $(cat herramientas/paquetes.txt)
./compilar.sh
```

Isso executa os testes e gera `TV-Timer.apk` e `TV-Timer-directa.apk`. A primeira execução cria `clave.jks`. Guarde esse arquivo: sem ele não é possível atualizar um app já instalado. Ele não é enviado ao repositório.

- [Arquitetura](docs/ARQUITECTURA.md) (em espanhol, com glossário espanhol–inglês do código).
- [Como colaborar](CONTRIBUTING.md) (em espanhol).
- [Segurança](SECURITY.md) (em espanhol): contra o que protege e como avisar de um problema.

## Sobre

Desenvolvido por **Samuel Dedios**, engenheiro de sistemas e informática, em Lima, Peru.

> Com amor, do Peru, para meus amados filhos Elias e Débora

**Tecnologias:** Java e Android SDK sem bibliotecas externas, animações Lottie com reprodutor próprio, e um servidor opcional em Python com FastAPI, SQLite, Prometheus e Docker.

## Licença

Copyright © 2026 Samuel Dedios. O TV Timer é software livre, sob a [GNU General Public License](LICENSE), versão 3 ou posterior. Você pode usar, estudar, compartilhar e modificar; se distribuir uma versão modificada, use a mesma licença e entregue o código. É oferecido sem garantia.

A fonte Nunito está incluída sob a [SIL Open Font License](licencias/Nunito-OFL.txt).
