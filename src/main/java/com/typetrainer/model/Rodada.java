package com.typetrainer.model;

import com.typetrainer.enums.Dificuldade;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public class Rodada {
    private final UUID id;
    private final Dificuldade dificuldade;
    private final List<String> desafios;
    private final LocalDateTime inicio;
    private int indiceAtual;
    private int acertos;
    private int erros;
    private LocalDateTime fim;
    private int caracteresDigitados;
    private final Clock clock;
    private boolean finalizada;

    public Rodada(Dificuldade dificuldade, List<String> desafios) {
        this(dificuldade, desafios, Clock.systemDefaultZone());
    }

    public Rodada(Dificuldade dificuldade, List<String> desafios, Clock clock) {
        if (dificuldade == null) {
            throw new IllegalArgumentException("A dificuldade não pode ser nula.");
        }

        if (desafios == null || desafios.isEmpty()) {
            throw new IllegalArgumentException("A rodada precisa ter desafios.");
        }

        if (clock == null) {
            throw new IllegalArgumentException("O relógio não pode ser nulo.");
        }

        this.id = UUID.randomUUID();
        this.dificuldade = dificuldade;
        this.desafios = List.copyOf(desafios);
        this.indiceAtual = 0;
        this.acertos = 0;
        this.erros = 0;
        this.inicio = LocalDateTime.now(clock);
        this.caracteresDigitados = 0;
        this.clock = clock;
    }

    public String getDesafioAtual() {
        if (isFinalizada()) {
            throw new IllegalStateException("Não existem mais desafios disponíveis.");
        }
        return desafios.get(indiceAtual);
    }

    public void registrarAcerto() {
        acertos++;
    }

    public void registrarErro() {
        erros++;
    }

    public void avancarDesafio() {
        if (isFinalizada()) {
            throw new IllegalStateException("A rodada já foi finalizada.");
        }

        indiceAtual++;

        if (indiceAtual >= desafios.size()) {
            finalizar();
        }
    }

    private void finalizar() {
        finalizada = true;
        fim = LocalDateTime.now(clock);
    }

    public void encerrarAntecipadamente() {
        if (isFinalizada()) {
            throw new IllegalStateException("A rodada já foi finalizada.");
        }

        finalizar();
    }

    public boolean isFinalizada() {
        return finalizada;
    }

    public boolean validarResposta(String resposta) {
        boolean correta = getDesafioAtual().equals(resposta);

        caracteresDigitados += resposta.length();

        if (correta) {
            registrarAcerto();
        } else {
            registrarErro();
        }
        return correta;
    }

    public UUID getId() {
        return id;
    }

    public Dificuldade getDificuldade() {
        return dificuldade;
    }

    public int getIndiceAtual() {
        return indiceAtual;
    }

    public int getAcertos() {
        return acertos;
    }

    public int getErros() {
        return erros;
    }

    public LocalDateTime getInicio() {
        return inicio;
    }

    public LocalDateTime getFim() {
        return fim;
    }

    public List<String> getDesafios() {
        return desafios;
    }

    public int getCaracteresDigitados() {
        return caracteresDigitados;
    }
}
