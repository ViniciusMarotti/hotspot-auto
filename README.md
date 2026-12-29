# Hotspot Auto

**por Marotti** · Android para centrais FYT · versão experimental 0.1.0 · MIT

O Hotspot Auto usa uma conexão Bluetooth curta para iniciar uma automação do app Atalhos do iPhone. A central então usa o Wi-Fi já salvo no Android. Não exige conta no Hotspot Auto.

![Painel com dados de exemplo](docs/06-painel.png)

## Antes de instalar

- Voltado a centrais FYT com a interface de serviço `com.syu.ms.toolkit`, módulo Bluetooth 2 e protocolo compatível com BLINK 2161. A referência de desenvolvimento foi uma UIS8581A com Android 10. Não presuma compatibilidade com outras placas, versões ou ROMs.
- Esta versão pública ainda precisa de teste físico. A versão anterior, privada, validou o pulso na central de referência. Este aplicativo usa outro identificador. Pause qualquer monitor anterior para evitar dois controladores simultâneos.
- Faça a instalação e os testes com o carro estacionado, sem ligação em curso. A conexão pode transferir áudio e microfone temporariamente. O app tenta esperar o fim de chamadas identificadas pela central. Ele não sabe se o iPhone já está em uma ligação antes de conectar.
- Use um nome de Wi-Fi exclusivo. O app compara o nome da rede, que não é uma prova de identidade. Ele não muda a prioridade dos Wi-Fis nem força a troca quando a central já está em outra rede.

## Configuração

1. Pareie o iPhone com o Bluetooth da central. No Hotspot Auto, escolha o iPhone na lista. Os quatro caracteres finais ajudam a distinguir telefones com nomes iguais. Se a lista estiver vazia, volte do Bluetooth e toque em Atualizar. Se não houver módulo compatível, não prossiga.
2. No iPhone, abra **Atalhos › + › Editar**. Pesquise **Bluetooth** e selecione o resultado na seção **Automação**. Algumas versões têm o caminho **Atalhos › Automação › + › Bluetooth**.
3. Em **Dispositivo**, escolha **a multimídia**. Selecione **For conectado** e **Executar Imediatamente**. Avance para o editor de ações. Se necessário, crie uma automação em branco.
4. Pesquise **Definir Acesso Pessoal**, configure **Ativar Acesso Pessoal** e salve. Evite a opção Alternar, que pode desligar o hotspot quando ele já estiver ligado.
5. Abra **Ajustes › Acesso Pessoal** no iPhone e habilite **Permitir Acesso a Outros**. Conecte o Android da central à rede do iPhone. Volte ao Hotspot Auto, autorize a leitura do nome da rede e confira o nome antes de salvar. Se não aparecer, confira a localização do Android.
6. Confirme em **Ativar monitor**. Teste com o Bluetooth desconectado, mas ainda pareado. Toque em **Testar pulso** e confirme no iPhone que a automação rodou. Confira a conexão à internet no painel.

[Guia de acionadores da Apple](https://support.apple.com/pt-br/guide/shortcuts/apde31e9638b/ios) · [Acesso Pessoal](https://support.apple.com/pt-br/111785) · [Galeria](docs/03-atalhos.png)

## Comportamento

- Ao receber o evento de partida ou de retomada, solicita o pulso assim que o serviço FYT estiver pronto. O retorno da tela também pode ser interpretado como uma retomada. As ROMs podem atrasar ou bloquear a inicialização.
- Quando reconhece o iPhone escolhido, espera cerca de quatro segundos antes de solicitar a desconexão. Isso inclui conexões manuais e automáticas da FYT. Toque em **Pausar** antes de usar o Bluetooth continuamente. Aguarde o fim de um pulso em andamento.
- Com a tela ligada, consulta o estado do Wi-Fi a cada 30 segundos. Sem Wi-Fi conectado, espera 90 segundos a partir da detecção da queda e tenta novamente após mais cinco minutos. O limite é de dois pulsos por interrupção. Uma falha isolada de internet com o Wi-Fi conectado não inicia um pulso.
- Em **Ajustes**, troque o telefone e a rede, reveja o tutorial ou apague a configuração. O pareamento, a rede salva pelo Android e a automação do iOS são gerenciados separadamente.

## Privacidade e permissões

O telefone escolhido é identificado localmente pelo nome e endereço Bluetooth, e a rede pelo SSID. Esses valores e o estado do monitor ficam nas preferências privadas da instalação. O Android pode fazer seus próprios registros. O app não pede senha de Wi-Fi, código de pareamento, conta Apple, agenda, microfone ou câmera. O backup automático está desabilitado.

A permissão de localização precisa é usada para ler o SSID no Android. Não são consultadas coordenadas. O serviço em primeiro plano exibe uma notificação e recebe avisos de inicialização. O vínculo com a FYT consulta a lista de pareados e o estado da chamada. Não há SDK de anúncios nem de análise.

O teste periódico abre uma conexão TCP curta a **1.1.1.1, porta 443**, na rede escolhida. O operador do destino vê o IP de origem e o horário. Nenhum nome de rede, telefone ou conteúdo de aplicativos é enviado pelo teste. Esse tráfego pode consumir dados e energia. Uma resposta confirma o acesso a esse destino, sem garantir acesso a todos os sites.

## Código e testes

- Para conferir a interface, extraia o ZIP e abra `preview/index.html` no navegador. É uma demonstração local com dados fictícios. Os botões que dependem do Android não abrem os ajustes reais. Os arquivos de demonstração ficam fora do APK.
- Para compilar, use JDK 17, Android SDK 35, Gradle 8.9 e o plugin Android 8.7.3. Abra a pasta raiz no Android Studio ou execute `gradle :app:assembleDebug` com Gradle instalado. Não há wrapper nem chaves de assinatura no projeto. O APK local sairá em `app/build/outputs/apk/debug/`. Para distribuir sua própria compilação, use sua própria chave e guarde-a fora do repositório.
- O projeto usa APIs legadas de reconexão Wi-Fi e mira a geração Android 10 das centrais FYT. O alvo 28 é intencional. A distribuição é experimental, fora da Play Store.
- Para testar a interface, use Node.js 18 ou superior e execute `node tests/ui.cjs`. Não há dependências npm. O teste cobre seleção, permissão, troca de rede, confirmação, pausa, retomada e exclusão.
- Antes de uma release, valide em hardware o boot frio, a suspensão e retomada, uma queda prolongada, a indisponibilidade do iPhone, chamadas, o segundo telefone e a pausa. Não publique logs brutos ou capturas com dados reais.

## Licença

MIT. Veja [LICENSE](LICENSE). Hotspot Auto é um projeto independente, sem afiliação com Apple ou FYT.