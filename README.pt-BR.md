[English](README.md) · [Português](README.pt-BR.md) · [Español](README.es.md)

# Hotspot Auto

**Reconecte a central ao Acesso Pessoal do iPhone automaticamente.**

**[↓ Baixar APK 0.4.0](https://github.com/ViniciusMarotti/hotspot-auto/releases/download/v0.4.0/Hotspot-Auto-0.4.0.apk)**　 ·　 **[▶ Ver demonstração · 48 s](https://github.com/ViniciusMarotti/hotspot-auto/releases/download/v0.4.0/Hotspot-Auto-pt.mp4)**

[![Hotspot Auto • Marotti](docs/01-boas-vindas.png)](https://github.com/ViniciusMarotti/hotspot-auto/releases/download/v0.4.0/Hotspot-Auto-pt.mp4)

Quando o Wi-Fi cai, o Hotspot Auto pede ao Android que volte à rede. Se ela não voltar em 90 segundos, uma conexão Bluetooth breve pode disparar a automação do iPhone e reativar o Acesso Pessoal. Depois, o app pede a desconexão do Bluetooth para liberar o áudio e as chamadas.

## Escolha como reconectar

![Opções de conexão](docs/08-modos.png)

| Escolha | Quando usar |
| --- | --- |
| **Reconexão automática** | Você quer acionar o atalho de novo após uma queda. **Requer Bluetooth**, iPhone pareado e central compatível. |
| **Manter o viva-voz** | Você quer usar chamadas e música pelo Bluetooth do carro. O atalho só roda quando o Bluetooth conecta. A queda do Wi-Fi sozinha não o aciona. |
| **Somente Wi-Fi** | Você ativa o hotspot por conta própria ou usa um celular Android. A central procura uma rede salva sem mexer no Bluetooth. |

## Configuração

1. Instale o APK em uma central Android 9 ou superior com Wi-Fi e WebView atualizado. Escolha **PT**, **EN** ou **ES** na tela inicial ou em Ajustes.
2. Pareie o iPhone com a central, toque em **Reconexão automática** e selecione o aparelho. Para Somente Wi-Fi, pule para a etapa 5.
3. No iPhone, abra **Atalhos › Automação › + › Bluetooth**. Outra entrada é **Atalhos › + › Editar** e buscar **Bluetooth** em **Automação**. Em **Dispositivo**, escolha a central. Marque **For conectado** e **Executar Imediatamente**.
4. Busque **Definir Acesso Pessoal**, escolha **Ativar Acesso Pessoal** e salve. Alternar pode desligar uma conexão ativa.
5. Abra **Ajustes › Acesso Pessoal › Permitir Acesso a Outros**. Conecte a central à rede do iPhone, volte ao app e toque em **Usar esta rede**. **Qualquer Wi-Fi** dispensa a leitura do nome da rede.
6. Toque em **Ativar monitor**. Use **Testar pulso** para conferir se o atalho roda e o Wi-Fi volta. Algumas centrais restringem a inicialização em segundo plano.

| Automação no iPhone | Reconexão |
| --- | --- |
| ![Atalhos](docs/03-atalhos.png) | ![Contagem regressiva](docs/10-reconexao.png) |

## Quando o Wi-Fi cai

Na partida ou ao acordar, o app tenta o pulso Bluetooth imediatamente. Durante o trajeto, espera 90 segundos sem Wi-Fi. Após o pulso, pede reconexão imediatamente e depois de 5, 15 e 30 segundos se continuar desconectado. Pode repetir o pulso após mais cinco minutos. Ao conectar a uma rede, cancela as tentativas. O Android escolhe a rede salva. O app não recupera o sinal da operadora nem aciona o pulso só porque a internet móvel parou de responder.

## Compatibilidade Bluetooth

Não é preciso trocar a ROM. O app procura primeiro o serviço FYT de fábrica e depois o [controle individual do Android](https://developer.android.com/reference/android/bluetooth/BluetoothDevice#connect()) na API 37 ou superior com associação autorizada. Esses métodos pedem a desconexão após cerca de quatro e cinco segundos, respectivamente. O áudio pode mudar de saída durante o pulso.

Algumas centrais permitem desligar e religar **todo o Bluetooth**. Essa opção exige autorização explícita, um único iPhone pareado e reconexão automática pela central. Pode interromper chamadas e acessórios e deixa o Bluetooth desligado. Para voltar ao uso normal, pause o monitor e religue o Bluetooth. Se o Android não enxergar o módulo da central, use Somente Wi-Fi. A detecção do recurso não garante que a central aceite os comandos.

## Privacidade e desenvolvimento

Identificação do telefone, rede, ajustes e contadores ficam na central. A senha fica no Android. A permissão de localização permite ler o nome da rede, sem consultar coordenadas. Dispositivos próximos identifica o telefone pareado. Com a tela ligada, o app abre uma conexão TCP a cada 30 segundos para 1.1.1.1 ou 2606:4700:4700::1111 na porta 443. O destino vê seu IP. O app não envia nomes de redes ou aparelhos. Sem conta, anúncios ou análise de uso.

Abra `preview/index.html` para explorar o app com dados fictícios. Em **Ajustes › Copiar diagnóstico**, revise o texto antes de [relatar um problema](https://github.com/ViniciusMarotti/hotspot-auto/issues/new). [Compilação e testes](DEVELOPMENT.md).

<details><summary>APK · SHA-256</summary>

`161ac6dfdc02d348de6545ceff4dc05f121d1777a720ee78c69914d493c7c5bd`

</details>

Marotti · [MIT](LICENSE)