// No dependencies. Runs the same UI state machine as the local WebView.
const assert = require("node:assert/strict");
const fs = require("node:fs"),
  vm = require("node:vm"),
  path = require("node:path");
const root = { querySelector: () => null };
const calls = [];
const world = {
  window: {
    Native: { action: (k, v) => calls.push([k, v]) },
    scrollTo: () => {},
  },
  document: { getElementById: () => root },
};
vm.createContext(world);
vm.runInContext(
  fs.readFileSync(
    path.join(__dirname, "../app/src/main/assets/languages.js"),
    "utf8",
  ),
  world,
);
vm.runInContext(
  fs.readFileSync(path.join(__dirname, "../app/src/main/assets/ui.js"), "utf8"),
  world,
);
const click = (k) =>
  root.onclick({ target: { closest: () => ({ dataset: { do: k } }) } });
const update = (o) => world.receive({ ...state, ...o });
const state = {
  browse: "fyt",
  revision: 0,
  active: false,
  ssid: "",
  devices: [],
  ready: false,
  saved: "",
  permission: false,
};
function has(s) {
  assert.ok(root.innerHTML.includes(s), s);
  assert.ok(root.innerHTML.includes("por Marotti"));
}
update();
has("Começar configuração");
click("modes");
has("Somente Wi-Fi");
click("use-fyt");
has("Aguardando o módulo");
state.ready = true;
update();
has("Nenhum aparelho");
state.devices = [
  { name: "<b>Exemplo</b>", id: "A001" },
  { name: "Segundo", id: "B002" },
];
update();
has("&lt;b&gt;Exemplo&lt;/b&gt;");
click("select1");
click("guide");
has("Executar Imediatamente");
click("wifi");
has("Permitir leitura");
update({ devices: [], permission: true });
has("Abrir localização");
state.ssid = "Rede de teste";
state.permission = true;
update();
click("review");
has("Segundo");
has("Rede de teste");
update({ ssid: "Outra" });
has("A rede mudou");
update();
click("save");
assert.equal(calls.at(-1)[0], "save");
assert.deepEqual(JSON.parse(calls.at(-1)[1]), {
  mode: "fyt",
  any: false,
  index: 1,
  phone: "Segundo",
  id: "B002",
  ssid: state.ssid,
});
Object.assign(state, {
  revision: 1,
  saved: state.ssid,
  phone: "Segundo",
  active: true,
  updated: Date.now(),
  status: "Wi-Fi conectado • internet respondeu",
  pulse: "Bluetooth em espera",
});
update();
has("Internet conectada");
update({ remaining: 42, ssid: "", status: "Aguardando conexão Wi-Fi" });
has("Reconectando");
has("42 s");
update();
assert.ok(!root.innerHTML.includes("42 s"));
click("pause");
assert.equal(calls.at(-1)[0], "pause");
update({ active: false });
has("Retomar");
click("resume");
assert.equal(calls.at(-1)[0], "resume");
update();
click("test");
assert.equal(calls.at(-1)[0], "test");
click("settings");
has("Diagnóstico");
click("forget");
click("reset");
update({ active: false, saved: "" });
has("Começar configuração");
click("modes");
click("use-wifi");
update({ browse: "wifi", devices: [], ssid: "", permission: false });
click("any");
has("Sem Bluetooth");
has("Qualquer Wi-Fi");
click("save");
assert.deepEqual(JSON.parse(calls.at(-1)[1]), {
  mode: "wifi",
  any: true,
  index: -1,
  phone: "",
  id: "",
  ssid: "",
});
update({
  configured: true,
  revision: 2,
  mode: "wifi",
  saved: "",
  ssid: "",
  any: true,
});
has("Testar Wi-Fi");
has("Qualquer Wi-Fi");
click("settings");
click("change");
update({ adapter: true, ready: false });
click("use-android");
update({ browse: "android", btPermission: false });
has("Permitir Bluetooth");
update({ browse: "android", btPermission: true });
click("select0");
click("guide");
click("wifi");
click("review");
has("Áudio e chamadas");
click("save");
assert.equal(JSON.parse(calls.at(-1)[1]).mode, "android");
update({ mode: "android", revision: 3 });
has("Testar Wi-Fi");
assert.ok(!root.innerHTML.includes("Testar pulso"));
click("settings");
click("change");
update({ adapter: true, direct: false, ready: false });
has("Ver detalhes");
click("use-radio");
has("Autorizo ligar e desligar");
click("consentYes");
update({ browse: "radio", btPermission: true });
has("só um iPhone");
const one = [state.devices[0]];
update({ browse: "radio", btPermission: true, devices: one });
click("select0");
click("guide");
click("wifi");
click("review");
has("inteiro da central");
click("save");
assert.equal(JSON.parse(calls.at(-1)[1]).consent, true);
update({ revision: 4, mode: "radio" });
has("Testar pulso");
click("settings");
click("change");
update({ ready: false, direct: true, adapter: true });
has("Configurar");
click("use-native");
update({ browse: "native", btPermission: true });
click("select0");
has("Autorizar no Android");
click("associate");
assert.equal(calls.at(-1)[0], "associate");
update({
  browse: "native",
  devices: [{ ...one[0], allowed: true }],
  btPermission: true,
});
has("Continuar");
for (const [language, title, bt, guide] of [
  ["en", "Auto reconnect", "Requires Bluetooth", "Create the automation"],
  [
    "es",
    "Reconexión automática",
    "Requiere Bluetooth",
    "Crea la automatización",
  ],
  ["pt", "Reconexão automática", "Requer Bluetooth", "Crie a automação"],
]) {
  click("modes");
  update({ language, ready: true, adapter: true });
  assert.ok(root.innerHTML.includes(title) && root.innerHTML.includes(bt));
  click("use-fyt");
  click("guide");
  assert.ok(root.innerHTML.includes(guide));
  click("wifi");
  click("review");
  assert.ok(!root.innerHTML.includes("undefined"));
}
console.log("UI OK • PT EN ES");
