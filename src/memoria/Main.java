package memoria;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Uso:
 *   java -cp out memoria.Main                         -> 100 execuções de cada algoritmo e tabela comparativa
 *   java -cp out memoria.Main demo BEST_FIT [ms]      -> uma execução mostrando a memória a cada segundo
 */
public class Main {
    private static final int EXECUCOES = 100;
    private static final long SEED_BASE = 42L;
    private static final long ATRASO_DEMO_PADRAO_MS = 300;

    public static void main(String[] args) {
        if (args.length > 0 && args[0].equalsIgnoreCase("demo")) {
            rodarDemo(args);
            return;
        }
        rodarComparacao();
    }

    private static void rodarComparacao() {
        System.out.printf("Memória de %d unidades | %d segundos por execução | %d execuções por algoritmo%n",
                Memoria.TAMANHO_PADRAO, Simulacao.DURACAO_SEGUNDOS, EXECUCOES);
        System.out.println("Execução i usa a seed " + SEED_BASE + "+i nos quatro algoritmos (mesmas condições).\n");

        System.out.printf("%-10s %9s %9s %9s %9s %9s %9s %9s %9s %9s %9s%n",
                "Algoritmo", "Alocados", "Descart.", "Sucesso%", "DesvPad", "Ocupação%",
                "BlocosLiv", "MaiorLiv", "Examin.", "FragExt%", "DescFrag");
        Map<TipoAlgoritmo, List<MetricasExecucao>> resultados = new EnumMap<>(TipoAlgoritmo.class);
        for (TipoAlgoritmo tipo : TipoAlgoritmo.values()) {
            List<MetricasExecucao> execucoes = new ArrayList<>();
            for (int i = 0; i < EXECUCOES; i++) {
                execucoes.add(new Simulacao(tipo, SEED_BASE + i).executar());
            }
            resultados.put(tipo, execucoes);
            imprimirLinha(AlgoritmoAlocacao.criar(tipo).getNome(), execucoes);
        }
        imprimirLegenda();
        imprimirVitorias(resultados);
    }

    /**
     * Comparação pareada: como a execução i tem as mesmas condições nos quatro
     * algoritmos, conta em quantas execuções cada um teve a maior taxa de sucesso.
     * Empates contam para todos os empatados.
     */
    private static void imprimirVitorias(Map<TipoAlgoritmo, List<MetricasExecucao>> resultados) {
        Map<TipoAlgoritmo, Integer> vitorias = new EnumMap<>(TipoAlgoritmo.class);
        for (int i = 0; i < EXECUCOES; i++) {
            double melhor = 0;
            for (List<MetricasExecucao> execucoes : resultados.values()) {
                melhor = Math.max(melhor, execucoes.get(i).getAlocados());
            }
            for (Map.Entry<TipoAlgoritmo, List<MetricasExecucao>> e : resultados.entrySet()) {
                if (e.getValue().get(i).getAlocados() == melhor) {
                    vitorias.merge(e.getKey(), 1, Integer::sum);
                }
            }
        }
        System.out.println("\nComparação pareada (mesma seed): em quantas das " + EXECUCOES
                + " execuções cada algoritmo alocou mais processos (empates contam para todos):");
        for (TipoAlgoritmo tipo : TipoAlgoritmo.values()) {
            System.out.printf("  %-10s %3d%n", AlgoritmoAlocacao.criar(tipo).getNome(),
                    vitorias.getOrDefault(tipo, 0));
        }
    }

    private static void imprimirLinha(String nome, List<MetricasExecucao> execucoes) {
        MetricasExecucao m = MetricasExecucao.media(execucoes);
        System.out.printf("%-10s %9.2f %9.2f %9.2f %9.2f %9.2f %9.2f %9.2f %9.2f %9.2f %9.2f%n",
                nome, m.getAlocados(), m.getDescartados(), m.getTaxaSucesso(),
                MetricasExecucao.desvioPadraoTaxaSucesso(execucoes), m.getOcupacaoMedia(),
                m.getBlocosLivresMedio(), m.getMaiorBlocoLivreMedio(), m.getExaminadosPorTentativa(),
                m.getFragmentacaoExternaMedia(), m.getDescartadosPorFragmentacao());
    }

    private static void imprimirLegenda() {
        System.out.println("\nLegenda (médias das " + EXECUCOES + " execuções):");
        System.out.println("  Alocados / Descart. : processos alocados com sucesso / descartados (de "
                + Simulacao.DURACAO_SEGUNDOS * Simulacao.PROCESSOS_POR_SEGUNDO + " gerados)");
        System.out.println("  Sucesso% / DesvPad  : taxa de sucesso de alocação e seu desvio padrão entre as execuções");
        System.out.println("  Ocupação%           : percentual médio da memória ocupada (amostra ao fim de cada segundo)");
        System.out.println("  BlocosLiv / MaiorLiv: quantidade média de blocos livres / tamanho médio do maior bloco livre");
        System.out.println("  Examin.             : nós da lista examinados, em média, por tentativa de alocação");
        System.out.println("  FragExt%            : fragmentação externa = 1 - (maior bloco livre / espaço livre total)");
        System.out.println("  DescFrag            : descartados mesmo havendo espaço livre total suficiente");
    }

    private static void rodarDemo(String[] args) {
        TipoAlgoritmo tipo = TipoAlgoritmo.FIRST_FIT;
        long atrasoMs = ATRASO_DEMO_PADRAO_MS;
        try {
            if (args.length > 1) tipo = TipoAlgoritmo.valueOf(args[1].toUpperCase(Locale.ROOT));
            if (args.length > 2) atrasoMs = Long.parseLong(args[2]);
            if (atrasoMs < 0) throw new IllegalArgumentException("atraso negativo");
        } catch (IllegalArgumentException e) {
            System.out.println("Uso: java -cp out memoria.Main demo [FIRST_FIT|NEXT_FIT|BEST_FIT|WORST_FIT] [ms]");
            return;
        }

        System.out.println("=== DEMONSTRAÇÃO: " + AlgoritmoAlocacao.criar(tipo).getNome()
                + " (seed " + SEED_BASE + ") ===");
        System.out.println("Mapa: cada caractere = 10 unidades | # ocupado | . livre\n");
        MetricasExecucao m = new Simulacao(tipo, SEED_BASE, true, atrasoMs).executar();
        System.out.printf("Resultado: %.0f alocados, %.0f descartados (%.0f por fragmentação), "
                        + "sucesso %.2f%%, ocupação média %.2f%%, %.2f nós examinados por tentativa%n",
                m.getAlocados(), m.getDescartados(), m.getDescartadosPorFragmentacao(),
                m.getTaxaSucesso(), m.getOcupacaoMedia(), m.getExaminadosPorTentativa());
    }
}
