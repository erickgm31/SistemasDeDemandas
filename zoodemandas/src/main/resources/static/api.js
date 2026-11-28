// Funções compartilhadas por todas as páginas.
const API_BASE = "";

// Para incluir ou renomear um cargo, edite somente esta lista.
const CARGOS = ["Gerente", "Médico Veterinário", "Desenvolvedor", "Zootecnista",
  "Tratador de animais", "Auxiliar de manutenção", "Auxiliar de limpeza", "Biólogo"];

// Os nomes (chaves) devem ser iguais aos do enum StatusDemanda.
const STATUS = { PENDENTE: "Pendente", EM_ANDAMENTO: "Em andamento",
  CONCLUIDA: "Concluída", CANCELADA: "Cancelada" };

function criar(tag, classe, texto) {
  const e = document.createElement(tag);
  if (classe) e.className = classe;
  if (texto !== undefined) e.textContent = texto;
  return e;
}

function mostrar(el, texto, tipo) {
  el.textContent = texto;
  el.className = tipo || "";
}

function preencherCargos(select, rotulo) {
  select.append(new Option(rotulo, "", true, true));
  select.options[0].disabled = true;
  CARGOS.forEach(c => select.append(new Option(c, c)));
}

// Busca o token CSRF no back-end.
async function obterTokenCsrf() {
  const resposta = await fetch("/usuario/csrf", { credentials: "same-origin" });
  if (!resposta.ok) throw new Error("Não foi possível obter o token de segurança.");
  return await resposta.json();
}

// Lê a mensagem de erro, seja texto simples ou JSON ({"erro": "..."}).
function textoDoErro(texto, status) {
  try {
    const j = JSON.parse(texto);
    return j.erro || j.mensagem || j.message || "A API respondeu com status " + status;
  } catch (e) {
    return texto || "A API respondeu com status " + status;
  }
}

// Envia POST ou PATCH usando a sessão e o token CSRF.
async function enviar(metodo, caminho, dados) {
  const csrf = await obterTokenCsrf();
  const headers = {};
  headers[csrf.headerName] = csrf.token;
  if (dados !== undefined) headers["Content-Type"] = "application/json";

  let resposta;
  try {
    resposta = await fetch(API_BASE + caminho, {
      method: metodo,
      credentials: "same-origin",
      headers: headers,
      body: dados === undefined ? undefined : JSON.stringify(dados)
    });
  } catch (erro) {
    throw new Error("Não foi possível conectar à API. Verifique se ela está rodando.");
  }

  const texto = await resposta.text();

  if (!resposta.ok) {
    if (resposta.status === 401 && caminho !== "/usuario/login") {
      window.location.replace("/login.html");
      throw new Error("Sua sessão expirou. Faça login novamente.");
    }
    throw new Error(textoDoErro(texto, resposta.status));
  }
  return texto;
}

function postJson(caminho, dados) {
  return enviar("POST", caminho, dados);
}

async function getJson(caminho) {
  let resposta;
  try {
    resposta = await fetch(API_BASE + caminho, {
      credentials: "same-origin",
      headers: { Accept: "application/json" }
    });
  } catch (erro) {
    throw new Error("Não foi possível conectar à API. Verifique se ela está rodando.");
  }
  if (resposta.status === 401) {
    window.location.replace("/login.html");
    throw new Error("Sua sessão expirou. Faça login novamente.");
  }
  if (!resposta.ok) throw new Error(textoDoErro(await resposta.text(), resposta.status));
  return await resposta.json();
}

// Páginas internas: mostra "Nome | Cargo" e o botão Sair. Retorna os dados do usuário.
async function iniciarPagina() {
  const eu = await getJson("/usuario/me");
  const topo = criar("header", "topo");
  topo.innerHTML =
    '<div class="quem"><svg viewBox="0 0 24 24" fill="currentColor" aria-hidden="true"><path d="M12 12a4 4 0 1 0 0-8 4 4 0 0 0 0 8Zm0 2c-4 0-8 2-8 5v1h16v-1c0-3-4-5-8-5Z"/></svg><span></span></div>' +
    '<button type="button" class="sair">Sair <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true"><path d="M10 4H5v16h5M14 8l4 4-4 4M18 12H9"/></svg></button>';
  topo.querySelector(".quem span").textContent = eu.nome + " | " + eu.cargo;
  topo.querySelector(".sair").onclick = async () => {
    try { await postJson("/usuario/logout", {}); }
    finally { window.location.replace("/login.html"); }
  };
  document.body.prepend(topo);
  return eu;
}

// Lista as demandas. modo: "recebidas" (Minhas Demandas) ou "enviadas" (Demandas Informadas).
async function listarDemandas(modo) {
  const lista = document.getElementById("lista");
  try {
    const eu = await iniciarPagina();
    const itens = await getJson("/demandas/" + modo + "?idUsuario=" + encodeURIComponent(eu.idUsuario));
    lista.textContent = "";
    if (!itens.length) {
      lista.append(criar("p", "vazio", modo === "recebidas"
        ? "Nenhuma demanda recebida até agora."
        : "Você ainda não informou nenhuma demanda."));
      return;
    }
    itens.forEach(d => lista.append(cartaoDemanda(d, modo, eu)));
  } catch (erro) {
    lista.textContent = "";
    lista.append(criar("p", "erro", erro.message));
  }
}

function cartaoDemanda(d, modo, eu) {
  const art = criar("article", "item");
  const linha = criar("div", "linha-item");
  const selo = criar("span", "selo " + d.status, STATUS[d.status] || d.status);
  linha.append(criar("h2", "", d.titulo), selo, criar("span", "quem-item", modo === "recebidas"
    ? "Solicitante: " + (d.solicitante || "—")
    : "Profissional: " + (d.recebedor || "—")));
  art.append(linha, criar("p", "desc", d.descricao || "Sem descrição."));
  if (modo === "recebidas") art.append(...editorDeStatus(d, eu, selo));
  return art;
}

// Botão "Editar status" + seletor. Só o recebedor consegue alterar (regra do back-end).
function editorDeStatus(d, eu, selo) {
  const abrir = criar("button", "btn mini", "Editar status");
  abrir.type = "button";
  const edicao = criar("div", "edicao");
  edicao.hidden = true;
  const sel = document.createElement("select");
  sel.setAttribute("aria-label", "Novo status");
  Object.entries(STATUS).forEach(([v, t]) => sel.append(new Option(t, v, false, v === d.status)));
  const salvar = criar("button", "btn mini", "Salvar");
  salvar.type = "button";
  const aviso = criar("span", "aviso");
  edicao.append(sel, salvar, aviso);

  abrir.onclick = () => { edicao.hidden = !edicao.hidden; };
  salvar.onclick = async () => {
    salvar.disabled = true;
    aviso.textContent = "";
    try {
      const resp = JSON.parse(await enviar("PATCH",
        "/demandas/" + encodeURIComponent(d.idDemanda) + "/status?status=" + sel.value +
        "&idUsuario=" + encodeURIComponent(eu.idUsuario)));
      selo.className = "selo " + resp.status;
      selo.textContent = STATUS[resp.status] || resp.status;
      edicao.hidden = true;
    } catch (erro) {
      aviso.textContent = erro.message;
    } finally {
      salvar.disabled = false;
    }
  };
  return [abrir, edicao];
}
