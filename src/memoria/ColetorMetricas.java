package memoria;

/**
 * Acumula os dados de uma execução: cada tentativa de alocação e uma amostra
 * do estado da memória ao final de cada segundo.
 */
class ColetorMetricas {
    private int alocados;
    private int descartados;
    private int descartadosPorFragmentacao;
    private long totalExaminados;

    private int amostras;
    private double somaOcupacao;
    private double somaBlocosLivres;
    private double somaMaiorBlocoLivre;
    private double somaFragmentacao;

    /** @param espacoLivreAntes espaço livre total antes da tentativa */
    void registrarTentativa(ResultadoBusca busca, Processo processo, int espacoLivreAntes) {
        totalExaminados += busca.getExaminados();
        if (busca.encontrou()) {
            alocados++;
            return;
        }
        descartados++;
        if (espacoLivreAntes >= processo.getTamanho()) {
            descartadosPorFragmentacao++; // havia espaço, mas espalhado em buracos pequenos
        }
    }

    void registrarSegundo(Memoria memoria) {
        int livre = memoria.getEspacoLivre();
        int maior = memoria.getMaiorBlocoLivre();
        amostras++;
        somaOcupacao += 100.0 * memoria.getEspacoOcupado() / memoria.getTamanhoTotal();
        somaBlocosLivres += memoria.getQuantidadeBlocosLivres();
        somaMaiorBlocoLivre += maior;
        somaFragmentacao += (livre == 0) ? 0 : 100.0 * (1 - (double) maior / livre);
    }

    MetricasExecucao gerarMetricas() {
        int tentativas = alocados + descartados;
        double n = Math.max(amostras, 1);
        return new MetricasExecucao(alocados, descartados, descartadosPorFragmentacao,
                somaOcupacao / n, somaBlocosLivres / n, somaMaiorBlocoLivre / n,
                tentativas == 0 ? 0 : (double) totalExaminados / tentativas,
                somaFragmentacao / n);
    }
}
