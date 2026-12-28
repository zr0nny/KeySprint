// ==========================================
// JANELA DE AJUDA
// ==========================================

const janelaAjuda = document.getElementById("janela-ajuda");
const botaoAbrirAjuda = document.getElementById("abrir-ajuda");
const botaoFecharAjuda = document.getElementById("fechar-ajuda");

// Abrir janela
botaoAbrirAjuda.addEventListener("click", () => {
    janelaAjuda.showModal();
});

// Fechar janela
botaoFecharAjuda.addEventListener("click", () => {
    janelaAjuda.close();
});

// Fechar clicando fora da janela
janelaAjuda.addEventListener("click", (evento) => {
    if (evento.target === janelaAjuda) {
        janelaAjuda.close();
    }
});


// ==========================================
// SELEÇÃO DE DIFICULDADE
// ==========================================

const botoesDificuldade = document.querySelectorAll(".botao-dificuldade");

let dificuldadeSelecionada = "FACIL";

botoesDificuldade.forEach(botao => {

    botao.addEventListener("click", () => {

        // Remove a seleção de todos os botões
        botoesDificuldade.forEach(botao => {
            botao.classList.remove("selecionado");
            botao.setAttribute("aria-pressed", "false");
        });

        // Seleciona o botão clicado
        botao.classList.add("selecionado");
        botao.setAttribute("aria-pressed", "true");

        // Guarda a dificuldade escolhida
        dificuldadeSelecionada = botao.dataset.dificuldade;

        console.log("Dificuldade selecionada:", dificuldadeSelecionada);
    });

});


// ==========================================
// REFERÊNCIAS DOS ELEMENTOS HTML
// ==========================================

// Janela e início
const botaoIniciar = document.getElementById("iniciar-treinamento");
const janelaTreinamento = document.getElementById("janela-treinamento");

// Informações do treinamento
const dificuldadeAtual = document.getElementById("dificuldade-atual");
const desafioAtual = document.getElementById("desafio-atual");
const campoResposta = document.getElementById("resposta-usuario");
const botaoEnviar = document.getElementById("enviar-resposta");
const botaoEncerrar = document.getElementById("encerrar-treinamento");

// Telas
const telaTreinamento = document.getElementById("tela-treinamento");
const telaResultados = document.getElementById("tela-resultados");

// Elementos dos resultados
const mensagemFinal = document.getElementById("mensagem-final");
const metricasResultados = document.querySelector(".metricas-resultados");
const mensagemDesempenho = document.getElementById("mensagem-desempenho");

// Progresso
const indicadoresDesafios = document.getElementById("indicadores-desafios");
const contadorProgresso = document.getElementById("contador-progresso");
const quantidadeDesafios = 10;

// Placar
const totalAcertos = document.getElementById("total-acertos");
const totalErros = document.getElementById("total-erros");
const precisao = document.getElementById("precisao");
const tempoTotal = document.getElementById("tempo-total");

// Resultados
const botaoFecharResultados = document.getElementById("fechar-resultados");
const botaoVoltarInicio = document.getElementById("voltar-inicio");


// ==========================================
// IDENTIFICAÇÃO E CONTROLE DA RODADA
// ==========================================

let rodadaIDAtual = null;

// Controle do cronômetro
let intervaloCronometro = null;
let segundosDecorridos = 0;

// Evitar operações simultâneas
let enviandoResposta = false;
let encerrandoTreinamento = false;


// ==========================================
// CONTROLE DAS ESTATÍSTICAS DA RODADA
// ==========================================

let acertosAtuais = 0;
let errosAtuais = 0;

function atualizarPlacar(correta) {

    // Atualizar quantidade de acertos ou erros
    if (correta) {
        acertosAtuais++;
    } else {
        errosAtuais++;
    }

    // Calcular precisão
    const totalRespostas = acertosAtuais + errosAtuais;

    const percentualPrecisao =
        (acertosAtuais / totalRespostas) * 100;

    // Atualizar informações na tela
    totalAcertos.textContent = String(acertosAtuais).padStart(2, "0");
    totalErros.textContent = String(errosAtuais).padStart(2, "0");

    precisao.textContent = `${percentualPrecisao.toFixed(0)}%`;
}


// ==========================================
// ANIMAÇÕES DE FEEDBACK
// ==========================================

function animarFeedback(correta) {

    // Identificar o contador correspondente
    const contador = correta ? totalAcertos : totalErros;

    // Criar elemento de feedback
    const feedback = document.createElement("span");

    feedback.classList.add("feedback-ponto");
    feedback.classList.add(
        correta ? "feedback-correto" : "feedback-incorreto"
    );

    feedback.textContent = "+1";

    // Adicionar próximo ao desafio
    document.querySelector(".area-desafio").appendChild(feedback);

    // Remover após a animação
    feedback.addEventListener("animationend", () => {
        feedback.remove();
    });

    // Destacar o número atualizado
    contador.classList.remove("destaque-acerto", "destaque-erro");

    void contador.offsetWidth;

    contador.classList.add(
        correta ? "destaque-acerto" : "destaque-erro"
    );

    // Se errar, tremer a palavra
    if (!correta) {

        desafioAtual.classList.remove("tremer");

        void desafioAtual.offsetWidth;

        desafioAtual.classList.add("tremer");

    } else {

        // Se acertar, destacar a palavra atual
        desafioAtual.classList.remove("linha-acerto");

        void desafioAtual.offsetWidth;

        // Remover a classe somente quando a animação da linha terminar
        desafioAtual.addEventListener("animationend", (evento) => {

            if (evento.pseudoElement === "::after") {
                desafioAtual.classList.remove("linha-acerto");
            }

        }, { once: true });

        desafioAtual.classList.add("linha-acerto");
    }

}


// ==========================================
// EXIBIR RESULTADO DA RODADA
// ==========================================

function exibirResultado(resultado, concluida) {

    // Esconder tela de treinamento
    telaTreinamento.hidden = true;

    // Exibir tela de resultados
    telaResultados.hidden = false;

    // Alterar aparência da janela
    janelaTreinamento.classList.add("janela-resultados");

    // Mensagem principal
    mensagemFinal.textContent = concluida
        ? "Desafio concluído!"
        : "Desafio incompleto!";

    // Aplicar cor correspondente
    mensagemFinal.classList.remove(
        "resultado-concluido",
        "resultado-incompleto"
    );

    mensagemFinal.classList.add(
        concluida
            ? "resultado-concluido"
            : "resultado-incompleto"
    );

    // Criar métricas
    metricasResultados.innerHTML = `
        <div class="metrica-resultado">
            <span>Desafios concluídos</span>
            <strong>${resultado.desafiosConcluidos}</strong>
        </div>

        <div class="metrica-resultado">
            <span>Acertos</span>
            <strong>${resultado.acertos}</strong>
        </div>

        <div class="metrica-resultado">
            <span>Erros</span>
            <strong>${resultado.erros}</strong>
        </div>

        <div class="metrica-resultado">
            <span>Precisão</span>
            <strong>${resultado.precisao}%</strong>
        </div>

        <div class="metrica-resultado">
            <span>Tempo total</span>
            <strong>${formatarTempo(resultado.tempoTotalSegundos)}</strong>
        </div>

        <div class="metrica-resultado">
            <span>Palavras por minuto</span>
            <strong>${resultado.palavrasPorMinuto.toFixed(0)}</strong>
        </div>
    `;

    // Mensagem de desempenho do backend
    mensagemDesempenho.textContent = concluida
        ? resultado.mensagem
        : "";
}


// ==========================================
// FORMATAR TEMPO
// ==========================================

function formatarTempo(segundos) {

    const minutos = Math.floor(segundos / 60);
    const segundosRestantes = segundos % 60;

    return `${String(minutos).padStart(2, "0")}:${String(segundosRestantes).padStart(2, "0")}`;
}


// ==========================================
// CONTROLE DO CRONÔMETRO
// ==========================================

function iniciarCronometro() {

    // Evitar intervalos duplicados
    pararCronometro();

    // Reiniciar o tempo
    segundosDecorridos = 0;

    tempoTotal.textContent = formatarTempo(segundosDecorridos);

    // Atualizar a cada segundo
    intervaloCronometro = setInterval(() => {

        segundosDecorridos++;

        tempoTotal.textContent = formatarTempo(segundosDecorridos);

    }, 1000);

}


function pararCronometro() {

    if (intervaloCronometro !== null) {

        clearInterval(intervaloCronometro);

        intervaloCronometro = null;
    }

}


// ==========================================
// CRIAR INDICADORES DE PROGRESSO
// ==========================================

function criarIndicadoresDesafios() {

    // Limpar os indicadores anteriores
    indicadoresDesafios.innerHTML = "";

    // Criar um indicador para cada desafio
    for (let i = 0; i < quantidadeDesafios; i++) {

        const indicador = document.createElement("div");

        indicador.classList.add("indicador-desafio");

        // Destacar o primeiro desafio como atual
        if (i === 0) {
            indicador.classList.add("atual");
        }

        indicadoresDesafios.appendChild(indicador);
    }

    // Atualizar o contador
    contadorProgresso.textContent = `01/${quantidadeDesafios}`;
}


// ==========================================
// ENVIAR RESPOSTA
// ==========================================

async function enviarResposta() {

    const respostaUsuario = campoResposta.value.trim();

    // Impedir envio de resposta vazia
    if (!respostaUsuario) {
        return;
    }

    // Impedir envios simultâneos
    if (enviandoResposta || encerrandoTreinamento) {
        return;
    }

    enviandoResposta = true;

    try {

        // Identificar qual desafio está sendo respondido
        const indiceRespondido =
            Number(contadorProgresso.textContent.split("/")[0]) - 1;

        const resposta = await fetch(
            `/api/palavras/rodada/${rodadaIDAtual}/resposta`,
            {
                method: "POST",
                headers: {
                    "Content-Type": "application/json"
                },
                body: JSON.stringify({
                    resposta: respostaUsuario
                })
            }
        );

        if (!resposta.ok) {
            throw new Error("Não foi possível validar a resposta.");
        }

        const dados = await resposta.json();

        // Atualizar placar
        atualizarPlacar(dados.correta);

        // Animar feedback da resposta
        animarFeedback(dados.correta);

        // Limpar campo de resposta
        campoResposta.value = "";

        // Aguardar o feedback visual
        await new Promise(resolve => setTimeout(resolve, 700));

        // Atualizar indicadores visuais
        const indicadores = indicadoresDesafios.children;

        // Remover destaque do desafio anterior
        for (let i = 0; i < indicadores.length; i++) {
            indicadores[i].classList.remove("atual");
        }

        // Pintar o desafio respondido conforme o resultado
        indicadores[indiceRespondido].classList.add(
            dados.correta ? "acerto" : "erro"
        );

        // Atualizar desafio somente se a rodada não terminou
        if (!dados.rodadaFinalizada) {

            // Atualizar desafio atual
            desafioAtual.textContent = dados.proximoDesafio;

            // Atualizar contador de progresso
            contadorProgresso.textContent =
                `${String(dados.numeroDesafio).padStart(2, "0")}/${quantidadeDesafios}`;

            // Destacar o próximo desafio
            indicadores[dados.numeroDesafio - 1].classList.add("atual");

        } else {

            // Finalizar cronômetro
            pararCronometro();

            // Buscar resultado da rodada
            const respostaResultado = await fetch(
                `/api/palavras/rodada/${rodadaIDAtual}/resultado`
            );

            if (!respostaResultado.ok) {
                throw new Error("Não foi possível buscar o resultado da rodada.");
            }

            const resultado = await respostaResultado.json();

            // Exibir resultado final
            exibirResultado(resultado, true);
        }

        console.log("Resultado da validação:", dados);

    } catch (erro) {

        console.error("Erro ao enviar resposta:", erro);

    } finally {

        // Liberar novos envios
        enviandoResposta = false;
    }

}


// ==========================================
// EVENTOS DE ENVIO
// ==========================================

// Enviar pelo botão
botaoEnviar.addEventListener("click", () => {
    enviarResposta();
});

// Enviar pelo Enter
campoResposta.addEventListener("keydown", (evento) => {

    if (evento.key === "Enter") {
        evento.preventDefault();
        enviarResposta();
    }

});


// ==========================================
// FECHAR TELA DE RESULTADOS
// ==========================================

// Fechar resultados pelo X
botaoFecharResultados.addEventListener("click", () => {
    janelaTreinamento.close();
});

// Voltar à página inicial pelo botão OK
botaoVoltarInicio.addEventListener("click", () => {
    janelaTreinamento.close();
});


// ==========================================
// INICIAR TREINAMENTO
// ==========================================

botaoIniciar.addEventListener("click", async () => {

    try {

        const resposta = await fetch(
            `/api/palavras/rodada?dificuldade=${dificuldadeSelecionada}`
        );

        if (!resposta.ok) {
            throw new Error("Não foi possível iniciar o treinamento.");
        }

        const dados = await resposta.json();

        // Identificar a rodada atual
        rodadaIDAtual = dados.rodadaID;

        console.log("ID da rodada:", rodadaIDAtual);

        // Atualizar as informações da rodada
        dificuldadeAtual.textContent = `Nível: ${dados.dificuldade}`;
        desafioAtual.textContent = dados.desafioAtual;

        // Preparar as telas para uma nova rodada
        telaTreinamento.hidden = false;
        telaResultados.hidden = true;

        // Restaurar aparência original da janela
        janelaTreinamento.classList.remove("janela-resultados");

        // Limpar os resultados anteriores
        mensagemFinal.textContent = "";
        mensagemFinal.classList.remove(
            "resultado-concluido",
            "resultado-incompleto"
        );

        metricasResultados.innerHTML = "";
        mensagemDesempenho.textContent = "";

        // Limpar o campo de resposta
        campoResposta.value = "";

        // Reiniciar estatísticas
        acertosAtuais = 0;
        errosAtuais = 0;

        // Reiniciar controle de operações
        enviandoResposta = false;
        encerrandoTreinamento = false;

        // Reiniciar placar visual
        totalAcertos.textContent = "00";
        totalErros.textContent = "00";
        precisao.textContent = "0%";

        // Criar os indicadores de progresso
        criarIndicadoresDesafios();

        // Abrir a janela de treinamento
        janelaTreinamento.showModal();

        // Iniciar cronômetro
        iniciarCronometro();

        // Preparar o campo para digitação
        campoResposta.focus();

    } catch (erro) {

        console.error("Erro ao iniciar treinamento:", erro);

    }

});


// ==========================================
// ENCERRAR TREINAMENTO
// ==========================================

botaoEncerrar.addEventListener("click", async () => {

    // Impedir encerramento durante outra operação
    if (enviandoResposta || encerrandoTreinamento) {
        return;
    }

    encerrandoTreinamento = true;

    try {

        // Encerrar rodada no backend
        const resposta = await fetch(
            `/api/palavras/rodada/${rodadaIDAtual}/encerrar`,
            {
                method: "POST"
            }
        );

        if (!resposta.ok) {
            throw new Error("Não foi possível encerrar o treinamento.");
        }

        // Parar cronômetro
        pararCronometro();

        // Buscar resultado da rodada
        const respostaResultado = await fetch(
            `/api/palavras/rodada/${rodadaIDAtual}/resultado`
        );

        if (!respostaResultado.ok) {
            throw new Error("Não foi possível buscar o resultado da rodada.");
        }

        const resultado = await respostaResultado.json();

        // Exibir resultado incompleto
        exibirResultado(resultado, false);

    } catch (erro) {

        console.error("Erro ao encerrar treinamento:", erro);

    } finally {

        encerrandoTreinamento = false;
    }

});