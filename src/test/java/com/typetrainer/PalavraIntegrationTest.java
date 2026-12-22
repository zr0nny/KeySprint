package com.typetrainer;

import com.typetrainer.dto.RespostaRequestDTO;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class PalavraIntegrationTest {

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void deveGerarRodadaRealmentePelaAplicacao() throws Exception {

        mockMvc.perform(get("/api/palavras/rodada")
                        .param("dificuldade", "FACIL"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.rodadaID").exists())
                .andExpect(jsonPath("$.dificuldade").value("FACIL"))
                .andExpect(jsonPath("$.desafioAtual").isNotEmpty())
                .andExpect(jsonPath("$.numeroDesafio").value(1));
    }

    @Test
    void deveBuscarRodadaCriadaAnteriormente() throws Exception {
        MvcResult resultado = mockMvc.perform(get("/api/palavras/rodada")
                        .param("dificuldade", "FACIL"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.rodadaID").exists())
                .andReturn();

        String json = resultado.getResponse().getContentAsString();

        JsonNode resposta = objectMapper.readTree(json);

        String id = resposta.get("rodadaID").asText();

        mockMvc.perform(get("/api/palavras/rodada/" + id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.rodadaID").value(id))
                .andExpect(jsonPath("$.dificuldade").value("FACIL"))
                .andExpect(jsonPath("$.desafioAtual").isNotEmpty())
                .andExpect(jsonPath("$.numeroDesafio").value(1));
    }


    @Test
    void deveValidarRespostaEAvancarDesafio() throws Exception {
        MvcResult resultado = mockMvc.perform(get("/api/palavras/rodada")
                        .param("dificuldade", "FACIL"))
                .andExpect(status().isOk())
                .andReturn();

        JsonNode rodada = objectMapper.readTree(resultado.getResponse().getContentAsString());

        String id = rodada.get("rodadaID").asText();
        String desafioAtual = rodada.get("desafioAtual").asText();

        mockMvc.perform(post("/api/palavras/rodada/" + id + "/resposta")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new RespostaRequestDTO(desafioAtual))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.correta").value(true))
                .andExpect(jsonPath("$.numeroDesafio").value(2))
                .andExpect(jsonPath("$.rodadaFinalizada").value(false));
    }

    @Test
    void deveRegistrarRespostaIncorretaEAvancarDesafio() throws Exception {
        MvcResult resultado = mockMvc.perform(get("/api/palavras/rodada")
                        .param("dificuldade", "FACIL"))
                .andExpect(status().isOk())
                .andReturn();

        JsonNode rodada = objectMapper.readTree(resultado.getResponse().getContentAsString());

        String id = rodada.get("rodadaID").asText();

        mockMvc.perform(post("/api/palavras/rodada/" + id + "/resposta")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new RespostaRequestDTO("RESPOSTA_INCORRETA"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.correta").value(false))
                .andExpect(jsonPath("$.numeroDesafio").value(2))
                .andExpect(jsonPath("$.rodadaFinalizada").value(false));

        mockMvc.perform(get("/api/palavras/rodada/" + id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.numeroDesafio").value(2));
    }

    @Test
    void deveExecutarCicloCompletoDeUmaRodada() throws Exception {
        // 1. Criar uma rodada
        MvcResult resultadoInicial = mockMvc.perform(
                        get("/api/palavras/rodada")
                                .param("dificuldade", "FACIL"))
                .andExpect(status().isOk())
                .andReturn();

        JsonNode rodada = objectMapper.readTree(resultadoInicial.getResponse().getContentAsString());

        String id = rodada.get("rodadaID").asText();
        String desafioAtual = rodada.get("desafioAtual").asText();

        // 2. Responder aos dez desafios
        for (int i = 0; i < 10; i++) {

            boolean respostaCorreta = i < 8;

            String resposta = respostaCorreta
                    ? desafioAtual
                    : desafioAtual + "_ERRADO";

            MvcResult resultadoValidacao = mockMvc.perform(
                            post("/api/palavras/rodada/" + id + "/resposta")
                                    .contentType(MediaType.APPLICATION_JSON)
                                    .content(objectMapper.writeValueAsString(
                                            new RespostaRequestDTO(resposta))))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.correta").value(respostaCorreta))
                    .andExpect(jsonPath("$.numeroDesafio").value(i == 9 ? 10 : i + 2))
                    .andExpect(jsonPath("$.rodadaFinalizada").value(i == 9))
                    .andReturn();

            JsonNode validacao = objectMapper.readTree(resultadoValidacao.getResponse().getContentAsString());

            desafioAtual = validacao.hasNonNull("proximoDesafio")
                    ? validacao.get("proximoDesafio").asText()
                    : null;
        }

        // 3. Consultar o resultado final
        mockMvc.perform(get("/api/palavras/rodada/" + id + "/resultado"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.desafiosConcluidos").value(10))
                .andExpect(jsonPath("$.acertos").value(8))
                .andExpect(jsonPath("$.erros").value(2))
                .andExpect(jsonPath("$.precisao").value(80.0))
                .andExpect(jsonPath("$.tempoTotalSegundos").isNumber())
                .andExpect(jsonPath("$.palavrasPorMinuto").isNumber())
                .andExpect(jsonPath("$.mensagem").value("Muito bom!"));
    }

    @Test
    void deveImpedirCalculoDeResultadoAntesDaFinalizacao() throws Exception {
        MvcResult resultado = mockMvc.perform(
                        get("/api/palavras/rodada")
                                .param("dificuldade", "FACIL"))
                .andExpect(status().isOk())
                .andReturn();

        JsonNode rodada = objectMapper.readTree(resultado.getResponse().getContentAsString());

        String id = rodada.get("rodadaID").asText();

        mockMvc.perform(get("/api/palavras/rodada/" + id + "/resultado"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.title").value("Erro na requisição"))
                .andExpect(jsonPath("$.detail")
                        .value("A rodada ainda não foi finalizada."));
    }

    @Test
    void deveRetornar404QuandoRodadaNaoExistir() throws Exception {
        String id = UUID.randomUUID().toString();

        mockMvc.perform(get("/api/palavras/rodada/" + id))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.title").value("Erro na requisição"))
                .andExpect(jsonPath("$.detail").value("Rodada não encontrada."));
    }

    @Test
    void deveRejeitarRespostaContendoApenasEspacos() throws Exception {
        MvcResult resultado = mockMvc.perform(get("/api/palavras/rodada")
                                .param("dificuldade", "FACIL"))
                .andExpect(status().isOk())
                .andReturn();

        JsonNode rodada = objectMapper.readTree(resultado.getResponse().getContentAsString());

        String id = rodada.get("rodadaID").asText();

        RespostaRequestDTO request = new RespostaRequestDTO("   ");

        mockMvc.perform(post("/api/palavras/rodada/" + id + "/resposta")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.title").value("Erro na requisição"))
                .andExpect(jsonPath("$.detail")
                        .value("A resposta não pode estar vazia."));
    }

    @Test
    void deveManterEstadoDaRodadaAposRespostaInvalida() throws Exception {
        MvcResult resultado = mockMvc.perform(get("/api/palavras/rodada")
                                .param("dificuldade", "FACIL"))
                .andExpect(status().isOk())
                .andReturn();

        JsonNode rodadaInicial = objectMapper.readTree(resultado.getResponse().getContentAsString());

        String id = rodadaInicial.get("rodadaID").asText();
        String desafioInicial = rodadaInicial.get("desafioAtual").asText();

        // Envia uma resposta inválida.
        RespostaRequestDTO request = new RespostaRequestDTO("   ");

        mockMvc.perform(post("/api/palavras/rodada/" + id + "/resposta")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());

        // Busca novamente a rodada.
        MvcResult resultadoPosterior = mockMvc.perform(
                        get("/api/palavras/rodada/" + id))
                .andExpect(status().isOk())
                .andReturn();

        JsonNode rodadaPosterior = objectMapper.readTree(resultadoPosterior.getResponse().getContentAsString());

        // Confirma que o estado não foi alterado.
        assertEquals(desafioInicial, rodadaPosterior.get("desafioAtual").asText());

        assertEquals(1, rodadaPosterior.get("numeroDesafio").asInt());
    }

}
