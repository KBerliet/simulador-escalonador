package simulador;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public class Escalonador {
    private List<Processo> filaProntos;
    private TipoAlgoritmo tipoAlgoritmo;
    private int quantum;
    private Processo processoEmExecucaoAtual;
    private int ticksNoQuantumAtual;

    public Escalonador(TipoAlgoritmo tipoAlgoritmo, int quantum) {
        if (tipoAlgoritmo == null) {
            throw new IllegalArgumentException("O tipo de algoritmo é obrigatório");
        }
        if (tipoAlgoritmo == TipoAlgoritmo.ROUND_ROBIN && quantum <= 0) {
            throw new IllegalArgumentException("Round Robin exige quantum > 0, recebido: " + quantum);
        }
        this.tipoAlgoritmo = tipoAlgoritmo;
        this.quantum = quantum;
        this.filaProntos = new ArrayList<>();
        this.processoEmExecucaoAtual = null;
        this.ticksNoQuantumAtual = 0;
    }

    public void adicionarProcesso(Processo p) {
        filaProntos.add(p);
        ordenarFila();
    }

    private void ordenarFila() {
        switch (tipoAlgoritmo) {
            case FCFS:
            case ROUND_ROBIN:
                // FIFO puro na fila de prontos
                break;
            case SJF:
                // Menor quantidade de instruções restantes primeiro
                filaProntos.sort(Comparator.comparingInt(Processo::getQuantidadeInstrucoes)
                        .thenComparingInt(Processo::getTempoChegada));
                break;
            case PRIORIDADE:
                // Maior prioridade primeiro (5 até 1)
                filaProntos.sort(Comparator.comparingInt(Processo::getPrioridade).reversed()
                        .thenComparingInt(Processo::getTempoChegada));
                break;
        }
    }

    public Processo proximoProcesso() {
        if (tipoAlgoritmo == TipoAlgoritmo.ROUND_ROBIN) {
            // Se já tem um rodando e ele ainda tem quantum e não acabou, ele continua
            if (processoEmExecucaoAtual != null && !processoEmExecucaoAtual.terminou()) {
                if (ticksNoQuantumAtual < quantum) {
                    return processoEmExecucaoAtual;
                } else {
                    // Estourou o quantum, volta para o final da fila de prontos
                    filaProntos.add(processoEmExecucaoAtual);
                    processoEmExecucaoAtual = null;
                    ticksNoQuantumAtual = 0;
                }
            }

            if (filaProntos.isEmpty()) {
                processoEmExecucaoAtual = null;
                return null;
            }

            processoEmExecucaoAtual = filaProntos.remove(0);
            ticksNoQuantumAtual = 0;
            return processoEmExecucaoAtual;
        } else {
            // Algoritmos não preemptivos (FCFS, SJF, Prioridade)
            if (processoEmExecucaoAtual != null && !processoEmExecucaoAtual.terminou()) {
                return processoEmExecucaoAtual;
            }

            if (filaProntos.isEmpty()) {
                processoEmExecucaoAtual = null;
                return null;
            }

            processoEmExecucaoAtual = filaProntos.remove(0);
            return processoEmExecucaoAtual;
        }
    }

    public void incrementarTickQuantum() {
        if (processoEmExecucaoAtual != null) {
            ticksNoQuantumAtual++;
        }
    }

    public void atualizarTemposEspera() {
        for (Processo p : filaProntos) {
            p.incrementarEspera();
        }
    }

    public boolean temProcessosPendentes() {
        return !filaProntos.isEmpty() || (processoEmExecucaoAtual != null && !processoEmExecucaoAtual.terminou());
    }

    public List<Processo> getFilaProntos() {
        return Collections.unmodifiableList(filaProntos);
    }

    public Processo getProcessoEmExecucaoAtual() {
        return processoEmExecucaoAtual;
    }
}
