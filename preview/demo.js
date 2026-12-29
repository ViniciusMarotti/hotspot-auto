// Prévia no navegador. Estes dados fictícios não fazem parte do APK.
function demo(k, v) {
  if (k === "language") S.language = v;
  if (k === "associate") pick.allowed = true;
  if (k === "mode") S.browse = v;
  if (k === "pause") S.active = false;
  if (k === "resume") S.active = true;
  if (k === "reset") {
    S.configured = false;
    S.saved = "";
    S.active = false;
  }
  if (k === "save") {
    S.mode = mode;
    S.configured = true;
    S.any = any;
    S.revision++;
    S.phone = pick ? pick.name : "";
    S.saved = chosen;
    S.active = true;
  }
  if (k === "test") S.pulse = "Pulso concluído • Bluetooth desconectado";
  receive(S);
}
if (!window.Native) {
  let demoState = {
    report:
      "Hotspot Auto 0.4.0 • Android API 29 • Central de exemplo • FYT: sim • Adaptador Android: sim • Modo: fyt",
    mode: "fyt",
    browse: "fyt",
    adapter: true,
    btPermission: true,
    revision: 0,
    devices: [
      { id: "A001", name: "iPhone Azul" },
      { id: "B002", name: "iPhone Prata" },
    ],
    ssid: "Rota Azul",
    saved: "",
    phone: "",
    active: false,
    ready: true,
    permission: true,
    updated: new Date(2026, 0, 1, 9, 41, 20).getTime(),
    status: "Wi-Fi conectado • internet respondeu",
    pulse: "Pulso concluído • Bluetooth desconectado",
    ok: 24,
    fail: 0,
    drops: 0,
  };
  const route = location.hash.slice(1).split("-");
  const name = route.pop();
  demoState.language = route[0] || "pt";
  if (demoState.language !== "pt") {
    demoState.devices[0].name = "iPhone 01";
    demoState.devices[1].name = "iPhone 02";
    demoState.ssid = "Marotti Wi-Fi";
  }
  demoState.report =
    "Hotspot Auto 0.4.0 • Android API 29 • FYT ✓ • Bluetooth ✓";
  if (["home", "help", "settings"].includes(name)) {
    demoState.saved = demoState.ssid;
    demoState.phone = demoState.devices[0].name;
    demoState.active = true;
  }
  if (name === "consent") {
    mode = "radio";
    page = "consent";
  }
  if (stages.includes(name) || ["home", "settings", "help"].includes(name))
    page = name;
  if (page !== "welcome") {
    pick = demoState.devices[0];
    chosen = demoState.ssid;
  }
  if (name === "recover") {
    page = "home";
    demoState.saved = demoState.ssid;
    demoState.ssid = "";
    demoState.active = true;
    demoState.phone = demoState.devices[0].name;
    demoState.remaining = 42;
    demoState.status = "Aguardando conexão Wi-Fi";
  }
  demoState.updated = Date.now();
  receive(demoState);
}
