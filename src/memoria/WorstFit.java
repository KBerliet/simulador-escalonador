package memoria;

/**
 * Worst Fit: percorre a lista inteira e usa o maior bloco livre, para que a
 * sobra seja grande o bastante para outro processo.
 */
public class WorstFit extends AlgoritmoAlocacao {

    @Override
    public String getNome() {
        return "Worst Fit";
    }

    @Override
    protected ResultadoBusca buscar(Memoria memoria, int tamanho) {
        Bloco maior = null;
        int examinados = 0;
        for (Bloco b = memoria.getCabeca(); b != null; b = b.getProximo()) {
            examinados++;
            if (b.isLivre() && b.getTamanho() >= tamanho
                    && (maior == null || b.getTamanho() > maior.getTamanho())) {
                maior = b;
            }
        }
        return new ResultadoBusca(maior, examinados);
    }
}
