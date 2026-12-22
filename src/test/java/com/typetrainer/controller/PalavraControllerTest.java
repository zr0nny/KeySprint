package com.typetrainer.controller;

import com.typetrainer.dto.ResultadoRodadaDTO;
import com.typetrainer.dto.RodadaResponseDTO;
import com.typetrainer.dto.ValidacaoResponseDTO;
import com.typetrainer.enums.Dificuldade;
import com.typetrainer.service.PalavraService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.server.ResponseStatusException;

import java.util.UUID;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(PalavraController.class)
class PalavraControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private PalavraService palavraService;

    @Test
    void deveGerarRodadaComDificuldadeFacil() throws Exception {
        RodadaResponseDTO rodada = new RodadaResponseDTO(
                UUID.randomUUID(),
                Dificuldade.FACIL,
                "JAVA",
                1);

        when(palavraService.gerarRodada(Dificuldade.FACIL))
                .thenReturn(rodada);

        mockMvc.perform(get("/api/palavras/rodada")
                        .param("dificuldade", "FACIL"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.dificuldade").value("FACIL"))
                .andExpect(jsonPath("$.desafioAtual").value("JAVA"))
                .andExpect(jsonPath("$.numeroDesafio").value(1));

        verify(palavraService).gerarRodada(Dificuldade.FACIL);
    }

    @Test
    void deveGerarRodadaComDificuldadeMedia() throws Exception {
        RodadaResponseDTO rodada = new RodadaResponseDTO(
                UUID.randomUUID(),
                Dificuldade.MEDIO,
                "POLIMORFISMO",
                1);

        when(palavraService.gerarRodada(Dificuldade.MEDIO))
                .thenReturn(rodada);

        mockMvc.perform(get("/api/palavras/rodada")
                .param("dificuldade", "MEDIO"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.dificuldade").value("MEDIO"))
                .andExpect(jsonPath("$.desafioAtual").value("POLIMORFISMO"))
                .andExpect(jsonPath("$.numeroDesafio").value(1));

        verify(palavraService).gerarRodada(Dificuldade.MEDIO);
    }

    @Test
    void deveBuscarRodadaPeloUUID() throws Exception {
        UUID id = UUID.randomUUID();

        RodadaResponseDTO rodada = new RodadaResponseDTO(
                id,
                Dificuldade.FACIL,
                "JAVA",
                1);

        when(palavraService.buscarRodada(id))
                .thenReturn(rodada);

        mockMvc.perform(get("/api/palavras/rodada/" + id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.rodadaID").value(id.toString()))
                .andExpect(jsonPath("$.dificuldade").value("FACIL"))
                .andExpect(jsonPath("$.desafioAtual").value("JAVA"))
                .andExpect(jsonPath("$.numeroDesafio").value(1));

        verify(palavraService).buscarRodada(id);
    }

    @Test
    void deveValidarRespostaCorretamente() throws Exception {
        UUID id = UUID.randomUUID();

        ValidacaoResponseDTO resposta = new ValidacaoResponseDTO(
                true,
                "SPRING",
                2,
                false);

        when(palavraService.validarResposta(id, "JAVA"))
                .thenReturn(resposta);

        mockMvc.perform(post("/api/palavras/rodada/" + id + "/resposta")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {
                                "resposta": "JAVA"
                            }
                            """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.correta").value(true))
                .andExpect(jsonPath("$.proximoDesafio").value("SPRING"))
                .andExpect(jsonPath("$.numeroDesafio").value(2))
                .andExpect(jsonPath("$.rodadaFinalizada").value(false));

        verify(palavraService).validarResposta(id, "JAVA");
    }

    @Test
    void deveValidarRespostaIncorreta() throws Exception {
        UUID id = UUID.randomUUID();

        ValidacaoResponseDTO resposta = new ValidacaoResponseDTO(
                false,
                "SPRING",
                2,
                false);

        when(palavraService.validarResposta(id, "JAVAA"))
                .thenReturn(resposta);

        mockMvc.perform(post("/api/palavras/rodada/" + id + "/resposta")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {
                                "resposta": "JAVAA"
                            }
                            """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.correta").value(false))
                .andExpect(jsonPath("$.proximoDesafio").value("SPRING"))
                .andExpect(jsonPath("$.numeroDesafio").value(2))
                .andExpect(jsonPath("$.rodadaFinalizada").value(false));

        verify(palavraService).validarResposta(id, "JAVAA");
    }

    @Test
    void deveCalcularResultadoDaRodada() throws Exception {
        UUID id = UUID.randomUUID();

        ResultadoRodadaDTO resultado = new ResultadoRodadaDTO(
                10,
                9,
                1,
                90.0,
                60,
                30.5,
                "Excelente!");

        when(palavraService.calcularResultado(id))
                .thenReturn(resultado);

        mockMvc.perform(get("/api/palavras/rodada/" + id + "/resultado"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.desafiosConcluidos").value(10))
                .andExpect(jsonPath("$.acertos").value(9))
                .andExpect(jsonPath("$.erros").value(1))
                .andExpect(jsonPath("$.precisao").value(90.0))
                .andExpect(jsonPath("$.tempoTotalSegundos").value(60))
                .andExpect(jsonPath("$.palavrasPorMinuto").value(30.5))
                .andExpect(jsonPath("$.mensagem").value("Excelente!"));

        verify(palavraService).calcularResultado(id);
    }

    @Test
    void deveRetornar400QuandoDificuldadeForInvalida() throws Exception {
        mockMvc.perform(get("/api/palavras/rodada")
                        .param("dificuldade", "IMPOSSIVEL"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.title").value("Parâmetro inválido"))
                .andExpect(jsonPath("$.detail")
                        .value("O parâmetro informado possui um valor inválido."));

        verifyNoInteractions(palavraService);
    }

    @Test
    void deveRetornar400QuandoUUIDForInvalido() throws Exception {
        mockMvc.perform(get("/api/palavras/rodada/abc123"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.title").value("Parâmetro inválido"))
                .andExpect(jsonPath("$.detail")
                        .value("O parâmetro informado possui um valor inválido."));

        verifyNoInteractions(palavraService);
    }

    @Test
    void deveRetornar404QuandoRodadaNaoExistir() throws Exception {
        UUID id = UUID.randomUUID();

        when(palavraService.buscarRodada(id))
                .thenThrow(new ResponseStatusException(HttpStatus.NOT_FOUND, "Rodada não encontrada."));

        mockMvc.perform(get("/api/palavras/rodada/" + id))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.title").value("Erro na requisição"))
                .andExpect(jsonPath("$.detail").value("Rodada não encontrada."));

        verify(palavraService).buscarRodada(id);
    }

    @Test
    void deveRetornar409QuandoRodadaEstiverFinalizada() throws Exception {
        UUID id = UUID.randomUUID();

        when(palavraService.validarResposta(id, "JAVA"))
                .thenThrow(new ResponseStatusException(HttpStatus.CONFLICT, "Esta rodada já foi finalizada."));

        mockMvc.perform(post("/api/palavras/rodada/" + id + "/resposta")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {
                                "resposta": "JAVA"
                            }
                            """))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.title").value("Erro na requisição"))
                .andExpect(jsonPath("$.detail").value("Esta rodada já foi finalizada."));

        verify(palavraService).validarResposta(id, "JAVA");
    }

    @Test
    void deveRetornar400QuandoDificuldadeNaoForInformada() throws Exception {
        mockMvc.perform(get("/api/palavras/rodada"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.title")
                        .value("Parâmetro obrigatório ausente"))
                .andExpect(jsonPath("$.detail")
                        .value("O parâmetro obrigatório 'dificuldade' não foi informado."));

        verifyNoInteractions(palavraService);
    }

    @Test
    void deveRetornar400QuandoJSONForInvalido() throws Exception {
        UUID id = UUID.randomUUID();

        mockMvc.perform(post("/api/palavras/rodada/" + id + "/resposta")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {
                                resposta: JAVA
                            }
                            """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.title")
                        .value("Corpo da requisição inválido"))
                .andExpect(jsonPath("$.detail")
                        .value("O corpo da requisição está ausente ou possui um formato inválido."));

        verifyNoInteractions(palavraService);
    }

    @Test
    void deveRetornar400QuandoCorpoDaRequisicaoEstiverAusente() throws Exception {
        UUID id = UUID.randomUUID();

        mockMvc.perform(post("/api/palavras/rodada/" + id + "/resposta")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.title")
                        .value("Corpo da requisição inválido"))
                .andExpect(jsonPath("$.detail")
                        .value("O corpo da requisição está ausente ou possui um formato inválido."));

        verifyNoInteractions(palavraService);
    }
}
