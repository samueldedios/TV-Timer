# Controle web

[← Voltar à página inicial](../../../README.pt-BR.md)

Controle pelo celular ou PC, sem tocar na TV e sem instalar nada: a página é servida pelo próprio app.

![Controle web no celular: TV, bloqueada, histórico e configurações](../../../docs/img/pt-BR/web-celular.png)

| | |
|:---:|:---:|
| ![Ativar na TV e escanear o código](../../../docs/img/pt-BR/web.png)<br>Ativar na TV e escanear o código | ![Estatísticas de um mês no PC](../../../docs/img/pt-BR/web-pc.png)<br>Estatísticas de um mês no PC |

![Filhos, pelo celular: nome, personagem e cor](../../../docs/img/pt-BR/web-hijos.png)

![Apps permitidos e cópia da configuração](../../../docs/img/pt-BR/web-apps.png)

1. Na TV, abra **Controle web** e ative. Vem desligado.
2. Escaneie o código QR com o celular, na mesma rede, e escolha seu usuário e crie uma senha de 8 caracteres ou mais. O usuário fica fixo ao entrar; mude em **Configurações > Esta TV e sua conta** ou na TV.
3. Dê um nome à TV em **Controle web > Nome da TV**, por exemplo “TV Sala”. A partir daí você abre com `http://tv-sala.local:9994`, mesmo que o IP mude. Guarde esse endereço nos favoritos: a sessão dura 30 dias e se renova com o uso.

**Relatório em PDF.** Em **Relatório**, escolha o período. O principal aparece ali mesmo, e você pode abrir ou baixar o PDF. São até 9 lâminas para ver ou comentar em família: o principal, tempo por dia, apps, horas, dias da semana, bloqueios e três perguntas para conversar. É montado no seu navegador; nenhum dado sai da sua rede.

![Relatório em PDF: capa, o principal e tempo por dia](../../../docs/img/pt-BR/informe.png)

**Cópia da configuração.** Em **Configuração > Exportar e importar** você baixa um arquivo JSON com os filhos, os tempos, os apps permitidos e os demais ajustes. Serve para outra TV ou para não repetir tudo se reinstalar. Pode ser editado à mão: os nomes estão em espanhol, traz uma ajuda no início e aceita só uma parte, por exemplo a lista de filhos. Se algo estiver mal escrito, diz em que linha ou em que dado, e não muda nada. Não inclui o PIN, as senhas nem o vínculo com o painel. [Ver um exemplo](../../ejemplos/configuracion.json)

**Cópia do histórico.** O detalhe fica 31 dias e o resumo de cada dia, 3 anos. Em **Histórico > Cópia do histórico**, **Exportar** baixa um arquivo e **Importar** o soma à TV: serve se você reinstalar o app ou trocar de TV. Os dias repetidos não se duplicam. Não inclui as capturas.

**Para entrar rápido.** Ao abrir o TV Timer na TV, a tela do PIN mostra um código QR, o endereço fixo e o IP. Leia com o celular e digite sua senha.

**Uma cor para cada TV.** Se você tem várias, dê uma cor a cada uma em **Configurações > Tela da TV**, ou na TV em **Aparência**: Azul, Noite, Vermelho ou Marinho. Ela tinge a página, a aba do navegador, os ajustes e a tela de bloqueio, e fica junto do nome da TV.

![O menu nas quatro cores](../../../docs/img/pt-BR/colores.png)

**Controle remoto.** Em **TV > Controle remoto**: setas, OK, Voltar, Início, Menu, volume, mudo e pausa. Segurar uma seta ou o volume repete; no computador servem as setas do teclado, Enter e Escape. No TV Timer e no bloqueio funciona sempre. Nos outros apps precisa de todas as funções ativas e Android 13 ou mais, ou da Depuração USB ativada. Com a TV bloqueada, nenhum botão chega ao app de trás. Não há números: o PIN é escolhido com as setas, e cada casa começa em um dígito ao acaso que só se vê na TV, então o que passa pela rede não o revela.

![Ligar, desligar e controle remoto, pelo celular](../../../docs/img/pt-BR/web-control.png)

**Ligar e desligar.** Desligar deixa a TV em espera, como o botão do controle. Sem ativar todas as funções, precisa da Depuração USB ativada, como para reiniciar. **Ligar** funciona se a TV continuar na rede em espera: ajuda ativar o início rápido (**Quick start**). Fora da tomada, ou se ela cortar a rede ao desligar, use o controle dela.

**Com a TV desligada.** A própria TV serve a página: se ela dorme, a página não abre. Em **Controle web > Continuar com a TV desligada** (ou **Configuração > Segurança** na web), a TV mantém a rede em espera. Gasta um pouco mais de energia, e algumas TVs cortam a rede mesmo assim: ative também o início rápido (**Quick start**). Fora da tomada não há como; para ver os dados sempre existe o TV Timer Server.

**Se você esquecer a senha**, na TV entre em **Controle web > Esqueci a senha** e pressione OK duas vezes. O usuário, a senha e as sessões são apagados, e aparece um código para criar outros. As regras e o histórico não mudam.

**Se o nome não abrir**, use o IP que a TV mostra. Acontece em celulares com um Android antigo, ou quando o celular e a TV estão em redes separadas. Você também pode criar o nome no roteador; no MikroTik: `/ip dns static add name=tv-sala.lan address=192.168.1.50`, com o IP da TV reservado. O app aceita os finais `.local`, `.lan` e `.home.arpa`.

- **TV:** a tela da TV **ao vivo**, o que está passando e quanto resta. Bloquear, desbloquear, dar 15, 30 ou 60 minutos, ou «mais um programa». **Zerar o contador** devolve o tempo completo do dia sem apagar estatísticas; também está na TV, em **Hoje**. Também **reiniciar a TV**: usa a depuração da própria TV, então a Depuração USB precisa ficar ativada, com a permissão aceita em **Dar permissões com um botão**.
- **Cadeado:** para quando a criança não obedece, mesmo com tempo sobrando. Fecha a tela toda por 5 minutos, 2 horas ou até você tirar. O controle não funciona, desligar a TV não o tira e o tempo de hoje não é gasto. Abre sozinho no fim, com **Tirar o cadeado** ou com OK e seu código na TV.
- **Estatísticas:** tempo por dia, por app e por hora, de 7, 31 e 90 dias ou 1 ano.
- **Histórico:** um calendário como o de um gravador de câmeras. Os dias com informação têm um canto colorido; ao tocar em um, aparece sua linha do tempo, com o que se viu, a que horas e os bloqueios. O detalhe fica na TV por 31 dias; dos dias mais antigos resta o resumo, por até 3 anos.
- **Relatório:** o principal do período e o PDF para ver ou baixar.
- **Configurações:** configuração rápida, tempo de TV, YouTube, limites por app, horário permitido, conteúdo e canais, tela e idioma, proteção, nome e conta. Cada tema mostra o valor atual.
- **Ajuda:** permissões que faltam, perguntas frequentes e registro do app.
- **Sobre:** versão, dados do dispositivo, novidades e licença. No PC fica embaixo à esquerda; no celular, no fim de cada página.

**Mudar o PIN.** Em **Configuração > Segurança**. Pede de novo a senha da página, e nem ela nem o PIN viajam à vista.

**Só na TV.** As permissões, o vínculo com o painel e a chave de medição são mudados com o controle remoto. A página viaja sem criptografia pela rede de casa, então essas chaves não passam por ela.

**Ao vivo.** Toque em **Ver ao vivo**: a imagem muda a cada segundo e meio, sem som, e não é guardada. A TV avisa quem assiste. Sem ativar todas as funções, a permissão é dada uma só vez com **Permissões e PIN > Dar permissões com um botão**, sem o aviso de gravação do Android: a imagem sai pela depuração da própria TV, que precisa ficar ativada. Também dá para usar o aviso do Android, mas ele se repete a cada vez que a TV liga. Com todas as funções ativas e Android 11 ou posterior, não é preciso. Alguns apps, como os de filmes, não deixam copiar o vídeo e aparecem em preto.

**Títulos e capturas.** São opcionais e vêm desligados. Guardam o título, o canal e uma miniatura WebP **por minuto**, só enquanto um app reproduz algo. Ocupam cerca de 1 MB por hora de vídeo e 150 MB no máximo: a partir daí, as mais antigas são apagadas. Se a TV tiver menos de 200 MB livres, não são guardadas. Ao ligar a TV, um aviso informa quem assiste. Os títulos precisam de **Ativar todas as funções**; as capturas também funcionam sem isso, com a visão ao vivo ativa. Se a TV entregar o vídeo em preto, usa-se a capa publicada pelo app. **Permissões e PIN > Ativar todas as funções** mantém seus ajustes.

**Fora de casa** não responde, e não convém abrir a porta no roteador. Entre por uma VPN na sua rede, como o WireGuard. Com a TV fora da rede, a página também não responde. Mais em [SECURITY.md](../../../SECURITY.md).

## Colocar no celular

Em **Ajuda > Coloque no seu celular** a página mostra os passos do seu navegador.

| Celular | Por `http`, como vem | Por `https` |
|---|---|---|
| iPhone | App em tela cheia | App em tela cheia |
| Android com Chrome ou Firefox | Um ícone que abre o navegador | App em tela cheia, que abre mesmo se a TV não responder |

## Conexão segura

O controle web vem por `http`: a senha e o PIN não viajam à vista, mas alguém na sua rede poderia copiar uma sessão aberta. **Conexão segura** criptografa tudo.

1. Na TV, entre em **Controle web > Conexão segura (https)** e ative. As sessões são encerradas.
2. No celular, abra o endereço de sempre. A página diz como instalar o certificado no seu navegador.
3. Antes de aceitar, compare a impressão SHA-256 com a que a TV mostra.

É uma vez por celular. O certificado se renova sozinho, mesmo se o IP mudar, e só vale para endereços de casa. Sem instalar, a página abre do mesmo jeito, com um aviso do navegador.

Nenhum celular deixa uma página ou um app instalar o certificado por conta própria: o Android 11 e posteriores só aceitam pelas Configurações.

## Com seu próprio domínio

Se você tem um domínio e um servidor em casa, um proxy reverso evita instalar algo nos celulares. Use com a **Conexão segura** desativada. Com [Caddy](https://caddyserver.com):

```
tv.seudominio.com {
	reverse_proxy 192.168.1.50:9994 {
		header_up Host {upstream_hostport}
		header_up Origin http://{upstream_hostport}
	}
}
```

Troque o domínio e o IP da TV. As duas linhas `header_up` são necessárias: a TV recusa nomes que não são dela. **Não publique esse endereço na internet:** use só em casa ou por VPN. A TV aceita visitas da rede de casa, e pelo proxy todas parecem ser.
