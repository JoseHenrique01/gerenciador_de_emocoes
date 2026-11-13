// Lógica da tela: lê os campos, chama a API (api.js) e desenha o resultado.

const $ = (id) => document.getElementById(id);
const modal = $("modal-registro");
const campos = {
    emocao: $("campo-emocao"),
    intensidade: $("campo-intensidade"),
    gatilho: $("campo-gatilho"),
    nota: $("campo-nota"),
};
let editandoId = null; // id do registro em edição; null ao criar

// ---------- Inicialização ----------

$("form-registro").onsubmit = salvar;
$("botao-cancelar").onclick = limparFormulario;
$("filtro-emocao").onchange = $("filtro-periodo").onchange = atualizarTela;
$("modal-fechar").onclick = () => modal.close();
modal.onclick = (evento) => evento.target === modal && modal.close(); // clique no fundo fecha
window.onresize = atualizarBotoesVerMais;

api.listarEmocoes()
    .then((emocoes) => {
        for (const { codigo, nome } of emocoes) {
            for (const select of [campos.emocao, $("filtro-emocao")]) {
                select.append(criarOpcao(codigo, nome));
            }
        }
    })
    .then(atualizarTela)
    .catch((erro) => mostrarAviso(erro.message));

// ---------- Tela ----------

async function atualizarTela() {
    const filtros = { emocao: $("filtro-emocao").value, dias: $("filtro-periodo").value };
    try {
        const [registros, resumo] = await Promise.all([
            api.listarRegistros(filtros),
            api.buscarResumo({ dias: filtros.dias }),
        ]);
        $("lista-registros").replaceChildren(...registros.map(criarItem));
        $("lista-vazia").hidden = registros.length > 0;
        atualizarBotoesVerMais();

        $("resumo-total").textContent = resumo.totalRegistros;
        $("resumo-emocao").textContent = resumo.emocaoMaisFrequente ?? "-";
        $("resumo-media").textContent =
            resumo.totalRegistros ? resumo.intensidadeMedia.toFixed(1) : "-";
        mostrarAviso("");
    } catch (erro) {
        mostrarAviso(erro.message);
    }
}

function criarItem(registro) {
    const cabecalho = criarElemento("div", "", "registro-cabecalho");
    cabecalho.append(
        criarElemento("strong", registro.emocaoNome),
        criarElemento("span", `Intensidade ${registro.intensidade}/5`, "etiqueta"),
        criarElemento("time", formatarData(registro.dataHora), "registro-data")
    );

    // Cada texto mostra no máximo 2 linhas; o resto abre pelo botão "Ver mais"
    const textos = criarElemento("div", "", "registro-textos");
    if (registro.gatilho) {
        textos.append(criarElemento("p", `Gatilho: ${registro.gatilho}`, "texto-limitado"));
    }
    if (registro.nota) {
        textos.append(criarElemento("p", registro.nota, "texto-limitado registro-nota"));
    }

    const verMais = criarBotao("Ver mais", () => abrirDetalhes(registro), "botao-ver-mais");
    verMais.hidden = true; // só aparece se algum texto for cortado (atualizarBotoesVerMais)

    const acoes = criarElemento("div", "", "acoes");
    acoes.append(
        verMais,
        criarBotao("Editar", () => editar(registro)),
        criarBotao("Excluir", () => excluir(registro), "botao-perigo")
    );

    const item = criarElemento("li", "", "registro");
    item.append(cabecalho, textos, acoes);
    return item;
}

// Roda depois de desenhar a lista e quando a largura da tela muda
function atualizarBotoesVerMais() {
    for (const item of $("lista-registros").children) {
        const cortado = [...item.querySelectorAll(".texto-limitado")]
            .some((texto) => texto.scrollHeight > texto.clientHeight);
        item.querySelector(".botao-ver-mais").hidden = !cortado;
    }
}

function abrirDetalhes(registro) {
    $("modal-titulo").textContent = registro.emocaoNome;
    $("modal-meta").textContent =
        `Intensidade ${registro.intensidade}/5 · ${formatarData(registro.dataHora)}`;
    for (const [campo, texto] of [["gatilho", registro.gatilho], ["nota", registro.nota]]) {
        $(`modal-bloco-${campo}`).hidden = !texto;
        $(`modal-${campo}`).textContent = texto ?? "";
    }
    modal.showModal();
}

// ---------- Criar, editar e excluir ----------

async function salvar(evento) {
    evento.preventDefault();
    $("erro-form").hidden = true;

    const dados = {
        emocao: campos.emocao.value,
        intensidade: Number(campos.intensidade.value),
        gatilho: campos.gatilho.value,
        nota: campos.nota.value,
    };
    try {
        await (editandoId === null
            ? api.criarRegistro(dados)
            : api.atualizarRegistro(editandoId, dados));
        limparFormulario();
        await atualizarTela();
    } catch (erro) {
        const detalhes = Object.values(erro.campos ?? {});
        $("erro-form").textContent = detalhes.length ? detalhes.join(" · ") : erro.message;
        $("erro-form").hidden = false;
    }
}

function editar(registro) {
    editandoId = registro.id;
    campos.emocao.value = registro.emocao;
    campos.intensidade.value = registro.intensidade;
    campos.gatilho.value = registro.gatilho ?? "";
    campos.nota.value = registro.nota ?? "";
    definirModoEdicao(true);
    $("form-registro").scrollIntoView({ behavior: "smooth" });
}

function limparFormulario() {
    editandoId = null;
    $("form-registro").reset();
    $("erro-form").hidden = true;
    definirModoEdicao(false);
}

function definirModoEdicao(ativo) {
    $("titulo-form").textContent = ativo ? "Editar registro" : "Novo registro";
    $("botao-salvar").textContent = ativo ? "Salvar alterações" : "Salvar registro";
    $("botao-cancelar").hidden = !ativo;
}

async function excluir(registro) {
    if (!confirm(`Excluir o registro de ${registro.emocaoNome}?`)) {
        return;
    }
    try {
        await api.excluirRegistro(registro.id);
        if (editandoId === registro.id) {
            limparFormulario();
        }
        await atualizarTela();
    } catch (erro) {
        mostrarAviso(erro.message);
    }
}

// ---------- Utilidades ----------

function mostrarAviso(mensagem) {
    $("aviso").textContent = mensagem;
    $("aviso").hidden = !mensagem;
}

function criarElemento(tag, texto, classe = "") {
    const elemento = document.createElement(tag);
    elemento.textContent = texto; // textContent evita injeção de HTML
    elemento.className = classe;
    return elemento;
}

function criarBotao(texto, aoClicar, classe = "") {
    const botao = criarElemento("button", texto, `botao ${classe}`.trim());
    botao.type = "button";
    botao.onclick = aoClicar;
    return botao;
}

function criarOpcao(valor, texto) {
    const opcao = criarElemento("option", texto);
    opcao.value = valor;
    return opcao;
}

function formatarData(dataIso) {
    return new Date(dataIso).toLocaleString("pt-BR", {
        day: "2-digit", month: "2-digit", year: "numeric", hour: "2-digit", minute: "2-digit",
    });
}
