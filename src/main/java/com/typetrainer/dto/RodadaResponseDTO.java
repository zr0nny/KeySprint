package com.typetrainer.dto;

import com.typetrainer.enums.Dificuldade;

import java.util.List;
import java.util.UUID;

public record RodadaResponseDTO(
        UUID rodadaID,
        Dificuldade dificuldade,
        String desafioAtual,
        int numeroDesafio) {
}
