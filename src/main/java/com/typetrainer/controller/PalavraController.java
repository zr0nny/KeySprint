package com.typetrainer.controller;

import com.typetrainer.dto.RespostaRequestDTO;
import com.typetrainer.dto.ResultadoRodadaDTO;
import com.typetrainer.dto.RodadaResponseDTO;
import com.typetrainer.dto.ValidacaoResponseDTO;
import com.typetrainer.enums.Dificuldade;
import com.typetrainer.service.PalavraService;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/palavras")
public class PalavraController {
    private final PalavraService palavraService;

    public PalavraController(PalavraService palavraService) {
        this.palavraService = palavraService;
    }

    @GetMapping("/rodada")
    public RodadaResponseDTO gerarRodada(@RequestParam Dificuldade dificuldade) {
        return palavraService.gerarRodada(dificuldade);
    }

    @GetMapping("/rodada/{id}")
    public RodadaResponseDTO buscarRodada(@PathVariable UUID id) {
        return palavraService.buscarRodada(id);
    }

    @PostMapping("/rodada/{id}/resposta")
    public ValidacaoResponseDTO validarResposta(@PathVariable UUID id, @RequestBody RespostaRequestDTO request) {
        return palavraService.validarResposta(id, request.resposta());
    }

    @GetMapping("/rodada/{id}/resultado")
    public ResultadoRodadaDTO calcularResultado(@PathVariable UUID id) {
        return palavraService.calcularResultado(id);
    }

    @PostMapping("/rodada/{id}/encerrar")
    public void encerrarRodada(@PathVariable UUID id) {
        palavraService.encerrarRodada(id);
    }
}
