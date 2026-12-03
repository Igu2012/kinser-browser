# Kinser Browser

Kinser Browser é um navegador Android experimental com um assistente de IA configurável pelo usuário. A versão `v1.0.0` inclui navegador baseado em WebView, configuração inicial de endpoint/modelo/API key, painel do assistente e leitura do texto da página atual.

## Relação com os projetos de origem

Este projeto é uma combinação conceitual e uma adaptação de componentes de dois projetos open source:

- [BrowserKing](https://github.com/Mushisushi28/BrowserKing), MIT: referência para a experiência de agente de navegador, provedores, visão e automação.
- [Chromium-Android](https://github.com/kuoruan/chromium-android): referência histórica para a organização de um navegador Chromium para Android. O snapshot original é baseado em Chromium 73 e não é usado como base de segurança de produção.

A primeira versão usa WebView do Android para manter o protótipo compilável e atualizável. Uma versão posterior poderá incorporar um checkout Chromium moderno, mas isso exige a cadeia oficial de build do Chromium e manutenção contínua de segurança.

## Privacidade e segurança

A chave é armazenada localmente nas preferências do aplicativo nesta versão experimental. Antes de uma distribuição ampla, ela deve migrar para Android Keystore. O conteúdo da página é enviado ao endpoint configurado somente quando o usuário envia uma pergunta. Não use esta versão para dados sensíveis sem revisar o código.

Ações potencialmente destrutivas, login, compras, envio de formulários e exclusões devem exigir confirmação explícita. O agente não deve receber permissão geral para executar JavaScript arbitrário em qualquer origem.

## Build

Abra o projeto no Android Studio ou use Gradle com Android SDK instalado:

```bash
gradle :app:assembleDebug
```

O pacote da aplicação é `com.kinser.browser` e a versão é `1.0.0`.

O keystore de release não faz parte deste repositório. Ele deve ser guardado pelo mantenedor em local privado. O build oficial do Android usa ferramentas AAPT2 distribuídas para x86-64; em hosts ARM64 é necessário um host x86-64 ou uma camada de emulação compatível. Não substitua o keystore depois de publicar uma versão, pois isso impede atualizações da mesma instalação.

## Licenças

Os avisos e licenças dos projetos de origem devem ser mantidos ao redistribuir qualquer arquivo portado. O código original do Kinser Browser é distribuído sob MIT, salvo indicação em arquivos derivados.
