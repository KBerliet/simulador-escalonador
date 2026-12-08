package memoria;

/**
 * Testes da lista encadeada e dos quatro algoritmos.
 *
 * Rodar: java -cp out memoria.TesteMemoria
 */
public class TesteMemoria {
    private static int falhas = 0;

    public static void main(String[] args) {
        testaMemoriaVazia();
        testaAlocacaoDivideBloco();
        testaDesalocacaoUneVizinhos();
        testaEscolhaDosAlgoritmos();
        testaNextFitContinuaDeOndeParou();
        testaDescarteQuandoNaoCabe();
        testaSimulacaoCompleta();

        System.out.println(falhas == 0 ? "\nTodos os testes passaram." : "\n" + falhas + " teste(s) falharam.");
        if (falhas > 0) System.exit(1);
    }

    private static void testaMemoriaVazia() {
        Memoria m = new Memoria();
        confere("memória vazia é um único bloco livre de 1000", "L[0-999]", m.toString());
    }

    private static void testaAlocacaoDivideBloco() {
        Memoria m = new Memoria();
        m.alocar(m.getCabeca(), new Processo(1, 30));
        confere("alocar 30 divide o bloco livre", "P1[0-29] -> L[30-999]", m.toString());
    }

    private static void testaDesalocacaoUneVizinhos() {
        Memoria m = new Memoria();
        new FirstFit().alocar(m, new Processo(1, 10));
        new FirstFit().alocar(m, new Processo(2, 20));
        new FirstFit().alocar(m, new Processo(3, 30));
        m.desalocar(1);
        m.desalocar(3);
        confere("liberar P3 une com o livre seguinte", "L[0-9] -> P2[10-29] -> L[30-999]", m.toString());
        m.desalocar(2);
        confere("liberar P2 une com os dois vizinhos livres", "L[0-999]", m.toString());
        confere("desalocar processo inexistente retorna false", "false", String.valueOf(m.desalocar(99)));
    }

    /**
     * Monta: P1[0-9] L[10-49](40) P3[50-59] L[60-79](20) P5[80-89] L[90-119](30) P7[120-129] L[130-999](870)
     */
    private static Memoria memoriaComBuracos() {
        Memoria m = new Memoria();
        int[] tamanhos = {10, 40, 10, 20, 10, 30, 10};
        FirstFit ff = new FirstFit();
        for (int i = 0; i < tamanhos.length; i++) {
            ff.alocar(m, new Processo(i + 1, tamanhos[i]));
        }
        m.desalocar(2);
        m.desalocar(4);
        m.desalocar(6);
        return m;
    }

    private static void testaEscolhaDosAlgoritmos() {
        confereEscolha(TipoAlgoritmo.FIRST_FIT, 10, 2);  // primeiro que cabe: buraco de 40
        confereEscolha(TipoAlgoritmo.NEXT_FIT, 10, 2);   // começa do 0, igual ao First Fit
        confereEscolha(TipoAlgoritmo.BEST_FIT, 90, 8);   // menor que cabe: buraco de 30 (lista inteira)
        confereEscolha(TipoAlgoritmo.WORST_FIT, 130, 8); // maior: buraco de 870 (lista inteira)
    }

    private static void confereEscolha(TipoAlgoritmo tipo, int inicioEsperado, int examinadosEsperados) {
        Memoria m = memoriaComBuracos();
        ResultadoBusca r = AlgoritmoAlocacao.criar(tipo).alocar(m, new Processo(100, 25));
        confere(tipo + " aloca 25 no endereço " + inicioEsperado,
                String.valueOf(inicioEsperado), String.valueOf(r.getBloco().getInicio()));
        confere(tipo + " examina " + examinadosEsperados + " nós",
                String.valueOf(examinadosEsperados), String.valueOf(r.getExaminados()));
    }

    private static void testaNextFitContinuaDeOndeParou() {
        Memoria mFirst = memoriaComBuracos();
        Memoria mNext = memoriaComBuracos();
        AlgoritmoAlocacao first = new FirstFit();
        AlgoritmoAlocacao next = new NextFit();
        // 50 só cabe no fim (130). Depois, 15 caberia no buraco do endereço 10.
        first.alocar(mFirst, new Processo(100, 50));
        next.alocar(mNext, new Processo(100, 50));
        int inicioFirst = first.alocar(mFirst, new Processo(101, 15)).getBloco().getInicio();
        int inicioNext = next.alocar(mNext, new Processo(101, 15)).getBloco().getInicio();
        confere("First Fit volta ao início e usa o buraco em 10", "10", String.valueOf(inicioFirst));
        confere("Next Fit continua de onde parou (180)", "180", String.valueOf(inicioNext));
    }

    private static void testaDescarteQuandoNaoCabe() {
        for (TipoAlgoritmo tipo : TipoAlgoritmo.values()) {
            Memoria m = memoriaComBuracos();
            ResultadoBusca r = AlgoritmoAlocacao.criar(tipo).alocar(m, new Processo(100, 900));
            confere(tipo + " descarta 900 (só há 960 livres, maior bloco 870)",
                    "false", String.valueOf(r.encontrou()));
        }
    }

    private static void testaSimulacaoCompleta() {
        for (TipoAlgoritmo tipo : TipoAlgoritmo.values()) {
            MetricasExecucao a = new Simulacao(tipo, 7).executar();
            MetricasExecucao b = new Simulacao(tipo, 7).executar();
            confere(tipo + " gera 200 tentativas", "200.0", String.valueOf(a.getAlocados() + a.getDescartados()));
            confere(tipo + " é reprodutível com a mesma seed", "true",
                    String.valueOf(a.getTaxaSucesso() == b.getTaxaSucesso()
                            && a.getOcupacaoMedia() == b.getOcupacaoMedia()));
        }
        confereListaConsistente();
    }

    /** Depois de uma simulação, os blocos cobrem 0..999 sem buracos nem dois livres seguidos. */
    private static void confereListaConsistente() {
        Memoria m = new Memoria();
        GeradorDeProcessos g = new GeradorDeProcessos(3);
        AlgoritmoAlocacao alg = new BestFit();
        for (int i = 0; i < 300; i++) {
            alg.alocar(m, g.gerar());
            if (i % 3 == 0) m.desalocar(i / 2 + 1);
        }
        boolean ok = true;
        int esperado = 0;
        Bloco anterior = null;
        for (Bloco b = m.getCabeca(); b != null; b = b.getProximo()) {
            ok &= b.getInicio() == esperado && b.getTamanho() > 0;
            ok &= !(anterior != null && anterior.isLivre() && b.isLivre());
            esperado = b.getFim() + 1;
            anterior = b;
        }
        ok &= esperado == m.getTamanhoTotal();
        confere("lista contígua, cobre toda a memória e sem livres adjacentes", "true", String.valueOf(ok));
    }

    private static void confere(String descricao, String esperado, String obtido) {
        boolean ok = esperado.equals(obtido);
        System.out.println((ok ? "OK    " : "FALHOU") + " - " + descricao
                + (ok ? "" : " (esperado " + esperado + ", obtido " + obtido + ")"));
        if (!ok) falhas++;
    }
}
