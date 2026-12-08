package memoria;

import java.util.List;

/**
 * Métricas de uma execução (ou a média de várias). Os valores são double para
 * que a mesma classe sirva para uma execução e para a média das 100.
 */
public final class MetricasExecucao {
    private final double alocados;
    private final double descartados;
    private final double descartadosPorFragmentacao;
    private final double ocupacaoMedia;
    private final double blocosLivresMedio;
    private final double maiorBlocoLivreMedio;
    private final double examinadosPorTentativa;
    private final double fragmentacaoExternaMedia;

    public MetricasExecucao(double alocados, double descartados, double descartadosPorFragmentacao,
                            double ocupacaoMedia, double blocosLivresMedio, double maiorBlocoLivreMedio,
                            double examinadosPorTentativa, double fragmentacaoExternaMedia) {
        this.alocados = alocados;
        this.descartados = descartados;
        this.descartadosPorFragmentacao = descartadosPorFragmentacao;
        this.ocupacaoMedia = ocupacaoMedia;
        this.blocosLivresMedio = blocosLivresMedio;
        this.maiorBlocoLivreMedio = maiorBlocoLivreMedio;
        this.examinadosPorTentativa = examinadosPorTentativa;
        this.fragmentacaoExternaMedia = fragmentacaoExternaMedia;
    }

    /** Processos alocados com sucesso. */
    public double getAlocados() { return alocados; }
    /** Processos descartados por não haver bloco contíguo suficiente. */
    public double getDescartados() { return descartados; }
    /** Descartados mesmo havendo espaço livre total suficiente (culpa da fragmentação externa). */
    public double getDescartadosPorFragmentacao() { return descartadosPorFragmentacao; }
    /** Percentual (0-100) da memória ocupada, na média dos segundos. */
    public double getOcupacaoMedia() { return ocupacaoMedia; }
    public double getBlocosLivresMedio() { return blocosLivresMedio; }
    public double getMaiorBlocoLivreMedio() { return maiorBlocoLivreMedio; }
    public double getExaminadosPorTentativa() { return examinadosPorTentativa; }
    /** Percentual (0-100) do espaço livre que não está no maior bloco: 1 - maior livre / total livre. */
    public double getFragmentacaoExternaMedia() { return fragmentacaoExternaMedia; }

    /** Taxa de sucesso em percentual (0-100). */
    public double getTaxaSucesso() {
        double tentativas = alocados + descartados;
        return tentativas == 0 ? 0 : 100.0 * alocados / tentativas;
    }

    /** Média de cada métrica sobre várias execuções. */
    public static MetricasExecucao media(List<MetricasExecucao> execucoes) {
        if (execucoes.isEmpty()) {
            throw new IllegalArgumentException("É preciso pelo menos uma execução para calcular a média");
        }
        double n = execucoes.size();
        double[] soma = new double[8];
        for (MetricasExecucao m : execucoes) {
            soma[0] += m.alocados;
            soma[1] += m.descartados;
            soma[2] += m.descartadosPorFragmentacao;
            soma[3] += m.ocupacaoMedia;
            soma[4] += m.blocosLivresMedio;
            soma[5] += m.maiorBlocoLivreMedio;
            soma[6] += m.examinadosPorTentativa;
            soma[7] += m.fragmentacaoExternaMedia;
        }
        return new MetricasExecucao(soma[0] / n, soma[1] / n, soma[2] / n, soma[3] / n,
                soma[4] / n, soma[5] / n, soma[6] / n, soma[7] / n);
    }

    /** Desvio padrão da taxa de sucesso entre as execuções (mostra se a diferença entre algoritmos é real). */
    public static double desvioPadraoTaxaSucesso(List<MetricasExecucao> execucoes) {
        double media = 0;
        for (MetricasExecucao m : execucoes) media += m.getTaxaSucesso();
        media /= execucoes.size();
        double somaQuadrados = 0;
        for (MetricasExecucao m : execucoes) {
            double d = m.getTaxaSucesso() - media;
            somaQuadrados += d * d;
        }
        return Math.sqrt(somaQuadrados / execucoes.size());
    }
}
