package com.typetrainer.dto;

public record ValidacaoResponseDTO(
        boolean correta,
        String proximoDesafio,
        int numeroDesafio,
        boolean rodadaFinalizada) {
}
