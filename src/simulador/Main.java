package simulador;

import java.util.ArrayList;
import java.util.List;

public class Main {
    private static final long SEED_FIXA = 42L;
    private static final int QUANTIDADE_PROCESSOS = 6;
    private static final int INTERVALO_MAXIMO_CHEGADA = 3;
    private static final long ATRASO_PADRAO_MS = 100;
    private static final int[] QUANTA_ROUND_ROBIN = {2, 5, 10};

    /**
     * Uso: java simulador.Main [atrasoPorCicloMs]
     * Ex.: "java simulador.Main 0" roda sem pausa.
     */
    public static void main(String[] args) {
        long atrasoMs = lerAtraso(args);

        // Gera a carga de trabalho padronizada utilizando a mesma seed
        GeradorDeProcessos gerador = new GeradorDeProcessos(SEED_FIXA);
        List<Processo> cargaDeTrabalho = gerador.gerarLista(QUANTIDADE_PROCESSOS, INTERVALO_MAXIMO_CHEGADA);

        System.out.println("=== CARGA DE TRABALHO GERADA (mesma sequência para todos) ===");
        for (Processo p : cargaDeTrabalho) {
            System.out.println("P" + p.getId() + " | Chegada: " + p.getTempoChegada()
                    + " | Instruções: " + p.getInstrucoesIniciais() + " | Prioridade: " + p.getPrioridade());
        }

        List<ResultadoSimulacao> resultados = new ArrayList<>();
        resultados.add(rodarTeste(TipoAlgoritmo.FCFS, 0, cargaDeTrabalho, atrasoMs));
        resultados.add(rodarTeste(TipoAlgoritmo.SJF, 0, cargaDeTrabalho, atrasoMs));
        resultados.add(rodarTeste(TipoAlgoritmo.PRIORIDADE, 0, cargaDeTrabalho, atrasoMs));
        for (int quantum : QUANTA_ROUND_ROBIN) {
            resultados.add(rodarTeste(TipoAlgoritmo.ROUND_ROBIN, quantum, cargaDeTrabalho, atrasoMs));
        }

        imprimirComparativo(resultados);
    }

    private static long lerAtraso(String[] args) {
        if (args.length == 0) {
            return ATRASO_PADRAO_MS;
        }
        try {
            long valor = Long.parseLong(args[0]);
            if (valor < 0) {
                throw new NumberFormatException();
            }
            return valor;
        } catch (NumberFormatException e) {
            System.out.println("Atraso inválido '" + args[0] + "', usando " + ATRASO_PADRAO_MS + " ms.");
            return ATRASO_PADRAO_MS;
        }
    }

    private static ResultadoSimulacao rodarTeste(TipoAlgoritmo tipo, int quantum,
                                                 List<Processo> carga, long atrasoMs) {
        String nome = (tipo == TipoAlgoritmo.ROUND_ROBIN) ? "RR (q=" + quantum + ")" : tipo.toString();
        System.out.println("\n==================================================================");
        System.out.println("TESTANDO ALGORITMO: " + nome);
        System.out.println("==================================================================");

        Escalonador escalonador = new Escalonador(tipo, quantum);
        CPU cpu = new CPU(escalonador, atrasoMs);
        ResultadoSimulacao resultado = cpu.executarSimulacao(nome, carga);
        resultado.imprimirDetalhes();
        return resultado;
    }

    private static void imprimirComparativo(List<ResultadoSimulacao> resultados) {
        System.out.println("\n==================================================================");
        System.out.println("TABELA COMPARATIVA");
        System.out.println("==================================================================");
        System.out.printf("%-12s %-14s %-15s %-8s %-25s%n",
                "Algoritmo", "Espera média", "Retorno médio", "Trocas", "Ordem de término");
        for (ResultadoSimulacao r : resultados) {
            System.out.printf("%-12s %-14.2f %-15.2f %-8d %-25s%n",
                    r.getNomeAlgoritmo(), r.getTempoMedioEspera(), r.getTempoMedioRetorno(),
                    r.getTrocasDeProcesso(), r.getOrdemTermino());
        }
        System.out.println("\nOrdem de execução (fatias de CPU):");
        for (ResultadoSimulacao r : resultados) {
            System.out.println(r.getNomeAlgoritmo() + ": " + r.getOrdemFormatada());
        }
    }
}
