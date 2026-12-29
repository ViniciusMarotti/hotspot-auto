<p align="center">
  <img src="docs/capa.png" width="100%" alt="Hotspot Auto por Marotti">
</p>

<h1 align="center">Hotspot Auto</h1>

<p align="center"><strong>Reconexão automática ao Acesso Pessoal do iPhone em centrais Android compatíveis.</strong></p>

<p align="center">
  <a href="https://github.com/ViniciusMarotti/hotspot-auto/releases/download/v0.3.1/Hotspot-Auto-0.3.1.apk"><b>⬇ Baixar APK 0.3.1</b></a> ·
  <a href="https://github.com/ViniciusMarotti/hotspot-auto/releases/tag/v0.3.1">Notas da versão</a> ·
  <a href="#configuração">Configuração</a> ·
  <a href="#privacidade-e-permissões">Privacidade</a> ·
  <a href="LICENSE">Licença MIT</a>
</p>

O Wi-Fi do iPhone caiu no meio do trajeto? O **Hotspot Auto** tenta recuperar a conexão sem você precisar pegar o celular. Configure uma vez o atalho no iPhone e escolha **Reconexão automática** na central.

![Painel com contagem regressiva para tentar a reconexão](docs/10-reconexao.png)

### Como o app tenta trazer o Wi-Fi de volta

1. **Na partida ou ao sair do repouso**, a central tenta uma conexão Bluetooth breve para disparar o atalho que ativa o Acesso Pessoal.
2. **Se o Wi-Fi cair durante o trajeto**, o app pede ao Android que volte à rede salva. O painel mostra o tempo até a tentativa por Bluetooth.
3. **Após 90 segundos sem Wi-Fi**, o app tenta acionar o atalho de novo. Depois do pulso, pede reconexão imediatamente e após 5, 15 e 30 segundos, enquanto o Wi-Fi ainda estiver desconectado.
4. **Se a queda continuar**, o app tenta mais um pulso cinco minutos depois. Se uma rede Wi-Fi voltar, o app cancela as tentativas pendentes.

O atalho precisa estar configurado para **ativar** o Acesso Pessoal. O app não consegue restabelecer o sinal da operadora. Se o Wi-Fi continuar conectado e faltar apenas internet móvel, ele não aciona o Bluetooth.

### Qual opção escolher?

![Escolha pelo uso](docs/08-modos.png)

| Se você quer… | Escolha | O que acontece |
| --- | --- | --- |
| Reativar o hotspot quando o iPhone desconectar | **Reconexão automática** | O pulso tenta conectar o iPhone por alguns segundos para disparar o Atalhos e depois desconectar. |
| Usar o viva-voz ou ouvir música pelo Bluetooth da central | **Manter o viva-voz** | A central conecta o iPhone como de costume. O app reconhece a conexão e pede o Wi-Fi. O Bluetooth fica ligado. |
| Usar um celular Android ou um hotspot que já está ligado | **Somente Wi-Fi** | O app monitora a rede e pede reconexão ao Android. Não controla o Bluetooth. |

### Preciso instalar uma ROM?

Não é preciso instalar a MD Edition. Em **Reconexão automática**, o app prioriza o primeiro recurso detectado nesta ordem:

1. **Serviço FYT de fábrica.** Solicita a conexão e a desconexão do iPhone após cerca de 4 s. Se o serviço estiver desativado, toque em **Ver serviço desativado** e confira os ajustes do Android. O Centro FYT é um app diferente. Se o serviço estiver ausente, consulte o fabricante antes de instalar componentes de sistema.
2. **Controle individual pelo Android (API 37+).** Selecione o iPhone pareado e toque em **Autorizar no Android**. Confirme a associação solicitada pelo sistema. Se necessário, deixe Ajustes › Bluetooth aberto no iPhone. O app tenta [conectar e desconectar o aparelho](https://developer.android.com/reference/android/bluetooth/BluetoothDevice#connect()) com 5 s de conexão. Requer suporte ao Companion Device Manager.
3. **Pulso experimental pelo rádio.** Só use se **o iPhone for o único aparelho pareado** e a central reconectar sozinha ao ligar o Bluetooth. O Android precisa permitir [ligar e desligar o adaptador](https://developer.android.com/reference/android/bluetooth/BluetoothAdapter#disable()). É preciso autorizar explicitamente. A central pode desligar e religar o rádio, aguardar a conexão e desligá-lo novamente após 5 s conectado ou se o telefone não responder. **O Bluetooth da central fica desligado**. Isso pode afetar todos os acessórios. Para voltar ao uso normal, pause o monitor e ligue o Bluetooth pelos ajustes.

![Autorização do pulso experimental](docs/09-autorizacao.png)

Se não aparecer nenhuma opção de pulso, o app não encontrou um controle compatível. Se a central tiver um módulo Bluetooth separado, o Android pode não enxergar os aparelhos do app de fábrica. **Somente Wi-Fi** continua disponível. A escolha de áudio indica o comportamento desejado. O app não controla diretamente as saídas de áudio do iOS.

> [!IMPORTANT]
> **Pré-lançamento experimental.** O monitor de Wi-Fi independe da ROM FYT. A detecção de um serviço ou adaptador não garante que todos os comandos funcionem. A 0.3.1 ainda precisa de validação em hardware. Teste com o carro estacionado e sem chamadas em curso.

## Conheça o app

| Escolha o iPhone na central | Configure a automação no iPhone |
| :--- | :--- |
| ![Seleção de telefone](docs/02-telefone.png) | ![Passo a passo no Atalhos](docs/03-atalhos.png) |
| **Confirme o Wi-Fi do iPhone** | **Acompanhe a conexão** |
| ![Seleção do hotspot](docs/04-hotspot.png) | ![Painel de status](docs/06-painel.png) |

<details>
<summary>Ver boas-vindas, confirmação e diagnóstico</summary>

![Boas-vindas](docs/01-boas-vindas.png)
![Confirmação](docs/05-confirmacao.png)
![Ajustes e diagnóstico](docs/07-ajustes.png)

</details>

As imagens usam dados fictícios. Para explorar a interface sem instalar o APK, [baixe o projeto](https://github.com/ViniciusMarotti/hotspot-auto/archive/refs/heads/main.zip), extraia o ZIP e abra `preview/index.html`.

## Instalação

1. Confira os requisitos abaixo e baixe o [APK assinado](https://github.com/ViniciusMarotti/hotspot-auto/releases/download/v0.3.1/Hotspot-Auto-0.3.1.apk) na central ou copie o arquivo por USB.
2. Abra o APK no gerenciador de arquivos e confirme a instalação. Se precisar autorizar essa fonte, retire a autorização ao terminar.
3. Com o carro parado, abra **Hotspot Auto** e toque em **Começar configuração**.

<details>
<summary>Conferir o SHA-256 do APK 0.3.1</summary>

```text
3eb5686bc8a37f07a244190bbe6d48e718992a78a8cb9c2ce696065ca2e7c6a7
```

</details>

## Compatibilidade

- Android 9 ou superior, Wi-Fi, WebView atualizado e permissão para instalar APKs. O Android escolhe a rede salva e pode recusar a reconexão. Se a ROM restringir o serviço, confira a inicialização automática e as permissões de segundo plano.
- O modo Android usa a lista de pareados e eventos de conexão do sistema. Se a central não expuser o telefone, selecione **Somente Wi-Fi**. Esse modo também serve para quem prefere não mexer no áudio.
- O pulso específico da FYT requer `com.syu.ms.toolkit`, módulo Bluetooth 2 e protocolo compatível com BLINK 2161. Uma versão privada foi testada em uma FYT UIS8581A com Android 10. Pause outros monitores para evitar conflitos.
- A atualização das versões anteriores mantém o identificador `app.hotspotauto.fyt`, a assinatura e o perfil salvo. Em **Ajustes › Trocar modo ou rede**, você pode mudar de integração. O controle do rádio inteiro nunca é ativado pela atualização.
- Faça a instalação e os testes com o carro estacionado, sem ligação em curso. A conexão pode transferir áudio e microfone temporariamente. O app tenta esperar o fim de chamadas identificadas pela central. Ele não sabe se o iPhone já está em uma ligação antes de conectar.
- Use um nome de Wi-Fi exclusivo. O app compara o nome da rede, que não é uma prova de identidade. Ele não muda a prioridade dos Wi-Fis nem força a troca quando a central já está em outra rede.

## Configuração

Escolha um modo. Em **Somente Wi-Fi**, ligue o hotspot do celular, toque em **Escolher rede Wi-Fi**, conecte-se pelo Android e volte. Toque em **Usar esta rede** ou **Qualquer Wi-Fi**, confira a seleção e ative o monitor. Use **Testar Wi-Fi** para conferir a conexão.

### Automação no iPhone para os dois modos Bluetooth

1. Pareie o iPhone com o Bluetooth da central. No Hotspot Auto, escolha o iPhone na lista. Os quatro caracteres finais ajudam a distinguir telefones com nomes iguais. Se a lista estiver vazia, volte do Bluetooth e toque em Atualizar. Se o telefone continuar ausente, volte e escolha Somente Wi-Fi.
2. No iPhone, abra **Atalhos › + › Editar**. Pesquise **Bluetooth** e selecione o resultado na seção **Automação**. Algumas versões têm o caminho **Atalhos › Automação › + › Bluetooth**.
3. Em **Dispositivo**, escolha **a multimídia**. Selecione **For conectado** e **Executar Imediatamente**. Avance para o editor de ações. Se necessário, crie uma automação em branco.
4. Pesquise **Definir Acesso Pessoal**, configure **Ativar Acesso Pessoal** e salve. Evite a opção Alternar, que pode desligar o hotspot quando ele já estiver ligado.
5. Abra **Ajustes › Acesso Pessoal** no iPhone e habilite **Permitir Acesso a Outros**. Conecte o Android da central à rede do iPhone. Volte ao Hotspot Auto, autorize a leitura do nome da rede e confira o nome antes de salvar. Se não aparecer, confira a localização do Android.
6. Confirme em **Ativar monitor**. Em **Manter o viva-voz**, deixe a central conectar o iPhone e toque em **Testar Wi-Fi**. Em **Reconexão automática**, com o telefone pareado e desconectado, toque em **Testar pulso** e confirme no iPhone que a automação rodou. Confira a conexão à internet no painel.

[Guia de acionadores da Apple](https://support.apple.com/pt-br/guide/shortcuts/apde31e9638b/ios) · [Acesso Pessoal](https://support.apple.com/pt-br/111785)

## Quando o pulso acontece?

Os três tipos de pulso tentam agir na partida, na retomada e após 90 s sem Wi-Fi, com uma segunda tentativa após mais cinco minutos. Os tempos dependem das notificações da central. No controle pelo Android, a conexão do telefone fora de uma tentativa do app não inicia um desligamento do rádio. Uma chamada identificada pode interromper o pulso. Confira o estado do Bluetooth se isso acontecer.

### Particularidades da FYT

![Fluxo exclusivo do modo FYT](docs/conexao.svg)

- Ao receber o evento de partida ou de retomada, solicita o pulso assim que o serviço FYT estiver pronto. O retorno da tela também pode ser interpretado como uma retomada. As ROMs podem atrasar ou bloquear a inicialização.
- Quando reconhece o iPhone escolhido, espera cerca de quatro segundos antes de solicitar a desconexão. Isso inclui conexões manuais e automáticas da FYT. Toque em **Pausar** antes de usar o Bluetooth continuamente. Aguarde o fim de um pulso em andamento.
- Com a tela ligada, escuta os eventos de Wi-Fi do Android e confere o estado da rede a cada 30 segundos. Sem Wi-Fi conectado, espera 90 segundos a partir da detecção da queda e tenta novamente após mais cinco minutos. O limite é de dois pulsos por interrupção. Uma falha isolada de internet com o Wi-Fi conectado não inicia um pulso.
- Em **Ajustes**, troque o telefone e a rede, reveja o tutorial ou apague a configuração. O pareamento, a rede salva pelo Android e a automação do iOS são gerenciados separadamente.

## Privacidade e permissões

O telefone escolhido é identificado localmente pelo nome e endereço Bluetooth, e a rede pelo SSID. Esses valores e o estado do monitor ficam nas preferências privadas da instalação. O Android pode fazer seus próprios registros. O app não pede senha de Wi-Fi, código de pareamento, conta Apple, agenda, microfone ou câmera. O backup automático está desabilitado.

**Qualquer Wi-Fi** permite testar todas as redes conectadas sem conceder localização. Para filtrar uma rede específica, a permissão de localização precisa é usada para ler o SSID no Android. Não são consultadas coordenadas. O serviço em primeiro plano exibe uma notificação e recebe avisos de inicialização. As integrações Android podem solicitar acesso a dispositivos próximos para identificar pareamentos e eventos Bluetooth. O vínculo com a FYT consulta a lista de pareados e o estado da chamada. Não há SDK de anúncios nem de análise.

Nos três modos, com a tela ligada, o monitor testa a rede a cada 30 segundos com uma conexão TCP curta a **1.1.1.1** ou **2606:4700:4700::1111** em redes somente IPv6, na porta 443. Se não houver Wi-Fi conectado, pede reconexão ao Android, inicialmente a cada minuto e depois a cada cinco minutos. O operador do destino vê o IP de origem e o horário. Nenhum nome de rede, telefone ou conteúdo de aplicativos é enviado pelo teste. Esse tráfego pode consumir dados e energia. Uma resposta confirma o acesso a esse destino, sem garantir acesso a todos os sites.

## Dúvidas frequentes

| O que aconteceu? | O que conferir |
| --- | --- |
| A lista de telefones está vazia. | Faça o pareamento no app Bluetooth da central e toque em **Atualizar**. Se necessário, use Somente Wi-Fi. |
| O atalho desligou a internet. | Escolha **Ativar Acesso Pessoal**. A ação **Alternar** pode desligar uma conexão existente. |
| O nome da rede não aparece. | Confira a permissão de localização e se a central está conectada ao Wi-Fi do iPhone. |
| Quero atender chamadas pela central. | Escolha Manter o viva-voz ou pause o monitor e ative o Bluetooth. |
| A internet caiu, mas o Wi-Fi continua conectado. | Confira o sinal de dados móveis. O monitor não repete o pulso por uma falha isolada de internet. |

## Código e testes

- Para conferir a interface, extraia o ZIP e abra `preview/index.html` no navegador. É uma demonstração local com dados fictícios. Os botões que dependem do Android não abrem os ajustes reais. Os arquivos de demonstração ficam fora do APK.
- Para compilar, use JDK 17, Android SDK 35, Gradle 8.9 e o plugin Android 8.7.3. Abra a pasta raiz no Android Studio ou execute `gradle :app:assembleDebug` com Gradle instalado. Não há wrapper nem chaves de assinatura no projeto. O APK local sairá em `app/build/outputs/apk/debug/`. Para distribuir sua própria compilação, use sua própria chave e guarde-a fora do repositório.
- O projeto usa APIs legadas de reconexão Wi-Fi para manter compatibilidade com centrais antigas. O alvo 28 é intencional. A distribuição é experimental, fora da Play Store.
- Para testar a interface, use Node.js 18 ou superior e execute `node tests/ui.cjs`. Não há dependências npm. O teste cobre seleção, permissão, troca de rede, confirmação, pausa, retomada e exclusão.
- Para testar as regras de seleção, migração e temporização, execute na raiz do projeto com JDK 17:

```sh
javac -d build/tests app/src/main/java/app/hotspotauto/fyt/Policy.java tests/PolicyTest.java
java -ea -cp build/tests app.hotspotauto.fyt.PolicyTest
```

- Antes de uma release, valide em hardware o boot frio, a suspensão e retomada, uma queda prolongada, a indisponibilidade do iPhone, chamadas, o segundo telefone e a pausa. Não publique logs brutos ou capturas com dados reais.

## Contribua

Para integrar um fabricante, veja a classe `Driver`, `StandardPulse` e as implementações `AndroidLink`, `WifiOnly` e `Pulse`, a seleção em `Main` e as regras em `Policy`. Mantenha a opção de Wi-Fi independente do módulo Bluetooth.

Em **Ajustes › Copiar diagnóstico**, o app copia fabricante, modelo, versão da API, modo e interfaces detectadas. Confira o texto antes de compartilhar. O app não envia esse relatório automaticamente. Se testar em outra central, [abra uma issue](https://github.com/ViniciusMarotti/hotspot-auto/issues/new) com a plataforma, versão do Android, modelo do módulo Bluetooth e o resultado. Remova nomes pessoais, endereços Bluetooth e nomes de rede antes de enviar imagens ou registros.

## Licença

MIT. Veja [LICENSE](LICENSE). Hotspot Auto é um projeto independente, sem afiliação com Apple ou FYT.