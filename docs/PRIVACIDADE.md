# Política de privacidade do TV Timer

Em vigor desde 29 de dezembro de 2026. [Español](PRIVACIDAD.md) · [English](PRIVACY.md)

O TV Timer é um app de controle parental para a TV. É feito por Samuel Dedios, em Lima, Peru. Não tem contas, anúncios, análises nem rastreadores, e **o autor não recebe nenhum dado seu**.

## O que guarda na TV

| Dado | Para quê | Por quanto tempo |
|---|---|---|
| Quais apps são usados, a que hora, por quanto tempo e qual filho começou | Aplicar os limites e montar o histórico | Detalhe: 31 dias. Totais por dia: cerca de 3 anos |
| Lista de apps instalados | Para você escolher os limites | Não é guardada; é lida ao ser mostrada |
| Limites, horários e nomes que você escrever | Aplicar suas regras | Até você mudar |
| Seu PIN e a senha da web | Para só um adulto entrar | Guardados de forma que não podem ser lidos |
| Título e canal do que é visto, e uma miniatura por minuto | Ver o que foi visto. **Vem desligado** e não está em todas as versões | 31 dias ou 150 MB |
| Registro de falhas | Encontrar problemas | Os últimos avisos |

## O que sai da TV

Só a consulta da hora e a de versões novas, que podem ser desligadas. O resto, apenas se você ativar:

- **Hora:** é pedida a time.cloudflare.com ou, se não responder, a time.google.com a cada seis horas. A consulta não leva nenhum dado seu. Dá para desligar ou usar seu próprio servidor em **Idioma e hora**.
- **Controle web:** mostra estes dados em um celular ou computador da sua rede, com usuário e senha. A conexão é http e não sai da sua casa.
- **Seu servidor:** se você vincular a TV a um TV Timer Server ou ativar a medição, os dados vão só para o endereço que você puser. Um TV Timer Server também recebe o nome de cada filho e qual app foi visto a cada hora, sem títulos nem imagens.
- **Temperatura:** se você escrever sua cidade, o nome e depois a localização aproximada são enviados a [open-meteo.com](https://open-meteo.com/en/terms).
- **Versões novas:** o app baixado do GitHub consulta ali se há versão nova. Dá para desligar. As versões das lojas não fazem isso.

Como em qualquer conexão, esses serviços veem o endereço IP da sua casa. O TV Timer não vende nem compartilha dados com ninguém.

## Permissões

- **Acesso ao uso:** saber qual app está na tela e contar o tempo, também com o TV Timer fechado.
- **Sobrepor a outros apps:** a tela de bloqueio e o cronômetro.
- **Acessibilidade e acesso a notificações,** só se você ativar todas as funções: reconhecer Shorts, títulos e pausas. O que você digita não é lido e suas notificações não são guardadas.
- **Captura de tela,** só se você ativar a visão ao vivo. A TV avisa quem assiste.

## Crianças

Um adulto configura o app, e os dados das crianças ficam na TV delas. Dá para usar sem escrever nomes.

## Apagar os dados

O histórico, os totais e as capturas são apagados na web, em **Histórico > Cópia do histórico**. Ao desinstalar o app, tudo é apagado. O Android não faz cópia destes dados na nuvem. O que você enviou ao seu servidor é apagado no seu servidor.

## Perguntas

Escreva em [github.com/samueldedios/TV-Timer/issues](https://github.com/samueldedios/TV-Timer/issues). É público: não coloque dados pessoais. As mudanças desta política ficam na [história deste arquivo](https://github.com/samueldedios/TV-Timer/commits/main/docs/PRIVACIDADE.md).
