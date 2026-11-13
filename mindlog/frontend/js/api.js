// Camada de acesso à API. Só aqui existem chamadas fetch e a URL do backend.
const API_URL = "http://localhost:8080/api";

const api = {
    listarEmocoes() {
        return requisitar("/emocoes");
    },

    listarRegistros({ emocao, dias } = {}) {
        return requisitar("/registros" + montarQuery({ emocao, dias }));
    },

    buscarResumo({ dias } = {}) {
        return requisitar("/registros/resumo" + montarQuery({ dias }));
    },

    criarRegistro(dados) {
        return requisitar("/registros", { method: "POST", body: dados });
    },

    atualizarRegistro(id, dados) {
        return requisitar(`/registros/${id}`, { method: "PUT", body: dados });
    },

    excluirRegistro(id) {
        return requisitar(`/registros/${id}`, { method: "DELETE" });
    },
};

function montarQuery(parametros) {
    const query = new URLSearchParams();
    for (const [chave, valor] of Object.entries(parametros)) {
        if (valor) {
            query.append(chave, valor);
        }
    }
    const texto = query.toString();
    return texto ? `?${texto}` : "";
}

async function requisitar(caminho, { method = "GET", body } = {}) {
    const opcoes = { method, headers: {} };
    if (body !== undefined) {
        opcoes.headers["Content-Type"] = "application/json";
        opcoes.body = JSON.stringify(body);
    }

    let resposta;
    try {
        resposta = await fetch(API_URL + caminho, opcoes);
    } catch (erro) {
        throw new ErroApi("Não foi possível conectar ao servidor. O backend está rodando?");
    }

    if (resposta.status === 204) {
        return null;
    }

    const conteudo = await resposta.json().catch(() => null);
    if (!resposta.ok) {
        throw new ErroApi(conteudo?.mensagem ?? "Erro inesperado.", conteudo?.campos ?? {});
    }
    return conteudo;
}

class ErroApi extends Error {
    constructor(mensagem, campos = {}) {
        super(mensagem);
        this.campos = campos;
    }
}
