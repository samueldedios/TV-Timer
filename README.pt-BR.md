<p align="center"><img alt="TV Timer. App de controle parental para Android TV e Google TV. Você define a regra uma vez e a TV cumpre." src="docs/img/banner-pt-BR.png"></p>

<h1 align="center">TV Timer</h1>

<p align="center"><b>Decida quanto tempo e quais aplicativos seus filhos usam na TV</b><br>Controle parental para Android TV, Google TV e TV box: limite de tempo e bloqueio de aplicativos, sem conta do Google.</p>

<p align="center"><i>Menos tela, mais tempo juntos</i></p>

<p align="center"><a href="README.md">Español</a> &nbsp;|&nbsp; <a href="README.en.md">English</a> &nbsp;|&nbsp; <b>Português</b></p>

<p align="center">
  <a href="CHANGELOG.md"><img alt="Versão: 3.43.1" src="https://img.shields.io/badge/Vers%C3%A3o-3.43.1-1F5FA8?style=flat-square&labelColor=14222C"></a>
  <a href="https://github.com/samueldedios/TV-Timer/actions/workflows/pruebas.yml"><img alt="Testes" src="https://img.shields.io/github/actions/workflow/status/samueldedios/TV-Timer/pruebas.yml?branch=main&style=flat-square&label=Testes&labelColor=14222C"></a>
  <a href="LICENSE"><img alt="Licença: GPL-3.0" src="https://img.shields.io/badge/Licen%C3%A7a-GPL--3.0-1F5FA8?style=flat-square&labelColor=14222C"></a>
  <a href="docs/guias/pt-BR/funciones.md"><img alt="Idiomas: ES | EN | PT" src="https://img.shields.io/badge/Idiomas-ES%20%7C%20EN%20%7C%20PT-1F5FA8?style=flat-square&labelColor=14222C"></a>
  <a href="docs/ARQUITECTURA.md"><img alt="Dependências do app: nenhuma" src="https://img.shields.io/badge/Depend%C3%AAncias%20do%20app-nenhuma-2E7D5B?style=flat-square&labelColor=14222C"></a>
  <a href="https://github.com/samueldedios/TV-Timer/commits/main"><img alt="Última mudança" src="https://img.shields.io/github/last-commit/samueldedios/TV-Timer?style=flat-square&label=%C3%9Altima%20mudan%C3%A7a&color=1F5FA8&labelColor=14222C"></a>
</p>

<p align="center">
  <a href="https://github.com/samueldedios/TV-Timer/raw/main/apk/TV-Timer-3.43.1-directa.apk"><img height="52" alt="Baixar para a TV. Edição direta, sem PC" src="docs/img/pt-BR/boton-descargar.svg"></a>
  <a href="https://github.com/samueldedios/TV-Timer/raw/main/apk/TV-Timer-3.43.1.apk"><img height="52" alt="Edição completa. Com PC e adb" src="docs/img/pt-BR/boton-completa.svg"></a>
  <a href="docs/guias/pt-BR/instalar.md"><img height="52" alt="Como instalar. Guia passo a passo" src="docs/img/pt-BR/boton-instalar.svg"></a>
  <a href="docs/guias/pt-BR/control-web.md"><img height="52" alt="Controle web. Pelo celular ou PC" src="docs/img/pt-BR/boton-web.svg"></a>
  <br>
  <a href="https://github.com/samueldedios/TV-Timer-Server"><img height="52" alt="Servidor local: TV Timer Server. Painel próprio para ver todas as suas TVs" src="docs/img/pt-BR/boton-servidor.svg"></a>
</p>

> [!NOTE]
> **Versão 3.43.1, em testes.** Já foi vista funcionando em uma TCL com Google TV: instalação, bloqueio, tela escurecida e início automático. Falta testar uma queda de energia e outros modelos. As novidades recentes têm testes automáticos, mas nem todas foram conferidas em uma TV. [Mudanças](CHANGELOG.md)
>
> **[Tem a 3.37 ou anterior?](docs/guias/pt-BR/instalar.md#mudar-da-337-ou-anterior)** A 3.43.1 não a substitui: siga estes passos uma única vez.

## Por que existe

Certa madrugada encontrei meu filho de seis anos dormindo em frente à televisão. Ele tinha pegado o controle no meu quarto sem ninguém perceber, e a irmãzinha de cinco já o estava imitando. Sou pai e engenheiro, então fiz o que sei fazer: programei o TV Timer. Não é para tirar a tela deles, mas para que aprendam com ela e, quando ela se apagar, nos sobre tempo para brincar, ler e ficar juntos.

Que melhor maneira de compartilhar meu trabalho do que com código aberto, algo que me apaixona. Se ajudar você, [deixe uma estrela](https://github.com/samueldedios/TV-Timer) ⭐ e [colabore com suas contribuições](CONTRIBUTING.md).

## O que faz

<table>
  <tr>
    <td width="33%" valign="top"><img width="40" alt="" src="docs/img/iconos/youtube.svg"><br><b>YouTube por sessões</b><br>30 minutos de uso e 2 horas de pausa. Os tempos podem mudar. Conta também SmartTube e TizenTube.</td>
    <td width="33%" valign="top"><img width="40" alt="" src="docs/img/iconos/apps.svg"><br><b>Limite por app</b><br>De 15 em 15 minutos, por dia da semana. Em zero, o app fica bloqueado.</td>
    <td width="33%" valign="top"><img width="40" alt="" src="docs/img/iconos/dormir.svg"><br><b>Hora de dormir</b><br>Horários separados para segunda a quinta, sexta, sábado e domingo.</td>
  </tr>
  <tr>
    <td width="33%" valign="top"><img width="40" alt="" src="docs/img/iconos/web.svg"><br><b>Controle web</b><br>A TV ao vivo, controle remoto, bloquear, dar tempo e mudar regras pelo celular.</td>
    <td width="33%" valign="top"><img width="40" alt="" src="docs/img/iconos/hoy.svg"><br><b>Relatório para os pais</b><br>Uso por dia, app e hora. Baixe em PDF, em lâminas para comentar em família.</td>
    <td width="33%" valign="top"><img width="40" alt="" src="docs/img/iconos/permisos.svg"><br><b>Privado</b><br>Sem conta, sem anúncios e sem nuvem. Os dados não saem da sua casa.</td>
  </tr>
</table>

**[Todos os recursos e suas limitações](docs/guias/pt-BR/funciones.md)**

## Como é

| | |
|:---:|:---:|
| ![Quem vai assistir?](docs/img/pt-BR/n-ingreso.gif)<br>Quem vai assistir? | ![As boas-vindas de cada criança](docs/img/pt-BR/bienvenida.png)<br>As boas-vindas de cada criança |
| ![De manhã, hora de se arrumar](docs/img/pt-BR/n-manana.gif)<br>De manhã, hora de se arrumar | ![Hora de dormir](docs/img/pt-BR/n-dormir.gif)<br>Hora de dormir |
| ![Cronômetro sobre o YouTube](docs/img/pt-BR/n-cronometro.png)<br>Cronômetro sobre o YouTube | ![Início, para adultos](docs/img/pt-BR/menu.png)<br>Início, para adultos |

<sub>As animações saem do código do app. As demais telas são recriações com dados de exemplo.</sub>

**[Todas as telas](docs/guias/pt-BR/pantallas.md)**

## Controle web

Pelo celular ou PC, na sua rede, sem instalar nada. O próprio app serve a página, com usuário e senha.

![Controle web no celular: TV, bloqueado, histórico e configurações](docs/img/pt-BR/web-celular.png)

![Relatório em PDF: capa, o principal e tempo por dia](docs/img/pt-BR/informe.png)

**[Guia do controle web](docs/guias/pt-BR/control-web.md)**

## Começar

1. Baixe a **edição direta** e abra na TV com um gerenciador de arquivos.
2. Crie o PIN. O gato e a ursinha guiam você pelas permissões e pelos tempos.
3. Pressione **Dar permissões com um botão** e confira se o menu diz que a proteção está ativa.
4. Faça o teste de bloqueio de 1 minuto nos ajustes da sessão do YouTube.

**[Guia completo, com o início automático em TCL e a edição completa](docs/guias/pt-BR/instalar.md)**

| | [Direta](https://github.com/samueldedios/TV-Timer/raw/main/apk/TV-Timer-3.43.1-directa.apk) | [Completa](https://github.com/samueldedios/TV-Timer/raw/main/apk/TV-Timer-3.43.1.apk) |
|---|---|---|
| Instalação | Na TV, sem computador | Com computador e `adb` |
| Limites, hora de dormir, sessões, PIN e tempo extra | Sim | Sim |
| Shorts, canais e contagem de pausas | Não | Sim |
| Desligar a TV em um bloqueio longo | Não; deixa a tela preta | Sim, a partir do Android 9 |
| Bloqueio do botão Início na tela de bloqueio | Não; a tela continua por cima | Sim |
| Permissões | Sobrepor a outros apps e Acesso ao uso | Também Acessibilidade e notificações |

<details>
<summary><b>Conferir o download</b></summary>
<br>

Cada APK tem seu arquivo `.sha256` em [`apk/`](apk). Os dois são assinados com o mesmo certificado, SHA-256:

```text
a436b11e5e7193a32546c0cb86d17b3d69ab9e44e07290e435a5f79823feb9ef
```

</details>

## Ficha técnica

<p>
  <img alt="Android TV 5.0–16" src="https://img.shields.io/badge/Android%20TV%205.0%E2%80%9316-3DDC84?style=for-the-badge&logo=androidtv&logoColor=000000">
  <img alt="Java 8" src="https://img.shields.io/badge/Java%208-E76F00?style=for-the-badge&logo=openjdk&logoColor=FFFFFF">
  <img alt="JavaScript" src="https://img.shields.io/badge/JavaScript-F7DF1E?style=for-the-badge&logo=javascript&logoColor=000000">
  <img alt="Python 3.12" src="https://img.shields.io/badge/Python%203.12-3776AB?style=for-the-badge&logo=python&logoColor=FFFFFF">
  <img alt="FastAPI" src="https://img.shields.io/badge/FastAPI-009688?style=for-the-badge&logo=fastapi&logoColor=FFFFFF">
  <img alt="Docker" src="https://img.shields.io/badge/Docker-2496ED?style=for-the-badge&logo=docker&logoColor=FFFFFF">
  <img alt="Home Assistant" src="https://img.shields.io/badge/Home%20Assistant-18BCF2?style=for-the-badge&logo=homeassistant&logoColor=FFFFFF">
</p>

| | |
|---|---|
| **Plataforma** | Android TV e Google TV, Android 5.0 a 16 (API 21 a 36) |
| **Arquitetura** | ARM de 32 e 64 bits, e x86. Sem código nativo |
| **App** | Java, sem bibliotecas externas. APK de cerca de 700 KB |
| **Controle web** | HTML, CSS e JavaScript, sem frameworks nem internet |
| **Servidor opcional** | Python, FastAPI, SQLite, Prometheus e Docker. Integra-se ao Home Assistant |
| **Idiomas** | Espanhol, inglês e português |
| **Qualidade** | Mais de 240 verificações automáticas do app e do controle web, e formato conferido em cada mudança |

**[Permissões e compatibilidade, aparelho por aparelho](docs/guias/pt-BR/compatibilidad.md)**

## Como funciona

A cada segundo, o app olha o que está na tela, soma o tempo, pergunta às regras e, se for o caso, coloca o bloqueio por cima.

```mermaid
flowchart LR
    A["Que app está na tela"] --> C["Control<br/>a cada segundo"]
    C <--> R["Regras<br/>limites e horários"]
    C --> B["Tela de bloqueio"]
    C --> H["Histórico<br/>na TV"]
    W["Celular ou PC<br/>na sua rede"] <--> C
    C -.-> S["Servidor de casa<br/>opcional"]
```

## Compilar

No Ubuntu 24.04 ou WSL, sem o Android Studio:

```bash
git clone --depth 1 https://github.com/samueldedios/TV-Timer
cd TV-Timer
sudo apt install $(cat herramientas/paquetes.txt)
./compilar.sh
```

Executa os testes e gera as duas edições. A primeira execução cria `clave.jks`: guarde, porque sem ela não é possível atualizar um app já instalado. Ela não é enviada ao repositório.

## Documentação

- **Famílias:** [Instalar](docs/guias/pt-BR/instalar.md), [Recursos](docs/guias/pt-BR/funciones.md), [Telas](docs/guias/pt-BR/pantallas.md), [Controle web](docs/guias/pt-BR/control-web.md), [Permissões e compatibilidade](docs/guias/pt-BR/compatibilidad.md)
- **Programadores (em espanhol):** [Arquitetura](docs/ARQUITECTURA.md), [Como colaborar](CONTRIBUTING.md), [Segurança](SECURITY.md), [Servidor em casa](servidor/README.md), [Android 16](docs/ANDROID-16.md), [Verificação e auditoria](docs/VERIFICACION.md), [Revisão independente](docs/REVISION.md), [Mudanças](CHANGELOG.md)

## Ajuda

Algo não funciona? [Abra um relato](https://github.com/samueldedios/TV-Timer/issues/new/choose) e junte o registro da tela Sobre. Problemas de segurança são avisados em particular: veja [SECURITY.md](SECURITY.md).

## Sobre

Desenvolvido por **Samuel Dedios**, engenheiro de sistemas e informática, em Lima, Peru.

> Com amor, do Peru, para meus amados filhos Elias e Débora

**Tecnologias:** Java e Android SDK sem bibliotecas externas, animações Lottie com reprodutor próprio, e um servidor opcional em Python com FastAPI, SQLite, Prometheus e Docker.

## Licença

Copyright © 2026 Samuel Dedios. O TV Timer é software livre, sob a [GNU General Public License](LICENSE), versão 3 ou posterior. Você pode usar, estudar, compartilhar e modificar; se distribuir uma versão modificada, use a mesma licença e entregue o código. É oferecido sem garantia.

A fonte Nunito está incluída sob a [SIL Open Font License](licencias/Nunito-OFL.txt).
