// Prévia no navegador. Estes dados fictícios não fazem parte do APK.
function demo(k, v) {
  if (k === "pause") S.active = false;
  if (k === "resume") S.active = true;
  if (k === "reset") {
    S.saved = "";
    S.active = false;
  }
  if (k === "save") {
    S.phone = pick.name;
    S.saved = chosen;
    S.active = true;
  }
  if (k === "test") S.pulse = "Pulso concluído • Bluetooth desconectado";
  receive(S);
}
if (!window.Native) {
  let demoState = {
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
  const name = location.hash.slice(1);
  if (["home", "help", "settings"].includes(name)) {
    demoState.saved = demoState.ssid;
    demoState.phone = demoState.devices[0].name;
    demoState.active = true;
  }
  if (stages.includes(name) || ["home", "settings", "help"].includes(name))
    page = name;
  if (page !== "welcome") {
    pick = demoState.devices[0];
    chosen = demoState.ssid;
  }
  demoState.updated = Date.now();
  receive(demoState);
}
