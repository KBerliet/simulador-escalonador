package simulador;

/**
 * Round Robin: cada processo roda no máximo "quantum" ciclos seguidos.
 * Se não terminar, volta para o final da fila de prontos.
 */
public class EscalonadorRoundRobin extends Escalonador {
    private final int quantum;
    private int ciclosNoQuantumAtual = 0;

    public EscalonadorRoundRobin(int quantum) {
        if (quantum <= 0) {
            throw new IllegalArgumentException("Round Robin exige quantum > 0, recebido: " + quantum);
        }
        this.quantum = quantum;
    }

    @Override
    public String getNome() {
        return "RR (q=" + quantum + ")";
    }

    @Override
    public Processo proximoProcesso() {
        if (processoEmExecucaoAtual != null && !processoEmExecucaoAtual.terminou()) {
            if (ciclosNoQuantumAtual < quantum) {
                return processoEmExecucaoAtual;
            }
            // Estourou o quantum: volta para o final da fila
            filaProntos.add(processoEmExecucaoAtual);
        }

        processoEmExecucaoAtual = filaProntos.isEmpty() ? null : filaProntos.remove(0);
        ciclosNoQuantumAtual = 0;
        return processoEmExecucaoAtual;
    }

    @Override
    public void registrarCicloExecutado() {
        if (processoEmExecucaoAtual != null) {
            ciclosNoQuantumAtual++;
        }
    }

    public int getQuantum() {
        return quantum;
    }
}
