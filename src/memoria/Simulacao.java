package memoria;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Uma execução de 100 segundos com a memória começando vazia. A cada segundo:
 * 1. dois processos novos são gerados e submetidos à alocação;
 * 2. um ou dois processos alocados são sorteados e removidos (no máximo os que existem);
 * 3. o estado da memória é registrado para as métricas.
 *
 * A seed define a sequência de processos e o sorteio das remoções. Usando a
 * mesma seed nos quatro algoritmos, todos recebem as mesmas condições.
 */
public class Simulacao {
    public static final int DURACAO_SEGUNDOS = 100;
    public static final int PROCESSOS_POR_SEGUNDO = 2;
    public static final int MAX_REMOCOES_POR_SEGUNDO = 2;
    /** Separa a sequência de remoções da de tamanhos, para não ficarem correlacionadas. */
    private static final long DESLOCAMENTO_SEED_REMOCAO = 1_000_003L;
    private static final int UNIDADES_POR_CARACTERE = 10;

    private final TipoAlgoritmo tipo;
    private final long seed;
    private final boolean mostrarPassos;
    private final long atrasoMs;

    public Simulacao(TipoAlgoritmo tipo, long seed) {
        this(tipo, seed, false, 0);
    }

    /** Com mostrarPassos = true imprime a memória a cada segundo (modo demonstração). */
    public Simulacao(TipoAlgoritmo tipo, long seed, boolean mostrarPassos, long atrasoMs) {
        if (atrasoMs < 0) {
            throw new IllegalArgumentException("O atraso não pode ser negativo: " + atrasoMs);
        }
        this.tipo = tipo;
        this.seed = seed;
        this.mostrarPassos = mostrarPassos;
        this.atrasoMs = atrasoMs;
    }

    public MetricasExecucao executar() {
        Memoria memoria = new Memoria();
        AlgoritmoAlocacao algoritmo = AlgoritmoAlocacao.criar(tipo);
        GeradorDeProcessos gerador = new GeradorDeProcessos(seed);
        Random sorteio = new Random(seed + DESLOCAMENTO_SEED_REMOCAO);
        List<Processo> alocados = new ArrayList<>();
        ColetorMetricas coletor = new ColetorMetricas();

        for (int segundo = 1; segundo <= DURACAO_SEGUNDOS; segundo++) {
            StringBuilder eventos = new StringBuilder();
            for (int i = 0; i < PROCESSOS_POR_SEGUNDO; i++) {
                tentarAlocar(algoritmo, memoria, gerador.gerar(), alocados, coletor, eventos);
            }
            removerAleatorios(memoria, alocados, sorteio, eventos);
            coletor.registrarSegundo(memoria);
            if (mostrarPassos) {
                imprimirSegundo(segundo, memoria, eventos);
            }
        }
        return coletor.gerarMetricas();
    }

    private void tentarAlocar(AlgoritmoAlocacao algoritmo, Memoria memoria, Processo p,
                              List<Processo> alocados, ColetorMetricas coletor, StringBuilder eventos) {
        int livreAntes = memoria.getEspacoLivre();
        ResultadoBusca busca = algoritmo.alocar(memoria, p);
        coletor.registrarTentativa(busca, p, livreAntes);
        if (busca.encontrou()) {
            alocados.add(p);
            eventos.append(String.format("  +%s alocado em %d (%d nós examinados)%n",
                    p, busca.getBloco().getInicio(), busca.getExaminados()));
        } else {
            String motivo = livreAntes >= p.getTamanho()
                    ? "há " + livreAntes + " livres, mas nenhum bloco contíguo cabe"
                    : "só há " + livreAntes + " livres";
            eventos.append(String.format("  x%s DESCARTADO (%s)%n", p, motivo));
        }
    }

    private void removerAleatorios(Memoria memoria, List<Processo> alocados, Random sorteio,
                                   StringBuilder eventos) {
        int quantidade = Math.min(1 + sorteio.nextInt(MAX_REMOCOES_POR_SEGUNDO), alocados.size());
        for (int i = 0; i < quantidade; i++) {
            Processo removido = alocados.remove(sorteio.nextInt(alocados.size()));
            memoria.desalocar(removido.getId());
            eventos.append(String.format("  -%s removido%n", removido));
        }
    }

    private void imprimirSegundo(int segundo, Memoria memoria, StringBuilder eventos) {
        System.out.printf("[Segundo %03d]%n%s", segundo, eventos);
        System.out.printf("  Memória: %s%n", memoria.mapaVisual(UNIDADES_POR_CARACTERE));
        System.out.printf("  Ocupado: %d/%d | Blocos livres: %d | Maior bloco livre: %d%n",
                memoria.getEspacoOcupado(), memoria.getTamanhoTotal(),
                memoria.getQuantidadeBlocosLivres(), memoria.getMaiorBlocoLivre());
        System.out.printf("  Lista: %s%n%n", memoria);
        pausar();
    }

    private void pausar() {
        if (atrasoMs == 0) {
            return;
        }
        try {
            Thread.sleep(atrasoMs);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
