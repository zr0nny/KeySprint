package com.typetrainer.service;

import com.typetrainer.dto.ResultadoRodadaDTO;
import com.typetrainer.dto.RodadaResponseDTO;
import com.typetrainer.dto.ValidacaoResponseDTO;
import com.typetrainer.enums.Dificuldade;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.time.*;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.*;

import static org.junit.jupiter.api.Assertions.*;

class PalavraServiceTest {
    private final PalavraService palavraService = new PalavraService();

    private static class MutableClock extends Clock {

        private Instant instante;

        public MutableClock(Instant instante) {
            this.instante = instante;
        }

        public void avancar(Duration duracao) {
            instante = instante.plus(duracao);
        }

        @Override
        public ZoneId getZone() {
            return ZoneOffset.UTC;
        }

        @Override
        public Clock withZone(ZoneId zone) {
            return this;
        }

        @Override
        public Instant instant() {
            return instante;
        }
    }

    @Test
    void deveCriarRodadaComDezDesafios() {
        RodadaResponseDTO rodada = palavraService.gerarRodada(Dificuldade.FACIL);

        assertNotNull(rodada.rodadaID());
        assertEquals(Dificuldade.FACIL, rodada.dificuldade());
        assertNotNull(rodada.desafioAtual());
        assertEquals(1, rodada.numeroDesafio());
    }

    @Test
    void deveBuscarRodadaPeloUUID() {
        RodadaResponseDTO rodadaCriada = palavraService.gerarRodada(Dificuldade.FACIL);

        RodadaResponseDTO rodadaEncontrada = palavraService.buscarRodada(rodadaCriada.rodadaID());

        assertNotNull(rodadaEncontrada);
        assertEquals(rodadaCriada.rodadaID(), rodadaEncontrada.rodadaID());
        assertEquals(Dificuldade.FACIL, rodadaEncontrada.dificuldade());
        assertEquals(1, rodadaEncontrada.numeroDesafio());
    }

    @Test
    void deveLancarErro404QuandoRodadaNaoExistir() {
        UUID idInexistente = UUID.randomUUID();

        ResponseStatusException excecao = assertThrows(ResponseStatusException.class,
                () -> palavraService.buscarRodada(idInexistente));

        assertEquals(404, excecao.getStatusCode().value());
    }

    @Test
    void deveRegistrarAcertoEAvancarDesafio() {
        RodadaResponseDTO rodada = palavraService.gerarRodada(Dificuldade.FACIL);

        String desafioAtual = rodada.desafioAtual();

        ValidacaoResponseDTO resultado = palavraService.validarResposta(rodada.rodadaID(), desafioAtual);

        assertTrue(resultado.correta());
        assertEquals(2, resultado.numeroDesafio());
        assertNotNull(resultado.proximoDesafio());
        assertFalse(resultado.rodadaFinalizada());
    }

    @Test
    void deveRegistrarErroEAvancarDesafio() {
        RodadaResponseDTO rodada = palavraService.gerarRodada(Dificuldade.FACIL);

        ValidacaoResponseDTO resultado = palavraService.validarResposta(
                rodada.rodadaID(), "RESPOSTA_INCORRETA");

        assertFalse(resultado.correta());
        assertEquals(2, resultado.numeroDesafio());
        assertNotNull(resultado.proximoDesafio());
        assertFalse(resultado.rodadaFinalizada());
    }

    @Test
    void naoDeveAceitarRespostaVazia() {
        RodadaResponseDTO rodada = palavraService.gerarRodada(Dificuldade.FACIL);

        assertThrows(ResponseStatusException.class,
                () -> palavraService.validarResposta(rodada.rodadaID(), ""));
    }

    @Test
    void deveRetornar400ParaRespostaVazia() {
        RodadaResponseDTO rodada = palavraService.gerarRodada(Dificuldade.FACIL);

        ResponseStatusException excecao = assertThrows(ResponseStatusException.class,
                () -> palavraService.validarResposta(rodada.rodadaID(), "   "));

        assertEquals(400, excecao.getStatusCode().value());
    }

    @Test
    void naoDeveAceitarRespostaAposFinalizarRodada() {
        RodadaResponseDTO rodada = palavraService.gerarRodada(Dificuldade.FACIL);

        for (int i = 0; i < 10; i++) {
            palavraService.validarResposta(rodada.rodadaID(), "RESPOSTA");
        }

        ResponseStatusException excecao = assertThrows(ResponseStatusException.class,
                () -> palavraService.validarResposta(rodada.rodadaID(), "JAVA"));

        assertEquals(409, excecao.getStatusCode().value());
    }

    @Test
    void naoDeveCalcularResultadoAntesDeFinalizarRodada() {
        RodadaResponseDTO rodada = palavraService.gerarRodada(Dificuldade.FACIL);

        ResponseStatusException excecao = assertThrows(ResponseStatusException.class,
                () -> palavraService.calcularResultado(rodada.rodadaID()));

        assertEquals(409, excecao.getStatusCode().value());
    }

    @Test
    void deveFinalizarRodadaAposDezDesafios() {
        RodadaResponseDTO rodada = palavraService.gerarRodada(Dificuldade.FACIL);

        ValidacaoResponseDTO resultado = null;

        for (int i = 0; i < 10; i++) {
            RodadaResponseDTO rodadaAtual = palavraService.buscarRodada(rodada.rodadaID());

            resultado = palavraService.validarResposta(rodada.rodadaID(), rodadaAtual.desafioAtual());
        }

        assertNotNull(resultado);
        assertTrue(resultado.rodadaFinalizada());
        assertNull(resultado.proximoDesafio());
        assertEquals(10, resultado.numeroDesafio());
    }

    @Test
    void deveCalcularPrecisaoDe100PorCento() {
        RodadaResponseDTO rodada = palavraService.gerarRodada(Dificuldade.FACIL);

        for (int i = 0; i < 10; i++) {
            RodadaResponseDTO rodadaAtual = palavraService.buscarRodada(rodada.rodadaID());

            palavraService.validarResposta(rodada.rodadaID(), rodadaAtual.desafioAtual());
        }

        ResultadoRodadaDTO resultado = palavraService.calcularResultado(rodada.rodadaID());

        assertEquals(10, resultado.desafiosConcluidos());
        assertEquals(10, resultado.acertos());
        assertEquals(0, resultado.erros());
        assertEquals(100.0, resultado.precisao());
    }

    @Test
    void deveCalcularPrecisaoDe80PorCento() {
        RodadaResponseDTO rodada = palavraService.gerarRodada(Dificuldade.FACIL);

        for (int i = 0; i < 10; i++) {
            RodadaResponseDTO rodadaAtual = palavraService.buscarRodada(rodada.rodadaID());

            String resposta = i < 8
                    ? rodadaAtual.desafioAtual()
                    : "RESPOSTA_INCORRETA";

            palavraService.validarResposta(rodada.rodadaID(), resposta);
        }

        ResultadoRodadaDTO resultado = palavraService.calcularResultado(rodada.rodadaID());

        assertEquals(8, resultado.acertos());
        assertEquals(2, resultado.erros());
        assertEquals(80.0, resultado.precisao());
    }

    @Test
    void deveRetornarMensagemExcelente() {
        RodadaResponseDTO rodada = palavraService.gerarRodada(Dificuldade.FACIL);

        for (int i = 0; i < 10; i++) {
            RodadaResponseDTO atual = palavraService.buscarRodada(rodada.rodadaID());

            palavraService.validarResposta(rodada.rodadaID(), atual.desafioAtual());
        }

        ResultadoRodadaDTO resultado = palavraService.calcularResultado(rodada.rodadaID());

        assertEquals("Excelente!", resultado.mensagem());
    }

    @Test
    void deveRetornarMensagemMuitoBom() {
        RodadaResponseDTO rodada = palavraService.gerarRodada(Dificuldade.FACIL);

        for (int i = 0; i < 10; i++) {
            RodadaResponseDTO atual = palavraService.buscarRodada(rodada.rodadaID());

            String resposta = i < 8
                    ? atual.desafioAtual()
                    : "ERRADO";

            palavraService.validarResposta(rodada.rodadaID(), resposta);
        }

        ResultadoRodadaDTO resultado = palavraService.calcularResultado(rodada.rodadaID());

        assertEquals("Muito bom!", resultado.mensagem());
    }

    @Test
    void deveRetornarMensagemContinuePraticando() {
        RodadaResponseDTO rodada = palavraService.gerarRodada(Dificuldade.FACIL);

        for (int i = 0; i < 10; i++) {
            RodadaResponseDTO atual = palavraService.buscarRodada(rodada.rodadaID());

            String resposta = i < 6
                    ? atual.desafioAtual()
                    : "ERRADO";

            palavraService.validarResposta(rodada.rodadaID(), resposta);
        }

        ResultadoRodadaDTO resultado = palavraService.calcularResultado(rodada.rodadaID());

        assertEquals("Continue praticando!", resultado.mensagem());
    }

    @Test
    void deveCalcularTempoEVelocidadeDeDigitacao() {
        RodadaResponseDTO rodada = palavraService.gerarRodada(Dificuldade.FACIL);

        for (int i = 0; i < 10; i++) {
            RodadaResponseDTO atual = palavraService.buscarRodada(rodada.rodadaID());

            palavraService.validarResposta(rodada.rodadaID(), atual.desafioAtual());
        }

        ResultadoRodadaDTO resultado = palavraService.calcularResultado(rodada.rodadaID());

        assertTrue(resultado.tempoTotalSegundos() >= 0);
        assertTrue(resultado.palavrasPorMinuto() >= 0);
    }

    @Test
    void deveCalcular100PalavrasPorMinuto() {
        MutableClock clock = new MutableClock(Instant.parse("2026-12-18T12:00:00Z"));

        PalavraService service = new PalavraService(clock);

        RodadaResponseDTO rodada = service.gerarRodada(Dificuldade.FACIL);

        for (int i = 0; i < 10; i++) {
            RodadaResponseDTO atual = service.buscarRodada(rodada.rodadaID());

            if (i == 9) {
                clock.avancar(Duration.ofSeconds(60));
            }

            service.validarResposta(rodada.rodadaID(), atual.desafioAtual());
        }
    }

    @Test
    void deveCalcularPalavrasPorMinutoCorretamente() {
        MutableClock clock = new MutableClock(Instant.parse("2026-12-18T12:00:00Z"));

        PalavraService service = new PalavraService(clock);

        RodadaResponseDTO rodada = service.gerarRodada(Dificuldade.FACIL);

        int totalCaracteres = 0;

        for (int i = 0; i < 10; i++) {
            RodadaResponseDTO rodadaAtual = service.buscarRodada(rodada.rodadaID());

            String desafio = rodadaAtual.desafioAtual();

            totalCaracteres += desafio.length();

            if (i == 9) {
                clock.avancar(Duration.ofSeconds(60));
            }

            service.validarResposta(rodada.rodadaID(), desafio);
        }

        ResultadoRodadaDTO resultado = service.calcularResultado(rodada.rodadaID());

        double ppmEsperado = totalCaracteres / 5.0;

        assertEquals(60, resultado.tempoTotalSegundos());
        assertEquals(Math.round(ppmEsperado * 10.0) / 10.0, resultado.palavrasPorMinuto());
    }

    @Test
    void deveRetornarZeroPPMQuandoDuracaoForZero() {
        MutableClock clock = new MutableClock(Instant.parse("2026-12-18T12:00:00Z"));

        PalavraService service = new PalavraService(clock);

        RodadaResponseDTO rodada = service.gerarRodada(Dificuldade.FACIL);

        for (int i = 0; i < 10; i++) {
            RodadaResponseDTO rodadaAtual = service.buscarRodada(rodada.rodadaID());

            service.validarResposta(rodada.rodadaID(), rodadaAtual.desafioAtual());
        }

        ResultadoRodadaDTO resultado = service.calcularResultado(rodada.rodadaID());

        assertEquals(0, resultado.tempoTotalSegundos());
        assertEquals(0.0, resultado.palavrasPorMinuto());
    }

    @Test
    void deveContabilizarCaracteresDeRespostasIncorretasNoPPM() {
        MutableClock clock = new MutableClock(Instant.parse("2026-12-18T12:00:00Z"));

        PalavraService service = new PalavraService(clock);

        RodadaResponseDTO rodada = service.gerarRodada(Dificuldade.FACIL);

        int totalCaracteres = 0;

        for (int i = 0; i < 10; i++) {
            RodadaResponseDTO rodadaAtual = service.buscarRodada(rodada.rodadaID());

            String desafio = rodadaAtual.desafioAtual();

            String resposta;

            if (i == 9) {
                resposta = "RESPOSTA_INCORRETA";
                clock.avancar(Duration.ofSeconds(60));
            } else {
                resposta = desafio;
            }

            totalCaracteres += resposta.length();

            service.validarResposta(rodada.rodadaID(), resposta);
        }

        ResultadoRodadaDTO resultado = service.calcularResultado(rodada.rodadaID());

        double ppmEsperado = (totalCaracteres / 5.0);

        assertEquals(9, resultado.acertos());
        assertEquals(1, resultado.erros());
        assertEquals(Math.round(ppmEsperado * 10.0) / 10.0, resultado.palavrasPorMinuto());
    }

    @Test
    void deveLancarExcecaoQuandoDificuldadeForNula() {
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> palavraService.gerarRodada(null));

        assertEquals("Por favor escolha um nível para jogar.", exception.getMessage());
    }

    @Test
    void deveLancarExcecaoQuandoNaoExistiremDezDesafiosDisponiveis() {
        List<String> desafios = List.of(
                "JAVA",
                "SPRING",
                "OBJECT",
                "METHOD",
                "CLASS",
                "THREAD",
                "STRING",
                "DEVELOPER");

        IllegalStateException exception = assertThrows(IllegalStateException.class,
                () -> palavraService.selecionarDesafios(desafios));

        assertEquals("Não existem desafios suficientes para criar uma rodada.",
                exception.getMessage());
    }

    @Test
    void deveSelecionarDezDesafiosSemRepeticao() {
        List<String> desafios = List.of(
                "JAVA",
                "SPRING",
                "OBJECT",
                "METHOD",
                "CLASS",
                "THREAD",
                "STRING",
                "DEVELOPER",
                "PROGRAMMING",
                "COMPUTER",
                "POLIMORFISMO",
                "ENCAPSULAMENTO",
                "HERANCA",
                "ABSTRACAO",
                "CONCORRENCIA");

        List<String> selecionados = palavraService.selecionarDesafios(desafios);

        assertEquals(10, selecionados.size());

        assertEquals(10, selecionados.stream().distinct().count());
    }

    @Test
    void naoDeveModificarListaOriginalAoSelecionarDesafios() {
        List<String> desafios = List.of(
                "JAVA",
                "SPRING",
                "OBJECT",
                "METHOD",
                "CLASS",
                "THREAD",
                "STRING",
                "DEVELOPER",
                "PROGRAMMING",
                "COMPUTER");

        List<String> copiaOriginal = new ArrayList<>(desafios);

        palavraService.selecionarDesafios(desafios);

        assertEquals(copiaOriginal, desafios);
    }

    @Test
    void deveRejeitarListaComMenosDeDezDesafiosUnicos() {
        List<String> desafios = List.of(
                "JAVA",
                "SPRING",
                "OBJECT",
                "METHOD",
                "CLASS",
                "THREAD",
                "STRING",
                "DEVELOPER",
                "JAVA",
                "SPRING");

        assertThrows(IllegalStateException.class,
                () -> palavraService.selecionarDesafios(desafios));
    }

    @Test
    void deveRejeitarListaDeDesafiosNula() {
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> palavraService.selecionarDesafios(null));

        assertEquals("A lista de desafios não pode ser nula.", exception.getMessage());
    }

    @Test
    void deveRejeitarListaComDesafiosInvalidos() {
        List<String> desafios = Arrays.asList(
                "JAVA",
                "SPRING",
                "OBJECT",
                "METHOD",
                "CLASS",
                "THREAD",
                "STRING",
                "DEVELOPER",
                "",
                null);

        assertThrows(IllegalArgumentException.class,
                () -> palavraService.selecionarDesafios(desafios));
    }

    @Test
    void deveRetornarErro400QuandoIdForNulo() {
        ResponseStatusException exception = assertThrows(ResponseStatusException.class,
                () -> palavraService.buscarRodada(null));

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());
    }

    @Test
    void deveImpedirDuasValidacoesSimultaneasDoUltimoDesafio() throws Exception {
        PalavraService service = new PalavraService();

        RodadaResponseDTO rodada = service.gerarRodada(Dificuldade.FACIL);

        for (int i = 0; i < 9; i++) {
            RodadaResponseDTO atual = service.buscarRodada(rodada.rodadaID());

            service.validarResposta(rodada.rodadaID(), atual.desafioAtual());
        }

        String ultimoDesafio = service.buscarRodada(rodada.rodadaID()).desafioAtual();

        ExecutorService executor = Executors.newFixedThreadPool(2);

        CountDownLatch inicio = new CountDownLatch(1);

        try {
            Future<ValidacaoResponseDTO> primeira = executor.submit(() -> {
                inicio.await();

                return service.validarResposta(rodada.rodadaID(), ultimoDesafio);
            });

            Future<ValidacaoResponseDTO> segunda = executor.submit(() -> {
                inicio.await();

                return service.validarResposta(rodada.rodadaID(), ultimoDesafio);
            });

            inicio.countDown();

            ValidacaoResponseDTO resultadoPrimeiro = null;
            ValidacaoResponseDTO resultadoSegundo = null;

            ExecutionException erroPrimeiro = null;
            ExecutionException erroSegundo = null;

            try {
                resultadoPrimeiro = primeira.get();
            } catch (ExecutionException e) {
                erroPrimeiro = e;
            }

            try {
                resultadoSegundo = segunda.get();
            } catch (ExecutionException e) {
                erroSegundo = e;
            }

            // Exatamente uma tarefa deve concluir com sucesso.
            assertTrue(
                    (resultadoPrimeiro != null && erroSegundo != null)
                            || (erroPrimeiro != null && resultadoSegundo != null)
            );

            ValidacaoResponseDTO resultado = resultadoPrimeiro != null
                    ? resultadoPrimeiro
                    : resultadoSegundo;

            ExecutionException exception = erroPrimeiro != null
                    ? erroPrimeiro
                    : erroSegundo;

            assertTrue(resultado.rodadaFinalizada());

            assertInstanceOf(ResponseStatusException.class, exception.getCause());

            ResponseStatusException erro =
                    (ResponseStatusException) exception.getCause();

            assertEquals(HttpStatus.CONFLICT, erro.getStatusCode());

        } finally {
            executor.shutdownNow();
        }
    }

    @Test
    void deveEncerrarRodadaAntecipadamente() {
        RodadaResponseDTO rodada = palavraService.gerarRodada(Dificuldade.FACIL);

        String desafio = palavraService.buscarRodada(rodada.rodadaID()).desafioAtual();

        palavraService.validarResposta(rodada.rodadaID(), desafio);

        palavraService.encerrarRodada(rodada.rodadaID());

        ResultadoRodadaDTO resultado = palavraService.calcularResultado(rodada.rodadaID());

        assertEquals(1, resultado.desafiosConcluidos());
        assertEquals(1, resultado.acertos());
    }
}

