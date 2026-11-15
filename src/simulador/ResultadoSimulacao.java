package simulador;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

/**
 * Métricas de uma execução completa de um algoritmo de escalonamento.
 */
public final class ResultadoSimulacao {
    private final String nomeAlgoritmo;
    private final List<Processo> finalizados;
    private final List<Integer> ordemExecucao;
    private final int trocasDeProcesso;
    private final int tempoTotal;

    public ResultadoSimulacao(String nomeAlgoritmo, List<Processo> finalizados,
                              List<Integer> ordemExecucao, int trocasDeProcesso, int tempoTotal) {
        this.nomeAlgoritmo = nomeAlgoritmo;
        this.finalizados = Collections.unmodifiableList(new ArrayList<>(finalizados));
        this.ordemExecucao = Collections.unmodifiableList(new ArrayList<>(ordemExecucao));
        this.trocasDeProcesso = trocasDeProcesso;
        this.tempoTotal = tempoTotal;
    }

    public String getNomeAlgoritmo() { return nomeAlgoritmo; }
    public List<Processo> getFinalizados() { return finalizados; }
    public List<Integer> getOrdemExecucao() { return ordemExecucao; }
    public int getTrocasDeProcesso() { return trocasDeProcesso; }
    public int getTempoTotal() { return tempoTotal; }

    public double getTempoMedioEspera() {
        return finalizados.stream().mapToInt(Processo::getTempoEspera).average().orElse(0);
    }

    /** Tempo médio de retorno (turnaround) = término - chegada. */
    public double getTempoMedioRetorno() {
        return finalizados.stream()
                .mapToInt(p -> p.getTempoTermino() - p.getTempoChegada())
                .average().orElse(0);
    }

    /** Sequência de processos que ocuparam a CPU, ex.: "P1 -> P2 -> P1". */
    public String getOrdemFormatada() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < ordemExecucao.size(); i++) {
            if (i > 0) sb.append(" -> ");
            sb.append('P').append(ordemExecucao.get(i));
        }
        return sb.toString();
    }

    /** Ordem em que os processos terminaram, ex.: "P1, P4, P2". */
    public String getOrdemTermino() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < finalizados.size(); i++) {
            if (i > 0) sb.append(", ");
            sb.append('P').append(finalizados.get(i).getId());
        }
        return sb.toString();
    }

    public void imprimirDetalhes() {
        System.out.println("Resultado - " + nomeAlgoritmo);
        System.out.println("Ordem de execução: " + getOrdemFormatada());
        System.out.println("Ordem de término : " + getOrdemTermino());
        System.out.printf("%-4s %-8s %-6s %-6s %-8s %-7s %-7s%n",
                "ID", "Chegada", "Inst.", "Prio", "Término", "Espera", "Retorno");

        List<Processo> porId = new ArrayList<>(finalizados);
        porId.sort(Comparator.comparingInt(Processo::getId));
        for (Processo p : porId) {
            System.out.printf("P%-3d %-8d %-6d %-6d %-8d %-7d %-7d%n",
                    p.getId(), p.getTempoChegada(), p.getInstrucoesIniciais(), p.getPrioridade(),
                    p.getTempoTermino(), p.getTempoEspera(), p.getTempoTermino() - p.getTempoChegada());
        }
        System.out.printf("Tempo médio de espera: %.2f | Tempo médio de retorno: %.2f | "
                + "Trocas de processo: %d | Tempo total: %d%n",
                getTempoMedioEspera(), getTempoMedioRetorno(), trocasDeProcesso, tempoTotal);
    }
}
