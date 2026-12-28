package com.typetrainer.service;

import com.typetrainer.dto.ResultadoRodadaDTO;
import com.typetrainer.dto.RodadaResponseDTO;
import com.typetrainer.dto.ValidacaoResponseDTO;
import com.typetrainer.enums.Dificuldade;
import com.typetrainer.model.Rodada;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.Clock;
import java.time.Duration;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class PalavraService {
    private static final int QUANTIDADE_DESAFIOS = 10;
    private final Map<UUID, Rodada> rodadas = new ConcurrentHashMap<>();
    private final Clock clock;

    public PalavraService() {
        this(Clock.systemDefaultZone());
    }

    public PalavraService(Clock clock) {
        this.clock = Objects.requireNonNull(clock);
    }

    private final List<String> palavrasFaceis = List.of(
            "java", "spring", "object", "method", "class",
            "thread", "string", "developer", "programming", "computer",
            "codigo", "variavel", "sistema", "teclado", "desenvolvimento",
            "software", "hardware", "internet", "arquivo", "projeto",
            "programa", "dados", "memoria", "banco", "servidor",
            "aplicacao", "usuario", "funcao", "estrutura", "tecnologia");

    private final List<String> palavrasMedias = List.of(
            "polimorfismo", "encapsulamento", "heranca", "abstracao", "concorrencia",
            "synchronized", "navigablemap", "binarysearch", "zipoutputstream", "posixfileattributes",
            "interface", "generics", "exception", "collection", "iterator",
            "hashmap", "hashset", "linkedlist", "treeset", "comparator",
            "comparable", "stream", "lambda", "optional", "immutable",
            "mutabilidade", "serializacao", "reflection", "anotacao", "sobrecarga");

    private final List<String> palavrasDificeis = List.of(
            "System.out.println()", "public static void main(String[] args)",
            "ArrayList<String>", "LocalDate now = LocalDate.now();", "Locale localeDefault = Locale.getDefault();",
            "for(int i = 1; i <= 10; i++)", "public abstract class Developer {}",
            "try(DirectoryStream<Path> stream = Files.newDirectoryStream(path))", "Map<String, Integer> estoque = new HashMap<>();",
            "List<Integer> numeros = List.of(1, 2, 3, 4, 5);", "private final String nome;",
            "public String getNome() { return nome; }", "if (usuario != null) { executar(); }",
            "while (contador < 10) { contador++; }", "Set<String> nomes = new HashSet<>();",
            "Optional<String> resultado = Optional.ofNullable(valor);", "Collections.sort(lista);",
            "int resultado = Math.max(numero1, numero2);", "String texto = String.format(\"Olá, %s\", nome);",
            "LocalDateTime.now().plusDays(7);", "Files.readString(Path.of(\"arquivo.txt\"));",
            "Map<String, List<Integer>> dados = new HashMap<>();", "CompletableFuture.supplyAsync(() -> calcular());",
            "executorService.shutdown();", "stream.filter(numero -> numero > 10).toList();",
            "try { executar(); } catch (IOException e) { throw new RuntimeException(e); }", "@Override public String toString() { return nome; }",
            "public interface Repositorio<T> { void salvar(T objeto); }", "Predicate<String> filtro = palavra -> palavra.length() > 5;",
            "return Objects.requireNonNull(valor, \"O valor não pode ser nulo\");");

    private RodadaResponseDTO converterParaDTO(Rodada rodada) {
        boolean finalizada = rodada.isFinalizada();

        String desafioAtual = finalizada
                ? null
                : rodada.getDesafioAtual();

        int numeroDesafio = finalizada
                ? rodada.getIndiceAtual()
                : rodada.getIndiceAtual() + 1;

        return new RodadaResponseDTO(
                rodada.getId(),
                rodada.getDificuldade(),
                desafioAtual,
                numeroDesafio);
    }

    List<String> selecionarDesafios(List<String> desafiosDisponiveis) {
        if (desafiosDisponiveis == null) {
            throw new IllegalArgumentException("A lista de desafios não pode ser nula.");
        }

        if (desafiosDisponiveis.stream().anyMatch(desafio -> desafio == null || desafio.isBlank())) {
            throw new IllegalArgumentException("A lista contém desafios inválidos.");
        }

        List<String> desafios = new ArrayList<>(new LinkedHashSet<>(desafiosDisponiveis));

        if (desafios.size() < QUANTIDADE_DESAFIOS) {
            throw new IllegalStateException("Não existem desafios suficientes para criar uma rodada.");
        }

        Collections.shuffle(desafios);

        return desafios.subList(0, QUANTIDADE_DESAFIOS);
    }

    public RodadaResponseDTO gerarRodada(Dificuldade dificuldade) {
        if (dificuldade == null) {
            throw new IllegalArgumentException("Por favor escolha um nível para jogar.");
        }

        List<String> desafios = switch (dificuldade) {
            case FACIL -> new ArrayList<>(palavrasFaceis);
            case MEDIO -> new ArrayList<>(palavrasMedias);
            case DIFICIL -> new ArrayList<>(palavrasDificeis);
        };

        Collections.shuffle(desafios);

        List<String> desafiosSelecionados = selecionarDesafios(desafios);

        Rodada rodada = new Rodada(dificuldade, desafiosSelecionados, clock);
        rodadas.put(rodada.getId(), rodada);

        return converterParaDTO(rodada);
    }

    public RodadaResponseDTO buscarRodada(UUID id) {
        Rodada rodada = obterRodada(id);

        synchronized (rodada) {
            return converterParaDTO(rodada);
        }
    }

    private Rodada obterRodada(UUID id) {
        if (id == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "O ID da rodada não pode ser nulo.");
        }

        Rodada rodada = rodadas.get(id);

        if (rodada == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Rodada não encontrada.");
        }
        return rodada;
    }

    public ValidacaoResponseDTO validarResposta(UUID id, String resposta) {
        Rodada rodada = obterRodada(id);

        synchronized (rodada) {

            if (rodada.isFinalizada()) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "Esta rodada já foi finalizada.");
            }

            if (resposta == null || resposta.isBlank()) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "A resposta não pode estar vazia.");
            }

            boolean correta = rodada.validarResposta(resposta);
            rodada.avancarDesafio();

            boolean finalizada = rodada.isFinalizada();

            String proximoDesafio = null;
            int numeroDesafio = rodada.getIndiceAtual();

            if (!finalizada) {
                proximoDesafio = rodada.getDesafioAtual();
                numeroDesafio++;
            }

            return new ValidacaoResponseDTO(correta, proximoDesafio, numeroDesafio, finalizada);
        }
    }

    public void encerrarRodada(UUID id) {
        Rodada rodada = obterRodada(id);

        synchronized (rodada) {
            if (rodada.isFinalizada()) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "Esta rodada já foi finalizada.");
            }

            rodada.encerrarAntecipadamente();
        }
    }

    public ResultadoRodadaDTO calcularResultado(UUID id) {
        Rodada rodada = obterRodada(id);

        synchronized (rodada) {
            if (!rodada.isFinalizada()) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "A rodada ainda não foi finalizada.");
            }

            int desafiosConcluidos = rodada.getIndiceAtual();
            int acertos = rodada.getAcertos();
            int erros = rodada.getErros();

            double precisao = desafiosConcluidos == 0
                    ? 0
                    : (double) acertos / desafiosConcluidos * 100;

            Duration duracao = Duration.between(rodada.getInicio(), rodada.getFim());

            long tempoTotalSegundos = duracao.toSeconds();

            double tempoEmMinutos = duracao.toMillis() / 60000.0;

            double palavrasPorMinuto = tempoEmMinutos == 0
                    ? 0
                    : (rodada.getCaracteresDigitados() / 5.0) / tempoEmMinutos;

            String mensagem = gerarMensagem(precisao);

            return new ResultadoRodadaDTO(
                    desafiosConcluidos,
                    acertos,
                    erros,
                    Math.round(precisao * 100.0) / 100.0,
                    tempoTotalSegundos,
                    Math.round(palavrasPorMinuto * 10.0) / 10.0,
                    mensagem);
        }
    }

    private String gerarMensagem(double precisao) {
        if (precisao >= 90) {
            return "Excelente!";
        }

        if (precisao >= 70) {
            return "Muito bom!";
        }

        return "Continue praticando!";
    }
}
