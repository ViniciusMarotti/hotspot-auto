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
  fs.readFileSync(path.join(__dirname, "../app/src/main/assets/ui.js"), "utf8"),
  world,
);
const click = (k) =>
  root.onclick({ target: { closest: () => ({ dataset: { do: k } }) } });
const update = (o) => world.receive({ ...state, ...o });
const state = {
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
click("phone");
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
  index: 1,
  phone: "Segundo",
  id: "B002",
  ssid: state.ssid,
});
Object.assign(state, {
  saved: state.ssid,
  phone: "Segundo",
  active: true,
  updated: Date.now(),
  status: "Wi-Fi conectado • internet respondeu",
  pulse: "Bluetooth em espera",
});
update();
has("Internet conectada");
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
console.log("UI OK");
