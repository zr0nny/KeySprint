package com.typetrainer.dto;

public record ResultadoRodadaDTO(
        int desafiosConcluidos,
        int acertos,
        int erros,
        double precisao,
        long tempoTotalSegundos,
        double palavrasPorMinuto,
        String mensagem) {
}
