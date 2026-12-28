package com.typetrainer.model;

import com.typetrainer.enums.Dificuldade;
import org.junit.jupiter.api.Test;

import java.time.*;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class RodadaTest {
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
    void deveCriarRodadaCorretamente() {
        List<String> desafios = List.of("JAVA", "SPRING", "OBJECT");

        Rodada rodada = new Rodada(Dificuldade.FACIL, desafios);

        assertNotNull(rodada.getId());
        assertEquals(Dificuldade.FACIL, rodada.getDificuldade());
        assertEquals(0, rodada.getIndiceAtual());
        assertEquals(0, rodada.getAcertos());
        assertEquals(0, rodada.getErros());
        assertNotNull(rodada.getInicio());
        assertFalse(rodada.isFinalizada());
    }

    @Test
    void deveRegistrarAcertoQuandoRespostaEstiverCorreta() {
        List<String> desafios = List.of("JAVA", "SPRING");

        Rodada rodada = new Rodada(Dificuldade.FACIL, desafios);

        boolean resultado = rodada.validarResposta("JAVA");

        assertTrue(resultado);
        assertEquals(1, rodada.getAcertos());
        assertEquals(0, rodada.getErros());
        assertEquals(4, rodada.getCaracteresDigitados());
    }

    @Test
    void deveResgistrarErroQuandoRespostaEstiverIncorreta() {
        List<String> desafios = List.of("JAVA", "SPRING");

        Rodada rodada = new Rodada(Dificuldade.FACIL, desafios);

        boolean resultado = rodada.validarResposta("JAVASCRIPT");

        assertFalse(resultado);
        assertEquals(0, rodada.getAcertos());
        assertEquals(1, rodada.getErros());
        assertEquals(10, rodada.getCaracteresDigitados());
    }

    @Test
    void deveAcumularAcertosErrosECaracteresDigitados() {
        List<String> desafios = List.of("JAVA", "SPRING", "OBJECT");

        Rodada rodada = new Rodada(Dificuldade.FACIL, desafios);

        rodada.validarResposta("JAVA");
        rodada.avancarDesafio();

        rodada.validarResposta("SPRING");
        rodada.avancarDesafio();

        rodada.validarResposta("ERRADO");

        assertEquals(2, rodada.getAcertos());
        assertEquals(1, rodada.getErros());
        assertEquals(16, rodada.getCaracteresDigitados());
    }

    @Test
    void deveAvancarParaProximoDesafio() {
        List<String> desafios = List.of("JAVA", "SPRING", "OBJECT");

        Rodada rodada = new Rodada(Dificuldade.FACIL, desafios);

        rodada.avancarDesafio();

        assertEquals(1, rodada.getIndiceAtual());
        assertEquals("SPRING", rodada.getDesafioAtual());
    }

    @Test
    void deveFinalizarRodadaAposUltimoDesafio() {
        List<String> desafios = List.of("JAVA", "SPRING");

        Rodada rodada = new Rodada(Dificuldade.FACIL, desafios);

        assertFalse(rodada.isFinalizada());

        rodada.avancarDesafio();

        assertFalse(rodada.isFinalizada());

        rodada.avancarDesafio();

        assertTrue(rodada.isFinalizada());
        assertNotNull(rodada.getFim());
    }

    @Test
    void deveLancarExcecaoAoAcessarDesafioDeRodadaFinalizada() {
        List<String> desafios = List.of("JAVA");

        Rodada rodada = new Rodada(Dificuldade.FACIL, desafios);

        rodada.avancarDesafio();

        assertThrows(IllegalStateException.class, rodada::getDesafioAtual);
    }

    @Test
    void deveLancarExcecaoAoAvancarRodadaFinalizada() {
        List<String> desafios = List.of("JAVA");

        Rodada rodada = new Rodada(Dificuldade.FACIL, desafios);

        rodada.avancarDesafio();

        assertThrows(IllegalStateException.class, rodada::avancarDesafio);

        assertEquals(1, rodada.getIndiceAtual());
    }

    @Test
    void naoDeveCriarRodadaSemDesafios() {
        List<String> desafios = List.of();

        assertThrows(IllegalArgumentException.class, () -> new Rodada(Dificuldade.FACIL, desafios));
    }

    @Test
    void naoDeveCriarRodadaSemDificuldade() {
        List<String> desafios = List.of("JAVA");

        assertThrows(IllegalArgumentException.class, () -> new Rodada(null, desafios));
    }

    @Test
    void deveControlarHorarioDeInicioDaRodada() {
        Clock clock = Clock.fixed(Instant.parse("2026-12-18T12:00:00Z"), ZoneOffset.UTC);

        Rodada rodada = new Rodada(Dificuldade.FACIL, List.of("JAVA"), clock);

        assertEquals(LocalDateTime.of(2026, 12, 18, 12, 0),
                rodada.getInicio());
    }

    @Test
    void deveRegistrarDuracaoExataDaRodada() {
        MutableClock clock = new MutableClock(Instant.parse("2026-12-18T12:00:00Z"));

        Rodada rodada = new Rodada(Dificuldade.FACIL, List.of("JAVA"), clock);

        clock.avancar(Duration.ofSeconds(30));

        rodada.avancarDesafio();

        Duration duracao = Duration.between(rodada.getInicio(), rodada.getFim());

        assertEquals(30, duracao.toSeconds());
    }

    @Test
    void deveEncerrarRodadaAntecipadamente() {
        Rodada rodada = new Rodada(Dificuldade.FACIL, List.of("JAVA", "SPRING", "OBJECT"));

        rodada.validarResposta("JAVA");
        rodada.avancarDesafio();

        rodada.encerrarAntecipadamente();

        assertTrue(rodada.isFinalizada());
        assertEquals(1, rodada.getIndiceAtual());
        assertNotNull(rodada.getFim());
    }

    @Test
    void naoDevePermitirEncerrarRodadaJaFinalizada() {
        Rodada rodada = new Rodada(Dificuldade.FACIL, List.of("JAVA", "SPRING", "OBJECT"));

        rodada.encerrarAntecipadamente();

        assertThrows(IllegalStateException.class, rodada::encerrarAntecipadamente);
    }
}
