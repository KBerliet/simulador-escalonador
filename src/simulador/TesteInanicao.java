package simulador;

import java.util.ArrayList;
import java.util.List;

/**
 * Mostra a diferença entre espera prolongada e inanição.
 *
 * Espera prolongada: o processo espera muito, mas a espera tem limite. Ele
 * sempre acaba sendo atendido, não importa quantos processos cheguem depois.
 *
 * Inanição (starvation): a espera não tem limite. Enquanto continuarem chegando
 * processos favorecidos pelo algoritmo, o processo nunca é escolhido. A espera
 * cresce junto com a quantidade de processos que chegam.
 *
 * Cenário: P1 (prioridade 5) ocupa a CPU e P2 (prioridade 1) chega junto. Depois
 * chega um fluxo de N processos de prioridade 5, sempre um novo antes de a CPU
 * liberar. Comparamos a espera do P2 com N = 5, 10 e 20.
 *
 * Rodar: java -cp out simulador.TesteInanicao
 */
public class TesteInanicao {
    private static final int ID_VITIMA = 2;
    private static final int INSTRUCOES = 5;
    private static final int PRIORIDADE_ALTA = 5;
    private static final int PRIORIDADE_BAIXA = 1;
    private static final int QUANTUM = 2;
    private static final int[] TAMANHOS_FLUXO = {5, 10, 20};

    private static int falhas = 0;

    public static void main(String[] args) {
        TipoAlgoritmo[] tipos = {TipoAlgoritmo.FCFS, TipoAlgoritmo.ROUND_ROBIN, TipoAlgoritmo.PRIORIDADE};

        System.out.printf("Espera do P2 (prioridade %d) conforme chegam N processos de prioridade %d:%n%n",
                PRIORIDADE_BAIXA, PRIORIDADE_ALTA);
        System.out.printf("%-12s %8s %8s %8s%n", "Algoritmo", "N=5", "N=10", "N=20");

        for (TipoAlgoritmo tipo : tipos) {
            int[] esperas = new int[TAMANHOS_FLUXO.length];
            for (int i = 0; i < TAMANHOS_FLUXO.length; i++) {
                esperas[i] = esperaDaVitima(tipo, TAMANHOS_FLUXO[i]);
            }
            System.out.printf("%-12s %8d %8d %8d%n", tipo, esperas[0], esperas[1], esperas[2]);

            boolean cresce = esperas[0] < esperas[1] && esperas[1] < esperas[2];
            if (tipo == TipoAlgoritmo.PRIORIDADE) {
                confere(tipo + ": espera cresce com N (inanição)", cresce);
            } else {
                confere(tipo + ": espera não depende de N (espera limitada)",
                        esperas[0] == esperas[1] && esperas[1] == esperas[2]);
            }
        }

        System.out.println(falhas == 0 ? "\nTodos os testes passaram." : "\n" + falhas + " teste(s) falharam.");
        if (falhas > 0) System.exit(1);
    }

    /** Monta a carga com um fluxo de N processos de alta prioridade e devolve a espera do P2. */
    private static int esperaDaVitima(TipoAlgoritmo tipo, int tamanhoFluxo) {
        List<Processo> carga = new ArrayList<>();
        carga.add(new Processo(1, INSTRUCOES, PRIORIDADE_ALTA, 0));
        carga.add(new Processo(ID_VITIMA, INSTRUCOES, PRIORIDADE_BAIXA, 0));
        for (int i = 0; i < tamanhoFluxo; i++) {
            // Chega 1 ciclo depois do anterior começar: sempre há um prioritário pronto
            carga.add(new Processo(3 + i, INSTRUCOES, PRIORIDADE_ALTA, 1 + i * INSTRUCOES));
        }

        ResultadoSimulacao r = new CPU(Escalonador.criar(tipo, QUANTUM), 0).executarSimulacao(carga);
        for (Processo p : r.getFinalizados()) {
            if (p.getId() == ID_VITIMA) {
                return p.getTempoEspera();
            }
        }
        throw new IllegalStateException("P" + ID_VITIMA + " não terminou com " + tipo);
    }

    private static void confere(String descricao, boolean ok) {
        System.out.println((ok ? "OK    " : "FALHOU") + " - " + descricao);
        if (!ok) falhas++;
    }
}
