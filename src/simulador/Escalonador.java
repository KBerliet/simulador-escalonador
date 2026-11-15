package simulador;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Base dos algoritmos de escalonamento. Guarda a fila de prontos e o processo
 * em execução; cada subclasse define a ordem da fila e, se for preemptiva,
 * quando o processo deve sair da CPU.
 */
public abstract class Escalonador {
    protected final List<Processo> filaProntos = new ArrayList<>();
    protected Processo processoEmExecucaoAtual;

    /** Nome exibido no console e nos resultados. */
    public abstract String getNome();

    /** Reordena a fila de prontos. Por padrão mantém a ordem de chegada (FIFO). */
    protected void ordenarFila() {
    }

    public void adicionarProcesso(Processo p) {
        filaProntos.add(p);
        ordenarFila();
    }

    /**
     * Comportamento não preemptivo: o processo atual continua até terminar,
     * depois o primeiro da fila assume a CPU.
     */
    public Processo proximoProcesso() {
        if (processoEmExecucaoAtual != null && !processoEmExecucaoAtual.terminou()) {
            return processoEmExecucaoAtual;
        }
        processoEmExecucaoAtual = filaProntos.isEmpty() ? null : filaProntos.remove(0);
        return processoEmExecucaoAtual;
    }

    /** Chamado pela CPU a cada ciclo executado. Só o Round Robin usa. */
    public void registrarCicloExecutado() {
    }

    public void atualizarTemposEspera() {
        for (Processo p : filaProntos) {
            p.incrementarEspera();
        }
    }

    public boolean temProcessosPendentes() {
        return !filaProntos.isEmpty()
                || (processoEmExecucaoAtual != null && !processoEmExecucaoAtual.terminou());
    }

    public List<Processo> getFilaProntos() {
        return Collections.unmodifiableList(filaProntos);
    }

    public Processo getProcessoEmExecucaoAtual() {
        return processoEmExecucaoAtual;
    }

    public static Escalonador criar(TipoAlgoritmo tipo, int quantum) {
        if (tipo == null) {
            throw new IllegalArgumentException("O tipo de algoritmo é obrigatório");
        }
        switch (tipo) {
            case FCFS:
                return new EscalonadorFCFS();
            case SJF:
                return new EscalonadorSJF();
            case PRIORIDADE:
                return new EscalonadorPrioridade();
            case ROUND_ROBIN:
                return new EscalonadorRoundRobin(quantum);
            default:
                throw new IllegalArgumentException("Algoritmo não suportado: " + tipo);
        }
    }
}
