package simulador;

import java.util.ArrayList;
import java.util.List;

public class CPU {
    private final Escalonador escalonador;
    private final long atrasoPorCicloMs;

    public CPU(Escalonador escalonador, long atrasoPorCicloMs) {
        if (atrasoPorCicloMs < 0) {
            throw new IllegalArgumentException("O atraso por ciclo não pode ser negativo: " + atrasoPorCicloMs);
        }
        this.escalonador = escalonador;
        this.atrasoPorCicloMs = atrasoPorCicloMs;
    }

    public ResultadoSimulacao executarSimulacao(List<Processo> processosOriginais) {
        String nomeAlgoritmo = escalonador.getNome();
        // Clona os processos para garantir que usamos exatamente as mesmas características
        List<Processo> todosProcessos = new ArrayList<>();
        for (Processo p : processosOriginais) {
            todosProcessos.add(p.copia());
        }

        List<Processo> finalizados = new ArrayList<>();
        List<Integer> ordemExecucao = new ArrayList<>();
        int trocas = 0;
        int tempoAtual = 0;
        int indexNovoProcesso = 0;
        Processo anterior = null;

        System.out.println("\n--- INICIANDO SIMULAÇÃO ---");

        while (indexNovoProcesso < todosProcessos.size() || escalonador.temProcessosPendentes()) {
            // 1. Adiciona processos que chegam no tempo atual
            indexNovoProcesso = admitirChegadas(todosProcessos, indexNovoProcesso, tempoAtual);

            // 2. Pega o próximo processo do escalonador
            Processo executando = escalonador.proximoProcesso();

            // 3. Quem ficou na fila de prontos neste ciclo está esperando
            escalonador.atualizarTemposEspera();

            boolean finalizouAgora = false;
            if (executando != null) {
                if (executando != anterior) {
                    ordemExecucao.add(executando.getId());
                    if (anterior != null) {
                        trocas++;
                        if (!anterior.terminou()) {
                            System.out.printf("            >> P%d sai da CPU (quantum esgotado) e volta pro fim da fila%n",
                                    anterior.getId());
                        }
                    }
                    System.out.printf("            >> P%d assume a CPU%n", executando.getId());
                    anterior = executando;
                }
                // Cada ciclo executa (decrementa) uma instrução do processo
                executando.executarInstrucao();
                escalonador.registrarCicloExecutado();

                if (executando.terminou()) {
                    executando.setTempoTermino(tempoAtual + 1);
                    finalizados.add(executando);
                    finalizouAgora = true;
                }
            } else {
                // CPU ociosa: o próximo processo que chegar não "toma" a CPU de ninguém,
                // então não conta como troca de processo.
                if (anterior != null) {
                    System.out.println("            >> CPU fica ociosa (nenhum processo pronto)");
                }
                anterior = null;
            }

            imprimirCiclo(tempoAtual, executando, finalizouAgora, finalizados);
            tempoAtual++;
            pausar();
        }
        System.out.println("--- SIMULAÇÃO CONCLUÍDA ---\n");

        return new ResultadoSimulacao(nomeAlgoritmo, finalizados, ordemExecucao, trocas, tempoAtual);
    }

    private int admitirChegadas(List<Processo> todos, int index, int tempoAtual) {
        int i = index;
        while (i < todos.size() && todos.get(i).getTempoChegada() <= tempoAtual) {
            Processo chegou = todos.get(i);
            escalonador.adicionarProcesso(chegou);
            System.out.printf("            >> %s chegou na fila de prontos%n", chegou);
            i++;
        }
        return i;
    }

    private void imprimirCiclo(int tempo, Processo executando, boolean finalizouAgora,
                               List<Processo> finalizados) {
        String cpu = (executando == null) ? "CPU Ociosa" : "Executando: " + executando;
        String fim = finalizouAgora ? " -> [FINALIZADO]" : "";
        System.out.printf("[Tempo %03d] %s | Aguardando: %s | Finalizados: %s%s%n",
                tempo, cpu, escalonador.getFilaProntos(), idsDe(finalizados), fim);
    }

    private static String idsDe(List<Processo> processos) {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < processos.size(); i++) {
            if (i > 0) sb.append(", ");
            sb.append('P').append(processos.get(i).getId());
        }
        return sb.append(']').toString();
    }

    private void pausar() {
        if (atrasoPorCicloMs == 0) {
            return;
        }
        try {
            Thread.sleep(atrasoPorCicloMs); // pausa visual para acompanhar a execução
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
