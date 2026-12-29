# Instalar o TV Timer

[← Voltar à página inicial](../../../README.pt-BR.md)

## Instalar na TV

1. Na TV, abra o APK do TV Timer com um gerenciador de arquivos.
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
4. **Servidor em casa.** Se a permissão se perder, um contêiner pode abrir o TV Timer quando a TV liga, sem `adb`. Veja [servidor/README.md](../../../servidor/README.md#abrir-tv-timer-al-encender-el-tv) (em espanhol).

Como reserva, o app também programa uma verificação a cada 15 minutos. **Permissões e PIN** mostra se o último reinício funcionou.

## Mudar da 3.37 ou anterior

A partir da 3.38, o app tem outro identificador e é instalado como um app novo. Faça isto uma única vez:

1. No app anterior, abra a página web da TV e entre em **Histórico > Cópia do histórico > Exportar**. Anote também seus limites e horários.
2. Se estava vinculado ao painel, desvincule em **Controle web > Vincular ao painel**.
3. Instale a versão nova, crie o PIN, dê as permissões e defina os limites de novo.
4. Na página web do app novo, use **Importar** com o arquivo do passo 1.
5. No menu do app novo, pressione **Remover a versão anterior** e desinstale-a. Se não for permitido, desative antes o administrador do dispositivo em **Permissões e PIN**.

## Ativar todas as funções

Recém-instalado, o TV Timer aplica limites, horas de dormir e sessões. Para bloquear Shorts e canais, ver títulos, contar bem as pausas e desligar a TV em um bloqueio longo, falta mais um passo, uma só vez:

1. Abra **Permissões e PIN > Ativar todas as funções** e pressione **Ativar**.
2. Se a Depuração USB estiver desligada, ele leva você a ativá-la. Ao voltar, pressione **Ativar** de novo.
3. Quando a TV perguntar, escolha **Permitir sempre**.
4. O app fecha e abre de novo sozinho, com o mesmo PIN, os filhos e os limites. Já pode desligar a depuração.

**O que esse botão faz.** Baixa deste repositório o APK com todas as funções, confere a soma SHA-256 e o instala por `adb` na mesma TV. São dois arquivos porque o Android exige que um app declare Acessibilidade e notificações ao ser instalado, e o Google Play Protect [bloqueia](https://developers.google.com/android/play-protect/warning-dev-guidance) os que fazem isso quando são abertos pelo navegador, por um chat ou por um gerenciador de arquivos. Não é preciso desativar o Play Protect.

### Com um PC

Se o botão não funcionar na sua TV, use o `adb`:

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

## Se você tinha uma versão 2.x

O app se chamava Pausa TV. Desde a 3.0 ele tem outro identificador e outra assinatura, então o Android o trata como um app novo. Anote seus limites, desinstale o anterior e instale este. É preciso criar o PIN e dar as permissões de novo. Não deixe os dois instalados: ambos bloqueariam a TV.

## Se esquecer o PIN

`adb uninstall io.github.samueldedios.tvtimer` (se você ativou o administrador, remova-o antes nas configurações de segurança da TV).

## Atualizar pelo app

Desde a 3.43, o TV Timer busca versões novas neste repositório duas vezes por dia. Quando há uma, avisa no menu de ajustes da TV e na web. Instale em **Sobre > Atualizações** com **Atualizar**; nada é instalado sem você pedir.

- Na primeira vez, o Android pode pedir que você permita ao TV Timer instalar apps. O botão que dá as permissões também dá essa.
- Desde o Android 12 costuma instalar sem mais perguntas. Nos anteriores é preciso aceitar na TV.
- O PIN, os filhos, os limites e o histórico são mantidos.
- Para parar de buscar, desligue **Avisar se houver uma versão nova**.
- **Canal:** o **oficial** é o recomendado. **Desenvolvimento** recebe as versões antes, e podem ter erros. Para sair de uma versão de desenvolvimento, aperte **Voltar à oficial**: o PIN, os filhos e os limites são mantidos.

![O canal é escolhido aqui, na TV, ou na web](../../../docs/img/pt-BR/actualizaciones.png)
