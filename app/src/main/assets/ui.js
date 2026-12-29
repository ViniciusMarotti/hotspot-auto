"use strict";
const icons = {
  pulse: "M2 12h5l3-8 4 16 3-10h5",
  phone: "M8 2h8q3 0 3 3v14q0 3-3 3H8q-3 0-3-3V5q0-3 3-3M10 18h4",
  wifi: "M2 8Q12 0 22 8M5 12q7-6 14 0M8.5 15.5q3.5-3 7 0M12 19v.2",
  bt: "M6 6l12 12-6 4V2l6 4L6 18",
  back: "M20 12H4m7-7-7 7 7 7",
  next: "M4 12h16m-7-7 7 7-7 7",
  shield: "M12 2 3 6v5q0 7 9 11 9-4 9-11V6ZM8 12l3 3 5-6",
  check: "M4 12l5 5L20 6",
  play: "M6 4v16l14-8Z",
  pause: "M8 5v14m8-14v14",
  menu: "M4 7h5m4 0h7M4 17h10m4 0h2M9 5v4h4V5ZM14 15v4h4v-4Z",
  info: "M12 10v7m0-11v.4M22 12a10 10 0 1 0-20 0 10 10 0 1 0 20 0",
  reload: "M20 10a8 8 0 1 0-1 7M20 4v6h-6",
  time: "M22 12a10 10 0 1 0-20 0 10 10 0 1 0 20 0M12 6v6l4 2",
  down: "M12 3v18m-6-6 6 6 6-6",
  book: "M12 6Q7 3 2 5v14q5-2 10 1 5-3 10-1V5q-5-2-10 1v14",
};
function icon(k) {
  return (
    '<svg aria-hidden="true" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.9" stroke-linecap="round" stroke-linejoin="round"><path d="' +
    icons[k] +
    '"/></svg>'
  );
}
function art() {
  return `<svg class="art" viewBox="0 0 540 408" aria-hidden="true">
<defs><radialGradient id="glow"><stop stop-color="#207c76" stop-opacity=".65"/><stop offset="1" stop-color="#0f393e" stop-opacity="0"/></radialGradient>
<linearGradient id="edge" x2="1" y2=".8"><stop stop-color="#93ffe3"/><stop offset=".42" stop-color="#448d87"/><stop offset="1" stop-color="#19383b"/></linearGradient>
<linearGradient id="glass" x2=".15" y2="1"><stop stop-color="#1d5956"/><stop offset="1" stop-color="#0c1e26"/></linearGradient>
<linearGradient id="path"><stop stop-color="#64bfff"/><stop offset="1" stop-color="#78ffd0"/></linearGradient>
<pattern id="dots" width="19" height="19" patternUnits="userSpaceOnUse"><circle cx="4" cy="4" r="1" fill="#66dfd3" opacity=".24"/></pattern></defs>
<ellipse cx="270" cy="201" rx="266" ry="202" fill="url(#glow)"/>
<rect x="36" y="22" width="471" height="367" rx="160" fill="url(#dots)"/>
<g stroke="#56d8c7" fill="none" opacity=".22"><circle cx="273" cy="202" r="122"/><circle cx="273" cy="202" r="158"/><circle cx="273" cy="202" r="191" stroke-dasharray="4 10"/></g>
<g transform="translate(273 202) rotate(12)">
<rect x="-79" y="-140" width="158" height="288" rx="32" fill="#061215" stroke="#25474c" stroke-width="4"/>
<rect x="-80" y="-146" width="160" height="287" rx="32" fill="#081b20" stroke="url(#edge)" stroke-width="4"/>
<rect x="-70" y="-136" width="140" height="266" rx="24" fill="url(#glass)"/>
<rect x="-24" y="-126" width="48" height="12" rx="6" fill="#08171a"/>
<path d="M-23 118h46" stroke="#609f9c" stroke-width="4" stroke-linecap="round"/>
<g stroke="#8bffdf" stroke-width="9" stroke-linecap="round" fill="none"><path d="M-43-27q43-37 86 0M-28-9q28-23 56 0M-13 9q13-10 26 0"/></g><circle cy="27" r="6" fill="#8bffdf"/></g>
<path id="route" d="M68 284h68c55 0 33 65 93 65h116c57 0 42-70 92-70h22q33 0 33-33V133" stroke="#0a2026" fill="none" stroke-width="15"/>
<use href="#route" stroke-linecap="round" style="stroke:url(#path);stroke-width:4;stroke-dasharray:9 9"/>
<path d="M68 284h68c55 0 33 65 93 65h116c57 0 42-70 92-70h22q33 0 33-33V133" fill="none" stroke="url(#path)" stroke-width="4" stroke-dasharray="7 9" stroke-linecap="round"/>
<g transform="translate(72 282)"><circle r="45" fill="#0d202b" stroke="#306486" stroke-width="2"/><path d="M-12-12 12 12 0 21V-21L12-12-12 12" fill="none" stroke="#8bcfff" stroke-width="4" stroke-linecap="round" stroke-linejoin="round"/></g>
<circle cx="492" cy="125" r="27" fill="#113937" stroke="#51b79f"/><path d="M481 125l7 7 14-15" stroke="#81ffd8" stroke-width="4" stroke-linecap="round" fill="none"/>
<circle cx="121" cy="160" r="5" fill="#6cd3cd"/><circle cx="414" cy="129" r="5" fill="#96ffd6"/></svg>`;
}
const $ = document.getElementById("app"),
  native = window.Native;
const esc = (s) =>
  String(s == null ? "" : s)
    .replace(/&/g, "&amp;")
    .replace(/</g, "&lt;")
    .replace(/>/g, "&gt;")
    .replace(/"/g, "&quot;");
const button = (key, label, ico = "", style = "", disabled = false) =>
  '<button data-do="' +
  key +
  '" class="' +
  style +
  '" ' +
  (disabled ? "disabled" : "") +
  ">" +
  (ico && ico !== "next" ? icon(ico) : "") +
  label +
  (ico === "next" ? icon(ico) : "") +
  "</button>";
const primary = (key, label, blocked = false) =>
  button(key, label, "next", "primary forward", blocked);
const hint = (s, k = "info") =>
  '<div class="hint">' + icon(k) + esc(s) + "</div>";
const sym = (k, green = false) =>
  '<span class="symbol ' + (green ? "green" : "") + '">' + icon(k) + "</span>";
let page = "",
  pick = null,
  shown = "",
  setup = false,
  waiting = "",
  S = { devices: [] };
let mode = "fyt",
  any = false,
  revision = 0;
let consent = false;
const names = {
  wifi: "Somente Wi-Fi",
  android: "Manter conectado",
  fyt: "Pulso automático",
  native: "Pulso automático",
  radio: "Pulso experimental",
};
const pulsing = (m) => ["fyt", "native", "radio"].includes(m);
const stages = ["welcome", "modes", "phone", "guide", "wifi", "review"];
const label = (t) => '<div class="eyebrow">' + t + "</div>";
function receive(s) {
  S = s;
  const configured = s.configured || s.saved;
  if (!page) page = configured ? "home" : "welcome";
  if (waiting === "reset" && !configured) {
    page = "welcome";
    pick = null;
    setup = false;
    waiting = "";
  }
  if (waiting === "save" && configured && s.active && s.revision !== revision) {
    page = "home";
    waiting = "";
    setup = false;
  }
  if (pick && s.devices.length)
    pick =
      s.devices.find((d) => d.id === pick.id && d.name === pick.name) || null;
  draw();
}
function draw() {
  const flow =
    mode === "wifi" ? ["welcome", "modes", "wifi", "review"] : stages;
  const step = flow.indexOf(page);
  const current = S.mode || "fyt",
    pulse = pulsing(current);
  const network = any ? "Qualquer Wi-Fi" : chosen;
  const header =
    '<header><div class="brand"><div class="logo">' +
    icon("pulse") +
    '</div>Hotspot Auto<span class="credit">por Marotti</span></div>' +
    (step > 0
      ? '<div class="steps">Etapa ' +
        step +
        " de " +
        (flow.length - 1) +
        flow
          .slice(1)
          .map((_, n) => n + 1)
          .map((i) => '<b class="' + (i <= step ? "done" : "") + '"></b>')
          .join("") +
        "</div>"
      : page === "consent"
        ? button("modes", "Voltar", "back", "ghost")
        : page === "home"
          ? button("settings", "Ajustes", "menu", "ghost")
          : page === "welcome"
            ? '<div class="sub">Android 9+</div>'
            : button("home", "Painel", "back", "ghost")) +
    "</header>";
  let body = "",
    left = button("back", "Voltar", "back", "ghost"),
    right = "",
    note = "";
  switch (page) {
    case "welcome":
      body =
        '<div class="hero"><div>' +
        label("Acesso Pessoal do iPhone") +
        "<h1>O Wi-Fi caiu?<br><em>O app tenta<br>reconectar.</em></h1><p>Em centrais compatíveis, o app aciona o atalho do iPhone para religar o hotspot sem você pegar o celular.</p>" +
        primary("modes", "Começar configuração") +
        "</div>" +
        art() +
        "</div>";
      left = hint("Configure com o carro estacionado.");
      right = hint("Sem conta. Ajustes salvos na central.", "shield");
      break;
    case "modes": {
      const card = (id, ico, available, desc) =>
        button(
          "use-" + id,
          "<span>" +
            sym(ico, available) +
            "<strong>" +
            {
              fyt: "Reconexão automática",
              native: "Reconexão automática",
              radio: "Reconexão automática",
              android: "Manter o viva-voz",
              wifi: "Somente Wi-Fi",
            }[id] +
            "</strong><small>" +
            desc +
            "</small><b>" +
            (id === "radio"
              ? "Ver riscos →"
              : pulsing(id)
                ? "Configurar →"
                : "Selecionar →") +
            "</b></span>",
          "",
          pulsing(id) ? "choice focusChoice" : "choice",
          !available,
        );
      const auto = S.ready ? "fyt" : S.direct ? "native" : "radio";
      body =
        label("Acesso Pessoal do iPhone") +
        '<h1>E se o Wi-Fi cair?</h1><div class="choices">' +
        (S.ready || S.adapter
          ? card(
              auto,
              "pulse",
              true,
              "Após 90 s sem Wi-Fi, a central tenta reativar o hotspot pelo Bluetooth e desconecta.",
            )
          : "") +
        (S.adapter
          ? card(
              "android",
              "bt",
              true,
              "O iPhone fica conectado ao carro. O atalho só roda quando o Bluetooth conecta.",
            )
          : "") +
        card(
          "wifi",
          "wifi",
          true,
          "A central procura a rede salva. O hotspot do celular precisa estar ligado.",
        ) +
        "</div>";
      right = S.disabledFyt
        ? button("fytSettings", "Ver serviço desativado", "info")
        : hint(
            S.ready || S.direct
              ? "Na partida, a reconexão automática começa sem esperar os 90 s."
              : S.adapter
                ? "O pulso experimental desliga todo o Bluetooth da central."
                : "Bluetooth não detectado. O Wi-Fi funciona sem ele.",
          );
      break;
    }
    case "consent": {
      body =
        label("Pulso experimental") +
        '<h1>Desligar o Bluetooth do carro?</h1><p style="margin:1.5vw 0">Ao ligar a central, ao acordar ou após 90 s sem Wi-Fi, o app pode desligar e religar o Bluetooth para o iPhone reconectar sozinho. Depois de 5 segundos conectado, desliga o Bluetooth da central e deixa desligado.</p><div class="box">Use só com um iPhone pareado e sem outros acessórios Bluetooth. O pulso pode interromper áudio e chamadas. Se a central não reconectar sozinha, o atalho não vai disparar.</div>';
      left = button("modes", "Cancelar", "back");
      right = primary("consentYes", "Autorizo ligar e desligar");
      break;
    }
    case "phone":
      body =
        '<div class="split"><div class="col">' +
        label(names[mode]) +
        "<h1>Escolha seu<br>iPhone</h1><p>Abra Ajustes › Bluetooth no iPhone. Pareie com a central e selecione o aparelho ao lado.</p>" +
        button("bt", "Abrir Bluetooth da central", "bt") +
        '</div><div><div class="row spread"><h2>Pareados</h2>' +
        button("refresh", "Atualizar", "reload", "ghost") +
        '</div><div class="list">' +
        (mode !== "fyt" && !S.btPermission
          ? button("btPermission", "Permitir Bluetooth", "bt")
          : S.devices
              .map(
                (d, i) =>
                  '<button class="device ' +
                  (pick && pick.id === d.id && pick.name === d.name
                    ? "selected"
                    : "") +
                  '" data-do="select' +
                  i +
                  '">' +
                  sym("phone") +
                  '<div><div class="cut">' +
                  esc(d.name) +
                  '</div><div class="sub">Final ' +
                  esc(d.id) +
                  '</div></div><div class="ring"></div></button>',
              )
              .join("") ||
            '<div class="box"><p>' +
              (S.ready || mode !== "fyt"
                ? "Nenhum aparelho encontrado. Volte após o pareamento e toque em Atualizar."
                : "Aguardando o módulo Bluetooth FYT. Se esta mensagem persistir, confira a compatibilidade da central.") +
              "</p></div>") +
        "</div></div></div>";
      const validPick = pick && S.browse === mode && S.devices.includes(pick);
      const single = mode !== "radio" || S.devices.length === 1;
      if (!single)
        note = hint(
          "Este pulso exige só um iPhone pareado e Bluetooth ligado.",
        );
      if (mode === "native" && validPick && !pick.allowed)
        right = primary("associate", "Autorizar no Android");
      else right = primary("guide", "Continuar", !validPick || !single);
      break;
    case "guide":
    case "help":
      body =
        label("No iPhone  /  Atalhos") +
        '<h1>Crie a automação</h1><div class="guide"><div>' +
        [
          "No iPhone, abra <strong>Atalhos › + › Editar</strong>. Busque <strong>Bluetooth</strong> e toque no resultado em <strong>Automação</strong>.",
          "Em <strong>Dispositivo</strong>, escolha a multimídia já pareada. Marque <strong>For conectado</strong>.",
          "Selecione <strong>Executar Imediatamente</strong>. Na busca de ações, digite <strong>Definir Acesso Pessoal</strong>.",
          "Escolha <strong>Ativar Acesso Pessoal</strong> e salve.",
        ]
          .map(
            (s, i) =>
              '<div class="line"><span class="num">' +
              (i + 1) +
              "</span><div>" +
              s +
              "</div></div>",
          )
          .join("") +
        '</div><div class="box">' +
        label("Resumo da automação") +
        '<div class="row flow">' +
        sym("bt") +
        '<div><div class="sub">For conectado</div><b>Bluetooth do carro</b></div></div><div style="margin:.55vw 1.8vw;color:#76989c">' +
        icon("down") +
        '</div><div class="row flow">' +
        sym("wifi", true) +
        '<div><div class="sub">Executar</div><b>Ativar Acesso Pessoal</b></div></div></div></div>';
      if (page === "help")
        left = button("settings", "Ajustes", "back", "ghost");
      right = primary(
        page === "help" ? "home" : "wifi",
        page === "help" ? "Voltar ao painel" : "Criei a automação",
      );
      note = hint("Outra entrada no Atalhos é Automação › + › Bluetooth.");
      break;
    case "wifi":
      body =
        '<div class="split"><div class="col">' +
        label("Wi-Fi") +
        "<h1>Escolha o<br>hotspot</h1><p>Ative o hotspot no celular. No iPhone, abra Ajustes › Acesso Pessoal › Permitir Acesso a Outros. Conecte a central e volte aqui.</p>" +
        button("wifiSettings", "Escolher rede Wi-Fi", "wifi") +
        '</div><div class="box">' +
        label("Rede atual da central") +
        (S.ssid
          ? '<div class="row">' +
            sym("wifi", true) +
            '<div><h2 class="cut">' +
            esc(S.ssid) +
            '</h2><div class="sub">Conectada</div></div></div><p style="margin-top:1.6vw">Confira o nome antes de salvar. Para trocar, escolha outra rede no Android.</p>'
          : "<p>" +
            (S.permission
              ? "Conecte-se ao Wi-Fi e confira se a localização da central está ligada."
              : "O Android exige permissão de localização para ler o nome da rede. O Hotspot Auto não consulta coordenadas.") +
            '</p><div class="row">' +
            button(
              S.permission ? "location" : "permission",
              S.permission ? "Abrir localização" : "Permitir leitura da rede",
              "wifi",
            ) +
            "</div>") +
        "</div></div>";
      right = primary("review", "Usar esta rede", !S.ssid);
      note = button("any", "Qualquer Wi-Fi", "wifi", "ghost");
      break;
    case "review":
      body =
        '<div class="split"><div class="col">' +
        label(names[mode]) +
        "<h1>Tudo pronto<br>para ligar?</h1><p>" +
        (mode === "wifi"
          ? "O Android escolhe entre as redes salvas. O monitor pede reconexão quando o Wi-Fi cai. O hotspot precisa estar ligado."
          : mode === "android"
            ? "Quando a central conectar o iPhone, o atalho ativa o hotspot. O app pede reconexão Wi-Fi. Áudio e chamadas podem ficar na central."
            : mode === "radio"
              ? "Você autorizou o controle do Bluetooth inteiro da central. Após a conexão breve, ele fica desligado. Use Testar pulso com o carro parado."
              : "Ao ligar ou acordar, a central tenta um pulso de " +
                (mode === "native" ? 5 : 4) +
                " segundos. Se o Wi-Fi cair, tenta de novo após 90 segundos.") +
        '</p></div><div class="box">' +
        label("Sua configuração") +
        '<div class="row">' +
        sym("phone") +
        '<div><div class="sub">Bluetooth</div><h2 class="cut">' +
        esc(
          mode === "wifi"
            ? "Sem Bluetooth"
            : pick
              ? pick.name
              : "Escolha novamente",
        ) +
        '</h2></div></div><div class="row">' +
        sym("wifi", true) +
        '<div><div class="sub">Hotspot</div><h2 class="cut">' +
        esc(network) +
        '</h2></div></div><p class="small" style="margin-top:1.5vw">' +
        (!any && S.ssid !== chosen
          ? "A rede mudou. Volte à etapa anterior."
          : "O app testa a internet a cada 30 s na rede indicada. O destino recebe seu IP.") +
        "</p></div></div>";
      note = hint(
        pulsing(mode)
          ? "O áudio pode mudar durante o pulso."
          : any
            ? "O teste roda em toda rede Wi-Fi conectada."
            : "A senha fica no Android.",
      );
      right = primary(
        "save",
        "Ativar monitor",
        S.browse !== mode ||
          (mode === "radio" && (!consent || S.devices.length !== 1)) ||
          (mode === "native" && (!pick || !pick.allowed)) ||
          (mode !== "wifi" && (!pick || !S.devices.includes(pick))) ||
          (!any && (!chosen || S.ssid !== chosen)),
      );
      break;
    case "home": {
      let linked = S.any
          ? /^Wi-Fi conectado/.test(S.status)
          : S.ssid && S.ssid === S.saved,
        ok =
          linked &&
          /internet respondeu/.test(S.status) &&
          Date.now() - S.updated < 75000;
      const countdown = pulse && !linked && S.remaining > 0 && !S.busy;
      const stat = (i, t, v) =>
        '<div class="stat"><div class="sub">' +
        icon(i) +
        t +
        '</div><b class="cut">' +
        esc(v) +
        "</b></div>";
      body =
        '<div class="story"><div><div class="row" style="margin-bottom:1.5vw"><div class="pill ' +
        (!S.active || !ok ? "warn" : "") +
        '"><span class="dot"></span>' +
        (S.active ? "Monitor ativo" : "Monitor pausado") +
        "</div></div><h1>" +
        (!S.active
          ? "Monitor pausado"
          : ok
            ? "Internet conectada"
            : linked
              ? "Wi-Fi conectado"
              : countdown || S.busy
                ? "Reconectando…"
                : "Aguardando hotspot") +
        '</h1><p class="cut" style="max-width:49vw">' +
        esc(
          S.active
            ? countdown
              ? "Nova tentativa pelo Bluetooth em " + S.remaining + " s"
              : current === "wifi" || S.status === "Wi-Fi desligado"
                ? S.status
                : S.pulse
            : "Retome para usar a automação.",
        ) +
        "</p></div>" +
        art() +
        '</div><div class="stats">' +
        stat("phone", names[current], S.phone || "Sem Bluetooth") +
        stat("wifi", "Rede monitorada", S.any ? "Qualquer Wi-Fi" : S.saved) +
        stat(
          "time",
          "Último teste",
          S.active && S.updated
            ? new Date(S.updated).toLocaleTimeString("pt-BR") +
                " · " +
                (ok ? "OK" : linked ? "Verificar" : "Sem rede")
            : "—",
        ) +
        "</div>";
      left = button(
        S.active ? "pause" : "resume",
        S.active ? "Pausar" : "Retomar",
        S.active ? "pause" : "play",
      );
      right = button(
        "test",
        pulse ? "Testar pulso" : "Testar Wi-Fi",
        "pulse",
        "primary",
        !S.active,
      );
      note = hint(
        pulse
          ? "Teste com o carro parado e sem ligação."
          : "A seleção da rede fica com o Android.",
      );
      break;
    }
    case "settings":
      body =
        label(names[current]) +
        '<h1>Ajustes</h1><div class="guide"><div class="box"><h2>Diagnóstico</h2><p style="margin:1vw 0">' +
        esc(S.active ? S.status : "Pausado") +
        '</p><p class="small">Nesta sessão · ' +
        S.ok +
        " respostas · " +
        S.fail +
        " falhas · " +
        S.drops +
        ' quedas</p><p class="small" style="margin-top:1vw">' +
        esc(S.report) +
        "</p></div><div>" +
        button("change", "Trocar modo ou rede", "wifi") +
        "<br>" +
        button("help", "Tutorial dos Atalhos", "book") +
        "<br>" +
        button("report", "Copiar diagnóstico", "info") +
        "</div></div>";
      left = button("home", "Painel", "back", "ghost");
      right = button("forget", "Esquecer configuração", "reload", "ghost");
      break;
    case "forget":
      body =
        label("Privacidade") +
        '<h1>Esquecer configuração?</h1><p style="margin-top:1.5vw">O Hotspot Auto vai parar e apagar suas escolhas locais. O pareamento e a rede continuam na central. Autorizações de dispositivo associado deste app serão removidas.</p>';
      left = button("settings", "Cancelar", "back", "ghost");
      right = primary("reset", "Esquecer e parar");
      break;
  }
  const html =
    header +
    "<section>" +
    body +
    "</section><footer>" +
    left +
    note +
    right +
    "</footer>";
  if (shown !== html) {
    const prev = $.querySelector(".list");
    let offset = prev ? prev.scrollTop : 0;
    $.innerHTML = html;
    shown = html;
    if ($.querySelector(".list")) $.querySelector(".list").scrollTop = offset;
  }
}
let chosen = "";
function go(p) {
  page = p;
  draw();
  window.scrollTo(0, 0);
}
function goBack() {
  if (page === "home" || page === "welcome") return false;
  if (page === "consent") go("modes");
  else if (page === "forget" || page === "help") go("settings");
  else if (page === "settings") go("home");
  else if (page === "modes" && setup) go("settings");
  else if (page === "wifi" && mode === "wifi") go("modes");
  else go(stages[stages.indexOf(page) - 1]);
  return true;
}
function act(k, v = "") {
  if (native) native.action(k, v);
  else demo(k, v);
}
$.onclick = (e) => {
  const btn = e.target.closest("button");
  if (!btn || btn.disabled) return;
  const k = btn.dataset.do;
  if (k.startsWith("select")) {
    pick = S.devices[+k.slice(6)];
    draw();
    return;
  }
  if (k.startsWith("use-")) {
    mode = k.slice(4);
    pick = null;
    any = false;
    consent = false;
    act("mode", mode);
    if (mode === "radio") {
      go("consent");
      return;
    }
    go(mode === "wifi" ? "wifi" : "phone");
    return;
  }
  switch (k) {
    case "associate":
      act(
        "associate",
        JSON.stringify({
          index: S.devices.indexOf(pick),
          id: pick.id,
          name: pick.name,
        }),
      );
      break;
    case "consentYes":
      consent = true;
      go("phone");
      break;
    case "change":
      setup = true;
      pick = null;
      go("modes");
      break;
    case "back":
      goBack();
      break;
    case "any":
      any = true;
      chosen = "";
      go("review");
      break;
    case "review":
      any = false;
      chosen = S.ssid;
      go(k);
      break;
    case "wifiSettings":
      act("wifi");
      break;
    case "save":
      revision = S.revision;
      waiting = "save";
      act(
        k,
        JSON.stringify({
          mode,
          any,
          ...(mode === "radio" ? { consent } : {}),
          index: S.devices.indexOf(pick),
          phone: pick ? pick.name : "",
          id: pick ? pick.id : "",
          ssid: chosen,
        }),
      );
      break;
    case "reset":
      waiting = "reset";
      act(k);
      break;
    case "modes":
    case "settings":
    case "home":
    case "phone":
    case "guide":
    case "wifi":
    case "help":
    case "forget":
      go(k);
      break;
    default:
      act(k);
  }
};
window.receive = receive;
window.goBack = goBack;
